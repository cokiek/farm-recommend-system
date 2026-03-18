package org.example.farmrecommendsystem.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.example.farmrecommendsystem.entity.Crop;
import org.example.farmrecommendsystem.entity.FarmLand;
import org.example.farmrecommendsystem.mapper.CropMapper;
import org.example.farmrecommendsystem.mapper.FarmLandMapper;
import org.example.farmrecommendsystem.mapper.RecommendFeedbackMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 推荐算法服务
 * 基于K-Means聚类结果，结合欧氏距离匹配度、经济效益、用户反馈等多维度进行综合推荐
 */
@Service
public class RecommendAlgorithmService {

    @Autowired
    private FarmLandMapper farmLandMapper;

    @Autowired
    private CropMapper cropMapper;

    @Autowired
    private RecommendFeedbackMapper feedbackMapper;

    @Autowired(required = false)
    private CropRecommendationDatasetService cropRecommendationDatasetService;

    // 缓存聚类中心（由doCluster结果解析）
    private List<Map<String, Double>> clusterCenters = null;
    private List<String> clusterFeatures = null;

    // 权重配置
    private static final double WEIGHT_MATCH = 0.50;   // 匹配度权重
    private static final double WEIGHT_ECONOMIC = 0.20; // 经济效益权重
    private static final double WEIGHT_FEEDBACK = 0.30; // 用户反馈权重
    private static final double CROSS_CLUSTER_PENALTY = 0.70; // 跨聚类惩罚系数

    /**
     * 更新聚类中心缓存（聚类执行后调用）
     */
    public void updateClusterCenters(String clusterResult) {
        try {
            if (clusterResult == null || clusterResult.isEmpty()) return;

            JSONObject resultObj;
            if (clusterResult.startsWith("{")) {
                resultObj = JSONObject.parseObject(clusterResult);
            } else {
                // 旧格式不包含centers，无法使用
                return;
            }

            JSONArray centersArray = resultObj.getJSONArray("centers");
            JSONArray featuresArray = resultObj.getJSONArray("features");
            if (centersArray == null || featuresArray == null) return;

            // 解析特征名列表
            clusterFeatures = new ArrayList<>();
            for (int i = 0; i < featuresArray.size(); i++) {
                clusterFeatures.add(featuresArray.getString(i));
            }

            // 解析聚类中心
            clusterCenters = new ArrayList<>();
            for (int i = 0; i < centersArray.size(); i++) {
                JSONObject centerObj = centersArray.getJSONObject(i);
                Map<String, Double> center = new HashMap<>();
                for (String feat : clusterFeatures) {
                    center.put(feat, centerObj.getDoubleValue(feat));
                }
                center.put("clusterLabel", centerObj.getDoubleValue("clusterLabel"));
                clusterCenters.add(center);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 判断聚类中心是否已缓存
     */
    public boolean hasCachedCenters() {
        return clusterCenters != null && !clusterCenters.isEmpty();
    }

    /**
     * 智能推荐：为指定耕地生成推荐结果
     * 支持新耕地（无聚类标签）：优先根据聚类中心推断最近聚类；无中心时按综合得分做通用推荐
     */
    public JSONObject smartRecommend(FarmLand farmLand) {
        JSONObject result = new JSONObject();
        result.put("landCode", farmLand.getLandCode());
        result.put("clusterLabel", farmLand.getClusterLabel());
        result.put("farmLand", farmLand);

        Integer primaryCluster = farmLand.getClusterLabel();

        // 1. 计算归一化参数（min-max）
        List<FarmLand> allLands = farmLandMapper.listAll();
        Map<String, double[]> normParams = computeNormParams(allLands);

        // 2. 计算耕地到各聚类中心的距离和匹配度
        Map<Integer, Double> clusterDistances = new LinkedHashMap<>();
        Map<Integer, Double> clusterMatchDegrees = new LinkedHashMap<>();
        Map<String, Double> primaryCenter = null;

        if (clusterCenters != null && !clusterCenters.isEmpty()) {
            double[] landVector = extractFeatureVector(farmLand);

            for (Map<String, Double> center : clusterCenters) {
                int label = center.get("clusterLabel").intValue();
                double[] centerVector = extractCenterVector(center);

                double distance = normalizedEuclideanDistance(landVector, centerVector, normParams);
                double matchDegree = distanceToScore(distance);

                clusterDistances.put(label, distance);
                clusterMatchDegrees.put(label, matchDegree);

                if (primaryCluster != null && label == primaryCluster) {
                    primaryCenter = center;
                }
            }
            // 新耕地无聚类标签时：取距离最近的聚类作为推断主聚类
            if (primaryCluster == null && !clusterMatchDegrees.isEmpty()) {
                int nearestLabel = -1;
                double bestMatch = -1;
                for (Map.Entry<Integer, Double> e : clusterMatchDegrees.entrySet()) {
                    if (e.getValue() > bestMatch) {
                        bestMatch = e.getValue();
                        nearestLabel = e.getKey();
                    }
                }
                if (nearestLabel >= 0) {
                    primaryCluster = nearestLabel;
                    for (Map<String, Double> center : clusterCenters) {
                        if (center.get("clusterLabel").intValue() == nearestLabel) {
                            primaryCenter = center;
                            break;
                        }
                    }
                    result.put("clusterLabel", primaryCluster);
                    result.put("inferredCluster", true);  // 标记为推断所得，便于前端展示
                }
            }
        } else if (primaryCluster != null) {
            // 无聚类中心缓存时，使用同聚类耕地均值作为近似中心
            primaryCenter = computeApproxCenter(primaryCluster);
            clusterMatchDegrees.put(primaryCluster, 85.0); // 默认匹配度
        }

        // 无聚类中心且无标签（如新耕地且聚类未执行成功）：使用综合得分做通用推荐，不依赖聚类
        if (primaryCluster == null) {
            return smartRecommendWithoutCluster(farmLand, result, allLands);
        }

        // 3. 主聚类匹配度
        double primaryMatchDegree = clusterMatchDegrees.getOrDefault(primaryCluster, 85.0);
        result.put("matchDegree", Math.round(primaryMatchDegree * 10.0) / 10.0);

        // 4. 添加聚类中心信息
        if (primaryCenter != null) {
            JSONObject centerInfo = new JSONObject();
            for (Map.Entry<String, Double> entry : primaryCenter.entrySet()) {
                if (!"clusterLabel".equals(entry.getKey())) {
                    centerInfo.put(entry.getKey(), Math.round(entry.getValue() * 100.0) / 100.0);
                }
            }
            result.put("clusterCenter", centerInfo);
        }

        // 5. 获取所有作物及反馈评分
        List<Crop> allCrops = cropMapper.listAll();
        Map<Integer, Double> cropRatings = getCropRatings(allCrops);

        // 计算经济效益范围（用于归一化）
        double maxBenefit = allCrops.stream()
                .mapToDouble(c -> c.getEconomicBenefit() != null ? c.getEconomicBenefit() : 0)
                .max().orElse(1);
        double minBenefit = allCrops.stream()
                .mapToDouble(c -> c.getEconomicBenefit() != null ? c.getEconomicBenefit() : 0)
                .min().orElse(0);

        // 6. 生成推荐理由（基于耕地特征）
        String landReason = generateLandReason(farmLand);
        result.put("recommendReason", landReason);

        // 7. 构建主推荐和跨聚类推荐列表
        JSONArray adaptCrops = new JSONArray();
        JSONArray crossClusterCrops = new JSONArray();

        for (Crop crop : allCrops) {
            boolean isPrimary = crop.getAdaptClusterLabel() != null
                    && crop.getAdaptClusterLabel().equals(primaryCluster);
            double clusterMatch = clusterMatchDegrees.getOrDefault(
                    crop.getAdaptClusterLabel(), 50.0);

            // 经济效益评分 (0-100)
            double economicScore = 60.0;
            if (crop.getEconomicBenefit() != null && maxBenefit > minBenefit) {
                economicScore = 40 + 60 * (crop.getEconomicBenefit() - minBenefit) / (maxBenefit - minBenefit);
            }

            // 用户反馈评分 (0-100)
            double feedbackScore = 60.0; // 默认分
            Double avgRating = cropRatings.get(crop.getId());
            if (avgRating != null && avgRating > 0) {
                feedbackScore = avgRating * 20; // 1-5 → 20-100
            }

            // 如果是跨聚类，对匹配度施加惩罚
            double adjustedMatch = isPrimary ? clusterMatch : clusterMatch * CROSS_CLUSTER_PENALTY;

            // 综合评分
            double comprehensiveScore = adjustedMatch * WEIGHT_MATCH
                    + economicScore * WEIGHT_ECONOMIC
                    + feedbackScore * WEIGHT_FEEDBACK;
            comprehensiveScore = Math.round(comprehensiveScore * 10.0) / 10.0;

            // 置信度
            String confidence = evaluateConfidence(adjustedMatch, avgRating);

            // 单个作物推荐理由
            String cropReason = generateCropReason(farmLand, crop, isPrimary, clusterMatch);

            JSONObject cropObj = new JSONObject();
            cropObj.put("id", crop.getId());
            cropObj.put("cropName", crop.getCropName());
            cropObj.put("adaptClusterLabel", crop.getAdaptClusterLabel());
            cropObj.put("economicBenefit", crop.getEconomicBenefit());
            cropObj.put("plantingSuggestion", crop.getPlantingSuggestion());
            cropObj.put("matchScore", comprehensiveScore);
            cropObj.put("matchDegree", Math.round(adjustedMatch * 10.0) / 10.0);
            cropObj.put("feedbackRating", avgRating != null ? Math.round(avgRating * 10.0) / 10.0 : null);
            cropObj.put("confidence", confidence);
            cropObj.put("recommendReason", cropReason);
            cropObj.put("isCrossCluster", !isPrimary);

            if (isPrimary) {
                adaptCrops.add(cropObj);
            } else {
                crossClusterCrops.add(cropObj);
            }
        }

        // 按综合评分排序
        sortByMatchScore(adaptCrops);
        sortByMatchScore(crossClusterCrops);

        // 跨聚类推荐只取前6个
        if (crossClusterCrops.size() > 6) {
            JSONArray trimmed = new JSONArray();
            for (int i = 0; i < 6; i++) {
                trimmed.add(crossClusterCrops.get(i));
            }
            crossClusterCrops = trimmed;
        }

        result.put("adaptCrops", adaptCrops);
        result.put("crossClusterCrops", crossClusterCrops);

        // 8. 各聚类的匹配度概览
        JSONArray clusterOverview = new JSONArray();
        for (Map.Entry<Integer, Double> entry : clusterMatchDegrees.entrySet()) {
            JSONObject co = new JSONObject();
            co.put("clusterLabel", entry.getKey());
            co.put("matchDegree", Math.round(entry.getValue() * 10.0) / 10.0);
            co.put("clusterName", getClusterName(entry.getKey()));
            co.put("isPrimary", entry.getKey().equals(primaryCluster));
            clusterOverview.add(co);
        }
        result.put("clusterOverview", clusterOverview);

        // 基于 data 目录下三个作物推荐数据集的 KNN 推荐（Crop_Recommendation / Crop_recommendation2 / Soil Properties and Weather）
        if (cropRecommendationDatasetService != null && cropRecommendationDatasetService.isLoaded()) {
            try {
                List<String> datasetSuggestedCrops = cropRecommendationDatasetService.suggestCropsFromDatasets(farmLand);
                result.put("datasetSuggestedCrops", datasetSuggestedCrops);
            } catch (Exception e) {
                result.put("datasetSuggestedCrops", new JSONArray());
            }
        }

        return result;
    }

    /**
     * 无聚类标签时的通用推荐（新耕地或聚类未执行成功时）：按经济效益与用户反馈综合排序
     */
    private JSONObject smartRecommendWithoutCluster(FarmLand farmLand, JSONObject result, List<FarmLand> allLands) {
        result.put("matchDegree", 75.0);
        result.put("recommendReason", generateLandReason(farmLand));
        result.put("inferredCluster", false);

        List<Crop> allCrops = cropMapper.listAll();
        Map<Integer, Double> cropRatings = getCropRatings(allCrops);

        double maxBenefit = allCrops.stream()
                .mapToDouble(c -> c.getEconomicBenefit() != null ? c.getEconomicBenefit() : 0)
                .max().orElse(1);
        double minBenefit = allCrops.stream()
                .mapToDouble(c -> c.getEconomicBenefit() != null ? c.getEconomicBenefit() : 0)
                .min().orElse(0);

        JSONArray adaptCrops = new JSONArray();
        for (Crop crop : allCrops) {
            double economicScore = 60.0;
            if (crop.getEconomicBenefit() != null && maxBenefit > minBenefit) {
                economicScore = 40 + 60 * (crop.getEconomicBenefit() - minBenefit) / (maxBenefit - minBenefit);
            }
            double feedbackScore = 60.0;
            Double avgRating = cropRatings.get(crop.getId());
            if (avgRating != null && avgRating > 0) {
                feedbackScore = avgRating * 20;
            }
            double matchDegree = 75.0;
            double comprehensiveScore = matchDegree * WEIGHT_MATCH + economicScore * WEIGHT_ECONOMIC + feedbackScore * WEIGHT_FEEDBACK;
            comprehensiveScore = Math.round(comprehensiveScore * 10.0) / 10.0;
            String confidence = evaluateConfidence(matchDegree, avgRating);

            JSONObject cropObj = new JSONObject();
            cropObj.put("id", crop.getId());
            cropObj.put("cropName", crop.getCropName());
            cropObj.put("adaptClusterLabel", crop.getAdaptClusterLabel());
            cropObj.put("economicBenefit", crop.getEconomicBenefit());
            cropObj.put("plantingSuggestion", crop.getPlantingSuggestion());
            cropObj.put("matchScore", comprehensiveScore);
            cropObj.put("matchDegree", matchDegree);
            cropObj.put("feedbackRating", avgRating != null ? Math.round(avgRating * 10.0) / 10.0 : null);
            cropObj.put("confidence", confidence);
            cropObj.put("recommendReason", "根据耕地条件与经济效益综合推荐（当前无聚类标签）");
            cropObj.put("isCrossCluster", false);
            adaptCrops.add(cropObj);
        }
        sortByMatchScore(adaptCrops);
        result.put("adaptCrops", adaptCrops);
        result.put("crossClusterCrops", new JSONArray());
        result.put("clusterOverview", new JSONArray());

        if (cropRecommendationDatasetService != null && cropRecommendationDatasetService.isLoaded()) {
            try {
                List<String> datasetSuggestedCrops = cropRecommendationDatasetService.suggestCropsFromDatasets(farmLand);
                result.put("datasetSuggestedCrops", datasetSuggestedCrops);
            } catch (Exception e) {
                result.put("datasetSuggestedCrops", new JSONArray());
            }
        } else {
            result.put("datasetSuggestedCrops", new JSONArray());
        }
        return result;
    }

    // ========== 内部算法方法 ==========

    /**
     * 计算各特征的归一化参数 (min, max)
     */
    private Map<String, double[]> computeNormParams(List<FarmLand> allLands) {
        Map<String, double[]> params = new HashMap<>();
        String[] features = {"soilFertility", "soilPh", "rainfall", "sunshine",
                "nitrogen", "phosphorus", "potassium", "avgTemperature"};

        for (String feat : features) {
            double min = Double.MAX_VALUE, max = Double.MIN_VALUE;
            for (FarmLand land : allLands) {
                Double val = getFeatureValue(land, feat);
                if (val != null) {
                    min = Math.min(min, val);
                    max = Math.max(max, val);
                }
            }
            if (min == Double.MAX_VALUE) { min = 0; max = 1; }
            if (max == min) { max = min + 1; }
            params.put(feat, new double[]{min, max});
        }
        return params;
    }

    /**
     * 从耕地对象提取特征向量
     */
    private double[] extractFeatureVector(FarmLand land) {
        return new double[]{
                land.getSoilFertility() != null ? land.getSoilFertility() : 0,
                land.getSoilPh() != null ? land.getSoilPh() : 0,
                land.getRainfall() != null ? land.getRainfall() : 0,
                land.getSunshine() != null ? land.getSunshine() : 0,
                land.getNitrogen() != null ? land.getNitrogen() : 0,
                land.getPhosphorus() != null ? land.getPhosphorus() : 0,
                land.getPotassium() != null ? land.getPotassium() : 0,
                land.getAvgTemperature() != null ? land.getAvgTemperature() : 0
        };
    }

    /**
     * 从聚类中心提取特征向量
     */
    private double[] extractCenterVector(Map<String, Double> center) {
        String[] features = {"soilFertility", "soilPh", "rainfall", "sunshine",
                "nitrogen", "phosphorus", "potassium", "avgTemperature"};
        double[] vector = new double[features.length];
        for (int i = 0; i < features.length; i++) {
            Double val = center.get(features[i]);
            vector[i] = val != null ? val : 0;
        }
        return vector;
    }

    /**
     * 计算归一化欧氏距离
     */
    private double normalizedEuclideanDistance(double[] v1, double[] v2, Map<String, double[]> normParams) {
        String[] features = {"soilFertility", "soilPh", "rainfall", "sunshine",
                "nitrogen", "phosphorus", "potassium", "avgTemperature"};
        double sumSq = 0;
        int count = 0;
        for (int i = 0; i < features.length; i++) {
            double[] minMax = normParams.get(features[i]);
            if (minMax == null) continue;
            double range = minMax[1] - minMax[0];
            if (range == 0) range = 1;
            double norm1 = (v1[i] - minMax[0]) / range;
            double norm2 = (v2[i] - minMax[0]) / range;
            sumSq += (norm1 - norm2) * (norm1 - norm2);
            count++;
        }
        return count > 0 ? Math.sqrt(sumSq / count) : 0;
    }

    /**
     * 将距离转换为匹配度评分 (0-100)
     * 使用高斯衰减函数：score = 100 * exp(-distance^2 / sigma^2)
     */
    private double distanceToScore(double distance) {
        double sigma = 0.5; // 控制衰减速度
        double score = 100 * Math.exp(-(distance * distance) / (sigma * sigma));
        return Math.max(0, Math.min(100, score));
    }

    /**
     * 计算近似聚类中心（取同聚类所有耕地的均值）
     */
    private Map<String, Double> computeApproxCenter(Integer clusterLabel) {
        List<FarmLand> clusterLands = farmLandMapper.getByClusterLabel(clusterLabel);
        if (clusterLands.isEmpty()) return new HashMap<>();

        String[] features = {"soilFertility", "soilPh", "rainfall", "sunshine",
                "nitrogen", "phosphorus", "potassium", "avgTemperature"};
        Map<String, Double> center = new HashMap<>();

        for (String feat : features) {
            double sum = 0;
            int count = 0;
            for (FarmLand land : clusterLands) {
                Double val = getFeatureValue(land, feat);
                if (val != null) {
                    sum += val;
                    count++;
                }
            }
            center.put(feat, count > 0 ? sum / count : 0);
        }
        return center;
    }

    /**
     * 获取所有作物的平均反馈评分
     */
    private Map<Integer, Double> getCropRatings(List<Crop> crops) {
        Map<Integer, Double> ratings = new HashMap<>();
        for (Crop crop : crops) {
            try {
                Double rating = feedbackMapper.avgRatingByCrop(crop.getId());
                if (rating != null && rating > 0) {
                    ratings.put(crop.getId(), rating);
                }
            } catch (Exception e) {
                // 忽略查询异常
            }
        }
        return ratings;
    }

    /**
     * 评估推荐置信度
     */
    private String evaluateConfidence(double matchDegree, Double feedbackRating) {
        if (matchDegree >= 80 && feedbackRating != null && feedbackRating >= 3.5) {
            return "高";
        } else if (matchDegree >= 60 || (feedbackRating != null && feedbackRating >= 3.0)) {
            return "中";
        } else {
            return "低";
        }
    }

    /**
     * 生成耕地级推荐理由
     */
    private String generateLandReason(FarmLand land) {
        List<String> reasons = new ArrayList<>();

        // 土壤肥力分析
        if (land.getSoilFertility() != null) {
            if (land.getSoilFertility() >= 30) {
                reasons.add("土壤有机质含量丰富(" + land.getSoilFertility() + "g/kg)，适合种植需肥量较大的作物");
            } else if (land.getSoilFertility() >= 20) {
                reasons.add("土壤肥力中等(" + land.getSoilFertility() + "g/kg)，适合大多数作物种植");
            } else {
                reasons.add("土壤肥力偏低(" + land.getSoilFertility() + "g/kg)，建议种植耐瘠薄作物或施足基肥");
            }
        }

        // pH分析
        if (land.getSoilPh() != null) {
            if (land.getSoilPh() < 5.5) {
                reasons.add("土壤偏酸性(pH=" + land.getSoilPh() + ")，适合喜酸作物如茶叶、蓝莓等");
            } else if (land.getSoilPh() > 7.5) {
                reasons.add("土壤偏碱性(pH=" + land.getSoilPh() + ")，适合耐碱作物如棉花、甜菜等");
            } else {
                reasons.add("土壤酸碱度适中(pH=" + land.getSoilPh() + ")，适合大多数作物生长");
            }
        }

        // 降水量分析
        if (land.getRainfall() != null) {
            if (land.getRainfall() >= 1000) {
                reasons.add("年降水量充沛(" + land.getRainfall() + "mm)，适合水稻等喜湿作物");
            } else if (land.getRainfall() >= 500) {
                reasons.add("年降水量适中(" + land.getRainfall() + "mm)，灌溉条件较好");
            } else {
                reasons.add("年降水量偏少(" + land.getRainfall() + "mm)，建议选择耐旱作物");
            }
        }

        // 氮磷钾分析
        if (land.getNitrogen() != null && land.getNitrogen() > 0) {
            if (land.getNitrogen() >= 200) {
                reasons.add("氮含量较高，有利于叶菜类和禾本科作物生长");
            } else if (land.getNitrogen() < 80) {
                reasons.add("氮含量偏低，建议种植固氮作物如大豆或适当追施氮肥");
            }
        }

        if (land.getPotassium() != null && land.getPotassium() > 0) {
            if (land.getPotassium() >= 200) {
                reasons.add("钾含量充足，有利于根茎类作物和果实品质提升");
            }
        }

        return reasons.isEmpty() ? "根据聚类分析结果，该耕地条件与推荐作物生长需求匹配" : String.join("；", reasons) + "。";
    }

    /**
     * 生成单个作物推荐理由
     */
    private String generateCropReason(FarmLand land, Crop crop, boolean isPrimary, double matchDegree) {
        StringBuilder sb = new StringBuilder();

        if (isPrimary) {
            sb.append("该作物与耕地同属");
            sb.append(getClusterName(land.getClusterLabel()));
            sb.append("类型，匹配度").append(String.format("%.1f", matchDegree)).append("%");
        } else {
            sb.append("跨聚类推荐：该作物适应");
            sb.append(getClusterName(crop.getAdaptClusterLabel()));
            sb.append("类型耕地，与当前耕地有一定适配性");
        }

        if (crop.getEconomicBenefit() != null && crop.getEconomicBenefit() >= 3000) {
            sb.append("，经济效益较高(").append(crop.getEconomicBenefit().intValue()).append("元/亩)");
        }

        return sb.toString();
    }

    /**
     * 获取聚类名称
     */
    private String getClusterName(Integer clusterLabel) {
        if (clusterLabel == null) return "未知";
        switch (clusterLabel) {
            case 0: return "中等肥力碱性型";
            case 1: return "高肥力高钾型";
            case 2: return "低肥力低氮型";
            case 3: return "良好肥力均衡型";
            default: return "聚类" + clusterLabel;
        }
    }

    /**
     * 获取耕地某个特征的值
     */
    private Double getFeatureValue(FarmLand land, String feature) {
        switch (feature) {
            case "soilFertility": return land.getSoilFertility() != null ? land.getSoilFertility().doubleValue() : null;
            case "soilPh": return land.getSoilPh() != null ? land.getSoilPh().doubleValue() : null;
            case "rainfall": return land.getRainfall() != null ? land.getRainfall().doubleValue() : null;
            case "sunshine": return land.getSunshine() != null ? land.getSunshine().doubleValue() : null;
            case "nitrogen": return land.getNitrogen() != null ? land.getNitrogen().doubleValue() : null;
            case "phosphorus": return land.getPhosphorus() != null ? land.getPhosphorus().doubleValue() : null;
            case "potassium": return land.getPotassium() != null ? land.getPotassium().doubleValue() : null;
            case "avgTemperature": return land.getAvgTemperature() != null ? land.getAvgTemperature().doubleValue() : null;
            default: return null;
        }
    }

    /**
     * 按matchScore降序排序JSONArray
     */
    private void sortByMatchScore(JSONArray array) {
        List<JSONObject> list = new ArrayList<>();
        for (int i = 0; i < array.size(); i++) {
            list.add(array.getJSONObject(i));
        }
        list.sort((a, b) -> Double.compare(
                b.getDoubleValue("matchScore"),
                a.getDoubleValue("matchScore")
        ));
        array.clear();
        array.addAll(list);
    }
}
