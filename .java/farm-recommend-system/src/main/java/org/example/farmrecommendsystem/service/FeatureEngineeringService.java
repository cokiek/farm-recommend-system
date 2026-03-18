package org.example.farmrecommendsystem.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.example.farmrecommendsystem.entity.FarmLand;
import org.example.farmrecommendsystem.entity.Crop;
import org.example.farmrecommendsystem.mapper.FarmLandMapper;
import org.example.farmrecommendsystem.mapper.CropMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 特征工程服务类
 * 提供特征预处理、特征选择、特征转换、特征生成、统计分析等功能
 */
@Service
public class FeatureEngineeringService {

    @Autowired
    private FarmLandMapper farmLandMapper;

    @Autowired
    private CropMapper cropMapper;

    /**
     * 获取所有可用的特征列表
     */
    public JSONObject getFeatureList() {
        JSONObject result = new JSONObject();
        
        // 耕地特征
        List<String> landFeatures = Arrays.asList(
            "soilFertility", "soilPh", "rainfall", "sunshine", 
            "nitrogen", "phosphorus", "potassium", "avgTemperature",
            "frostFreePeriod", "clusterLabel"
        );
        
        // 衍生特征（待生成）
        List<String> derivedFeatures = Arrays.asList(
            "soilQualityIndex", "climateScore", "nutrientBalance", 
            "suitabilityScore", "growthDaysEstimate"
        );
        
        result.put("landFeatures", landFeatures);
        result.put("derivedFeatures", derivedFeatures);
        result.put("totalFeatures", landFeatures.size() + derivedFeatures.size());
        int count = farmLandMapper.listAll().size();
        result.put("farmlandCount", count);
        
        return result;
    }

    // ==================== 特征预处理模块 ====================
    
    /**
     * 特征预处理 - 缺失值分析
     */
    public JSONObject analyzeMissingValues() {
        JSONObject result = new JSONObject();
        List<FarmLand> lands = farmLandMapper.listAll();
        
        String[] features = {"soilFertility", "soilPh", "rainfall", "sunshine", 
            "nitrogen", "phosphorus", "potassium", "avgTemperature", "frostFreePeriod"};
        
        JSONArray missingAnalysis = new JSONArray();
        
        for (String feature : features) {
            int totalCount = lands.size();
            int missingCount = 0;
            float minVal = Float.MAX_VALUE, maxVal = 0, sumVal = 0;
            int validCount = 0;
            
            for (FarmLand land : lands) {
                Object value = getFeatureValue(land, feature);
                if (value == null) {
                    missingCount++;
                } else {
                    float val = ((Number) value).floatValue();
                    minVal = Math.min(minVal, val);
                    maxVal = Math.max(maxVal, val);
                    sumVal += val;
                    validCount++;
                }
            }
            
            JSONObject featureAnalysis = new JSONObject();
            featureAnalysis.put("feature", feature);
            featureAnalysis.put("totalCount", totalCount);
            featureAnalysis.put("missingCount", missingCount);
            featureAnalysis.put("missingRate", Math.round((float) missingCount / totalCount * 10000) / 100.0);
            featureAnalysis.put("validCount", validCount);
            featureAnalysis.put("min", validCount > 0 ? Math.round(minVal * 100) / 100.0 : null);
            featureAnalysis.put("max", validCount > 0 ? Math.round(maxVal * 100) / 100.0 : null);
            featureAnalysis.put("mean", validCount > 0 ? Math.round(sumVal / validCount * 100) / 100.0 : null);
            
            missingAnalysis.add(featureAnalysis);
        }
        
        result.put("missingAnalysis", missingAnalysis);
        
        // 总体统计
        int totalFeatures = features.length * lands.size();
        int totalMissing = 0;
        for (int i = 0; i < missingAnalysis.size(); i++) {
            totalMissing += missingAnalysis.getJSONObject(i).getIntValue("missingCount");
        }
        
        result.put("overallMissingRate", Math.round((float) totalMissing / totalFeatures * 10000) / 100.0);
        
        return result;
    }
    
    /**
     * 缺失值填充
     */
    public JSONArray fillMissingValues(String method) {
        List<FarmLand> lands = farmLandMapper.listAll();
        String[] features = {"nitrogen", "phosphorus", "potassium", "avgTemperature", "frostFreePeriod"};
        
        JSONArray filledData = new JSONArray();
        
        for (FarmLand land : lands) {
            JSONObject obj = new JSONObject();
            obj.put("landCode", land.getLandCode());
            
            for (String feature : features) {
                Object value = getFeatureValue(land, feature);
                Object filledValue = value;
                
                if (value == null) {
                    // 使用指定方法填充
                    if ("mean".equals(method)) {
                        filledValue = calculateMean(lands, feature);
                    } else if ("median".equals(method)) {
                        filledValue = calculateMedian(lands, feature);
                    } else if ("zero".equals(method)) {
                        filledValue = 0.0;
                    } else {
                        filledValue = calculateMean(lands, feature);
                    }
                }
                
                obj.put(feature, filledValue);
            }
            
            filledData.add(obj);
        }
        
        return filledData;
    }
    
    /**
     * 异常值检测 - 使用IQR方法
     */
    public JSONObject detectOutliers() {
        JSONObject result = new JSONObject();
        List<FarmLand> lands = farmLandMapper.listAll();
        
        String[] features = {"soilFertility", "soilPh", "rainfall", "sunshine", 
            "nitrogen", "phosphorus", "potassium", "avgTemperature"};
        
        JSONArray outliersAnalysis = new JSONArray();
        
        for (String feature : features) {
            List<Float> values = new ArrayList<>();
            Map<String, Object> landValues = new HashMap<>();
            
            for (FarmLand land : lands) {
                Object value = getFeatureValue(land, feature);
                if (value != null) {
                    float val = ((Number) value).floatValue();
                    values.add(val);
                    landValues.put(land.getLandCode(), val);
                }
            }
            
            if (values.isEmpty()) continue;
            
            // 计算IQR
            Collections.sort(values);
            int q1Index = values.size() / 4;
            int q3Index = values.size() * 3 / 4;
            float q1 = values.get(q1Index);
            float q3 = values.get(q3Index);
            float iqr = q3 - q1;
            float lowerBound = q1 - 1.5f * iqr;
            float upperBound = q3 + 1.5f * iqr;
            
            // 找出异常值
            JSONArray outlierItems = new JSONArray();
            int outlierCount = 0;
            
            for (FarmLand land : lands) {
                Object value = getFeatureValue(land, feature);
                if (value != null) {
                    float val = ((Number) value).floatValue();
                    if (val < lowerBound || val > upperBound) {
                        JSONObject outlierItem = new JSONObject();
                        outlierItem.put("landCode", land.getLandCode());
                        outlierItem.put("value", val);
                        outlierItem.put("bound", val < lowerBound ? "lower" : "upper");
                        outlierItems.add(outlierItem);
                        outlierCount++;
                    }
                }
            }
            
            JSONObject featureAnalysis = new JSONObject();
            featureAnalysis.put("feature", feature);
            featureAnalysis.put("q1", Math.round(q1 * 100) / 100.0);
            featureAnalysis.put("q3", Math.round(q3 * 100) / 100.0);
            featureAnalysis.put("iqr", Math.round(iqr * 100) / 100.0);
            featureAnalysis.put("lowerBound", Math.round(lowerBound * 100) / 100.0);
            featureAnalysis.put("upperBound", Math.round(upperBound * 100) / 100.0);
            featureAnalysis.put("outlierCount", outlierCount);
            featureAnalysis.put("outlierRate", Math.round((float) outlierCount / lands.size() * 10000) / 100.0);
            featureAnalysis.put("outliers", outlierItems);
            
            outliersAnalysis.add(featureAnalysis);
        }
        
        result.put("outliersAnalysis", outliersAnalysis);
        
        return result;
    }
    
    /**
     * 特征标准化
     */
    public JSONObject standardizeFeatures(String method) {
        JSONObject result = new JSONObject();
        List<FarmLand> lands = farmLandMapper.listAll();
        
        String[] features = {"soilFertility", "soilPh", "rainfall", "sunshine", 
            "nitrogen", "phosphorus", "potassium", "avgTemperature"};
        
        JSONArray standardizedData = new JSONArray();
        JSONArray standardizationParams = new JSONArray();
        
        for (String feature : features) {
            List<Float> values = new ArrayList<>();
            for (FarmLand land : lands) {
                Object value = getFeatureValue(land, feature);
                if (value != null) {
                    values.add(((Number) value).floatValue());
                }
            }
            
            if (values.isEmpty()) continue;
            
            float mean = (float) values.stream().mapToDouble(Float::doubleValue).average().orElse(0);
            double variance = values.stream().mapToDouble(v -> Math.pow(v - mean, 2)).average().orElse(0);
            double std = Math.sqrt(variance);
            
            JSONObject param = new JSONObject();
            param.put("feature", feature);
            param.put("mean", Math.round(mean * 100) / 100.0);
            param.put("std", Math.round(std * 100) / 100.0);
            param.put("min", Collections.min(values));
            param.put("max", Collections.max(values));
            standardizationParams.add(param);
            
            // 标准化处理
            for (FarmLand land : lands) {
                Object value = getFeatureValue(land, feature);
                if (value != null) {
                    float val = ((Number) value).floatValue();
                    double standardizedVal;
                    
                    if ("z-score".equals(method)) {
                        standardizedVal = std > 0 ? (val - mean) / std : 0;
                    } else if ("min-max".equals(method)) {
                        float minVal = Collections.min(values);
                        float maxVal = Collections.max(values);
                        standardizedVal = maxVal > minVal ? (val - minVal) / (maxVal - minVal) : 0;
                    } else {
                        standardizedVal = val;
                    }
                    
                    // 找到对应的JSON对象或创建新的
                    JSONObject existingObj = standardizedData.stream()
                        .filter(o -> ((JSONObject) o).getString("landCode").equals(land.getLandCode()))
                        .map(o -> (JSONObject) o)
                        .findFirst()
                        .orElse(null);
                    
                    if (existingObj == null) {
                        JSONObject obj = new JSONObject();
                        obj.put("landCode", land.getLandCode());
                        obj.put(feature, Math.round(standardizedVal * 1000) / 1000.0);
                        standardizedData.add(obj);
                    } else {
                        existingObj.put(feature, Math.round(standardizedVal * 1000) / 1000.0);
                    }
                }
            }
        }
        
        result.put("standardizedData", standardizedData);
        result.put("standardizationParams", standardizationParams);
        
        return result;
    }

    // ==================== 特征选择模块 ====================
    
    /**
     * 相关性分析
     */
    public JSONObject analyzeCorrelation() {
        JSONObject result = new JSONObject();
        List<FarmLand> lands = farmLandMapper.listAll();
        
        String[] features = {"soilFertility", "soilPh", "rainfall", "sunshine", 
            "nitrogen", "phosphorus", "potassium", "avgTemperature"};
        
        // 计算特征之间的相关系数矩阵
        JSONArray correlationMatrix = new JSONArray();
        
        for (int i = 0; i < features.length; i++) {
            String feature1 = features[i];
            List<Float> values1 = getFeatureValues(lands, feature1);
            
            for (int j = i; j < features.length; j++) {
                String feature2 = features[j];
                List<Float> values2 = getFeatureValues(lands, feature2);
                
                double correlation = calculatePearsonCorrelation(values1, values2);
                
                JSONObject corr = new JSONObject();
                corr.put("feature1", feature1);
                corr.put("feature2", feature2);
                corr.put("correlation", Math.round(correlation * 1000) / 1000.0);
                
                // 标记高相关特征对
                if (i != j && Math.abs(correlation) > 0.7) {
                    corr.put("highCorrelation", true);
                }
                
                correlationMatrix.add(corr);
            }
        }
        
        result.put("correlationMatrix", correlationMatrix);
        
        // 分析与聚类标签的相关性
        JSONArray clusterCorrelation = new JSONArray();
        for (String feature : features) {
            List<Float> featureValues = getFeatureValues(lands, feature);
            List<Integer> clusterLabels = lands.stream()
                .map(FarmLand::getClusterLabel)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
            
            if (featureValues.size() == clusterLabels.size()) {
                double correlation = calculatePearsonCorrelation(
                    featureValues, 
                    clusterLabels.stream().map(Integer::floatValue).collect(Collectors.toList())
                );
                
                JSONObject corr = new JSONObject();
                corr.put("feature", feature);
                corr.put("correlationWithCluster", Math.round(correlation * 1000) / 1000.0);
                corr.put("importance", Math.abs(correlation) > 0.3 ? "high" : (Math.abs(correlation) > 0.1 ? "medium" : "low"));
                clusterCorrelation.add(corr);
            }
        }
        
        result.put("clusterCorrelation", clusterCorrelation);
        
        return result;
    }
    
    /**
     * 基于随机森林的特征重要性分析
     */
    public JSONObject analyzeFeatureImportance() {
        JSONObject result = new JSONObject();
        
        // 获取数据（在方法开头声明，catch块也能访问）
        List<FarmLand> lands = farmLandMapper.listAll();
        
        try {
            // 调用Python脚本进行特征重要性分析
            ProcessBuilder pb = new ProcessBuilder(
                "C:\\Users\\86191\\AppData\\Local\\Programs\\Python\\Python39\\python.exe",
                "D:\\Graduation Project\\.java\\farm-recommend-system\\src\\main\\resources\\static\\scripts\\feature_importance.py"
            );
            pb.redirectErrorStream(false);
            Process process = pb.start();
            
            // 准备数据
            JSONArray landArray = new JSONArray();
            
            for (FarmLand land : lands) {
                JSONObject obj = new JSONObject();
                obj.put("landCode", land.getLandCode());
                obj.put("soilFertility", land.getSoilFertility());
                obj.put("soilPh", land.getSoilPh());
                obj.put("rainfall", land.getRainfall());
                obj.put("sunshine", land.getSunshine());
                obj.put("nitrogen", land.getNitrogen());
                obj.put("phosphorus", land.getPhosphorus());
                obj.put("potassium", land.getPotassium());
                obj.put("avgTemperature", land.getAvgTemperature());
                if (land.getClusterLabel() != null) {
                    obj.put("clusterLabel", land.getClusterLabel());
                }
                landArray.add(obj);
            }
            
            java.io.OutputStream os = process.getOutputStream();
            os.write(landArray.toJSONString().getBytes("UTF-8"));
            os.flush();
            os.close();
            
            // 读取结果
            java.io.BufferedReader reader = new java.io.BufferedReader(
                new java.io.InputStreamReader(process.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            reader.close();
            process.waitFor();
            
            String output = sb.toString();
            if (output.startsWith("{")) {
                result = JSONObject.parseObject(output);
            } else {
                // 如果脚本不存在，返回Java实现的结果
                result = calculateFeatureImportanceLocal(lands);
            }
        } catch (Exception e) {
            e.printStackTrace();
            result = calculateFeatureImportanceLocal(lands);
        }
        
        return result;
    }
    
    /**
     * 本地计算特征重要性（简化版）
     */
    private JSONObject calculateFeatureImportanceLocal(List<FarmLand> lands) {
        JSONObject result = new JSONObject();
        String[] features = {"soilFertility", "soilPh", "rainfall", "sunshine", 
            "nitrogen", "phosphorus", "potassium", "avgTemperature"};
        
        // 基于与聚类标签的相关性计算重要性
        JSONArray importanceList = new JSONArray();
        
        for (String feature : features) {
            List<Float> featureValues = getFeatureValues(lands, feature);
            List<Integer> clusterLabels = lands.stream()
                .map(FarmLand::getClusterLabel)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
            
            double importance = 0;
            if (featureValues.size() == clusterLabels.size()) {
                List<Float> clusterFloat = clusterLabels.stream().map(Integer::floatValue).collect(Collectors.toList());
                importance = Math.abs(calculatePearsonCorrelation(featureValues, clusterFloat));
            }
            
            JSONObject imp = new JSONObject();
            imp.put("feature", feature);
            imp.put("importance", Math.round(importance * 1000) / 1000.0);
            imp.put("rank", 0);
            importanceList.add(imp);
        }
        
        // 按重要性排序
        List<JSONObject> sorted = importanceList.stream()
            .map(o -> (JSONObject) o)
            .sorted((a, b) -> Float.compare(b.getFloat("importance"), a.getFloat("importance")))
            .collect(Collectors.toList());
        
        for (int i = 0; i < sorted.size(); i++) {
            sorted.get(i).put("rank", i + 1);
        }
        
        result.put("featureImportance", sorted);
        
        return result;
    }

    // ==================== 特征转换模块 ====================
    
    /**
     * 独热编码
     */
    public JSONObject oneHotEncode(String feature) {
        JSONObject result = new JSONObject();
        List<FarmLand> lands = farmLandMapper.listAll();
        
        if ("soilTexture".equals(feature)) {
            // 获取所有土壤质地类型
            Set<String> textures = lands.stream()
                .map(FarmLand::getSoilTexture)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
            
            JSONArray encodedData = new JSONArray();
            
            for (FarmLand land : lands) {
                JSONObject obj = new JSONObject();
                obj.put("landCode", land.getLandCode());
                
                for (String texture : textures) {
                    obj.put("soilTexture_" + texture, 
                        texture.equals(land.getSoilTexture()) ? 1 : 0);
                }
                
                encodedData.add(obj);
            }
            
            result.put("encodedData", encodedData);
            result.put("categories", textures);
            result.put("encodedFeatureCount", textures.size());
        }
        
        return result;
    }
    
    /**
     * 特征分箱（离散化）
     */
    public JSONObject binFeatures(String feature, int binCount, String method) {
        JSONObject result = new JSONObject();
        List<FarmLand> lands = farmLandMapper.listAll();
        
        List<Float> values = getFeatureValues(lands, feature);
        if (values.isEmpty()) return result;
        
        Collections.sort(values);
        
        List<Float> binEdges = new ArrayList<>();
        
        if ("equal-width".equals(method)) {
            float min = values.get(0);
            float max = values.get(values.size() - 1);
            float width = (max - min) / binCount;
            
            for (int i = 0; i <= binCount; i++) {
                binEdges.add(min + i * width);
            }
        } else if ("equal-frequency".equals(method)) {
            int sizePerBin = values.size() / binCount;
            for (int i = 0; i < binCount; i++) {
                binEdges.add(values.get(i * sizePerBin));
            }
            binEdges.add(values.get(values.size() - 1));
        }
        
        // 对每个耕地进行分箱
        JSONArray binnedData = new JSONArray();
        Map<Integer, List<String>> binDistribution = new HashMap<>();
        
        for (FarmLand land : lands) {
            Object value = getFeatureValue(land, feature);
            if (value != null) {
                float val = ((Number) value).floatValue();
                int binIndex = 0;
                
                for (int i = 0; i < binEdges.size() - 1; i++) {
                    if (val >= binEdges.get(i) && val < binEdges.get(i + 1)) {
                        binIndex = i;
                        break;
                    }
                }
                
                JSONObject obj = new JSONObject();
                obj.put("landCode", land.getLandCode());
                obj.put("originalValue", val);
                obj.put("binIndex", binIndex);
                obj.put("binLabel", feature + "_" + (binIndex + 1));
                
                binnedData.add(obj);
                binDistribution.computeIfAbsent(binIndex, k -> new ArrayList<>()).add(land.getLandCode());
            }
        }
        
        result.put("binnedData", binnedData);
        result.put("binEdges", binEdges);
        result.put("binDistribution", binDistribution);
        result.put("binCount", binCount);
        
        return result;
    }
    
    /**
     * 特征组合
     */
    public JSONObject createFeatureCombinations(String[] features, String operation) {
        JSONObject result = new JSONObject();
        List<FarmLand> lands = farmLandMapper.listAll();
        
        JSONArray combinedData = new JSONArray();
        
        for (FarmLand land : lands) {
            JSONObject obj = new JSONObject();
            obj.put("landCode", land.getLandCode());
            
            // 计算组合特征
            if ("multiply".equals(operation)) {
                double product = 1.0;
                for (String feature : features) {
                    Object value = getFeatureValue(land, feature);
                    if (value != null) {
                        product *= ((Number) value).doubleValue();
                    }
                }
                obj.put("combinedFeature", Math.round(product * 1000) / 1000.0);
            } else if ("divide".equals(operation) && features.length >= 2) {
                Object v1 = getFeatureValue(land, features[0]);
                Object v2 = getFeatureValue(land, features[1]);
                if (v1 != null && v2 != null) {
                    double v2Val = ((Number) v2).doubleValue();
                    if (v2Val != 0) {
                        obj.put("combinedFeature", Math.round(((Number) v1).doubleValue() / v2Val * 1000) / 1000.0);
                    }
                }
            } else if ("add".equals(operation)) {
                double sum = 0.0;
                for (String feature : features) {
                    Object value = getFeatureValue(land, feature);
                    if (value != null) {
                        sum += ((Number) value).doubleValue();
                    }
                }
                obj.put("combinedFeature", Math.round(sum * 1000) / 1000.0);
            }
            
            combinedData.add(obj);
        }
        
        result.put("combinedData", combinedData);
        result.put("combinedFeatures", String.join("_", features));
        result.put("operation", operation);
        
        return result;
    }

    // ==================== 特征生成模块 ====================
    
    /**
     * 生成衍生特征
     */
    public JSONObject generateDerivedFeatures() {
        JSONObject result = new JSONObject();
        List<FarmLand> lands = farmLandMapper.listAll();
        
        JSONArray derivedData = new JSONArray();
        
        // 计算全局统计值用于归一化
        Map<String, Float> featureStats = calculateFeatureStats(lands);
        
        for (FarmLand land : lands) {
            JSONObject derived = new JSONObject();
            derived.put("landCode", land.getLandCode());
            
            // 1. 土壤质量指数 (Soil Quality Index)
            // 综合土壤肥力、pH值、氮磷钾含量
            Float soilFertility = land.getSoilFertility();
            Float soilPh = land.getSoilPh();
            Float nitrogen = land.getNitrogen();
            Float phosphorus = land.getPhosphorus();
            Float potassium = land.getPotassium();
            
            if (soilFertility != null && soilPh != null) {
                // 土壤质量指数 = 肥力标准化 * 0.3 + pH适宜度 * 0.2 + 养分综合 * 0.5
                double phSuitability = 1 - Math.abs(soilPh - 7) / 7; // pH接近7最好
                double nutrientScore = 0;
                int nutrientCount = 0;
                if (nitrogen != null) { nutrientScore += nitrogen / featureStats.getOrDefault("nitrogenMax", 1f); nutrientCount++; }
                if (phosphorus != null) { nutrientScore += phosphorus / featureStats.getOrDefault("phosphorusMax", 1f); nutrientCount++; }
                if (potassium != null) { nutrientScore += potassium / featureStats.getOrDefault("potassiumMax", 1f); nutrientCount++; }
                nutrientScore = nutrientCount > 0 ? nutrientScore / nutrientCount : 0;
                
                double soilQualityIndex = (soilFertility / 100 * 0.3) + (phSuitability * 0.2) + (nutrientScore * 0.5);
                derived.put("soilQualityIndex", Math.round(soilQualityIndex * 1000) / 1000.0);
            }
            
            // 2. 气候适宜度评分 (Climate Score)
            // 综合降水量、日照时长、年均温
            Float rainfall = land.getRainfall();
            Float sunshine = land.getSunshine();
            Float avgTemp = land.getAvgTemperature();
            
            if (rainfall != null && sunshine != null && avgTemp != null) {
                // 假设最适宜：降水800-1500mm，日照2000-3000h，温度15-25°C
                double rainfallScore = rainfall >= 800 && rainfall <= 1500 ? 1.0 : 
                    Math.max(0, 1 - Math.abs(rainfall - 1200) / 800.0);
                double sunshineScore = sunshine >= 2000 && sunshine <= 3000 ? 1.0 :
                    Math.max(0, 1 - Math.abs(sunshine - 2500) / 1500.0);
                double tempScore = avgTemp >= 15 && avgTemp <= 25 ? 1.0 :
                    Math.max(0, 1 - Math.abs(avgTemp - 20) / 15.0);
                
                double climateScore = (rainfallScore * 0.4) + (sunshineScore * 0.3) + (tempScore * 0.3);
                derived.put("climateScore", Math.round(climateScore * 1000) / 1000.0);
            }
            
            // 3. 养分平衡度 (Nutrient Balance)
            // 氮磷钾比例是否均衡
            if (nitrogen != null && phosphorus != null && potassium != null) {
                double total = nitrogen + phosphorus + potassium;
                if (total > 0) {
                    double nRatio = nitrogen / total;
                    double pRatio = phosphorus / total;
                    double kRatio = potassium / total;
                    // 理想比例约为 1:1:1，越接近越好
                    double balanceScore = 1 - (Math.abs(nRatio - 0.33) + Math.abs(pRatio - 0.33) + Math.abs(kRatio - 0.33));
                    derived.put("nutrientBalance", Math.round(balanceScore * 1000) / 1000.0);
                }
            }
            
            // 4. 综合适宜度评分 (Suitability Score)
            if (derived.containsKey("soilQualityIndex") && derived.containsKey("climateScore")) {
                double suitabilityScore = derived.getDouble("soilQualityIndex") * 0.5 + 
                    derived.getDouble("climateScore") * 0.5;
                derived.put("suitabilityScore", Math.round(suitabilityScore * 1000) / 1000.0);
            }
            
            // 5. 无霜期生长天数估算
            if (land.getFrostFreePeriod() != null && avgTemp != null) {
                // 假设有效生长温度需要日均温 > 10°C
                int effectiveGrowthDays = (int) (land.getFrostFreePeriod() * (avgTemp / 30.0));
                derived.put("growthDaysEstimate", effectiveGrowthDays);
            }
            
            derivedData.add(derived);
        }
        
        result.put("derivedData", derivedData);
        result.put("featureDescriptions", getDerivedFeatureDescriptions());
        
        return result;
    }
    
    /**
     * 获取衍生特征描述
     */
    private JSONObject getDerivedFeatureDescriptions() {
        JSONObject descriptions = new JSONObject();
        descriptions.put("soilQualityIndex", "土壤质量综合指数，考虑肥力、pH值和养分含量");
        descriptions.put("climateScore", "气候适宜度评分，综合降水、日照和温度");
        descriptions.put("nutrientBalance", "氮磷钾养分平衡度，反映土壤养分均衡程度");
        descriptions.put("suitabilityScore", "综合适宜度评分，综合土壤和气候条件");
        descriptions.put("growthDaysEstimate", "估算的有效生长天数");
        return descriptions;
    }

    // ==================== 统计分析模块 ====================
    
    /**
     * 特征描述性统计
     */
    public JSONObject getDescriptiveStatistics() {
        JSONObject result = new JSONObject();
        List<FarmLand> lands = farmLandMapper.listAll();
        
        String[] features = {"soilFertility", "soilPh", "rainfall", "sunshine", 
            "nitrogen", "phosphorus", "potassium", "avgTemperature", "frostFreePeriod"};
        
        JSONArray statistics = new JSONArray();
        
        for (String feature : features) {
            List<Float> values = getFeatureValues(lands, feature);
            
            if (values.isEmpty()) continue;
            
            Collections.sort(values);
            
            JSONObject stats = new JSONObject();
            stats.put("feature", feature);
            stats.put("count", values.size());
            stats.put("mean", Math.round(calculateMean(values) * 100) / 100.0);
            stats.put("median", Math.round(calculateMedian(values) * 100) / 100.0);
            stats.put("std", Math.round(calculateStd(values) * 100) / 100.0);
            stats.put("min", values.get(0));
            stats.put("max", values.get(values.size() - 1));
            stats.put("q1", values.get(values.size() / 4));
            stats.put("q3", values.get(values.size() * 3 / 4));
            
            // 计算偏度和峰度（简化版）
            double mean = calculateMean(values);
            double std = calculateStd(values);
            double skewness = values.stream()
                .mapToDouble(v -> Math.pow((v - mean) / std, 3))
                .average()
                .orElse(0);
            double kurtosis = values.stream()
                .mapToDouble(v -> Math.pow((v - mean) / std, 4))
                .average()
                .orElse(0) - 3;
            
            stats.put("skewness", Math.round(skewness * 100) / 100.0);
            stats.put("kurtosis", Math.round(kurtosis * 100) / 100.0);
            
            statistics.add(stats);
        }
        
        result.put("statistics", statistics);
        
        return result;
    }
    
    /**
     * 特征分布分析
     */
    public JSONObject analyzeDistribution(String feature, int binCount) {
        JSONObject result = new JSONObject();
        List<FarmLand> lands = farmLandMapper.listAll();
        
        List<Float> values = getFeatureValues(lands, feature);
        
        if (values.isEmpty()) return result;
        
        Collections.sort(values);
        
        // 等宽分箱
        float min = values.get(0);
        float max = values.get(values.size() - 1);
        float width = (max - min) / binCount;
        
        JSONArray distribution = new JSONArray();
        Map<String, Integer> histogram = new LinkedHashMap<>();
        
        for (int i = 0; i < binCount; i++) {
            String binLabel = String.format("%.1f-%.1f", min + i * width, min + (i + 1) * width);
            histogram.put(binLabel, 0);
        }
        
        for (Float value : values) {
            int binIndex = (int) ((value - min) / width);
            if (binIndex >= binCount) binIndex = binCount - 1;
            
            String binLabel = String.format("%.1f-%.1f", min + binIndex * width, min + (binIndex + 1) * width);
            histogram.put(binLabel, histogram.getOrDefault(binLabel, 0) + 1);
        }
        
        for (Map.Entry<String, Integer> entry : histogram.entrySet()) {
            JSONObject bin = new JSONObject();
            bin.put("range", entry.getKey());
            bin.put("count", entry.getValue());
            bin.put("percentage", Math.round((float) entry.getValue() / values.size() * 10000) / 100.0);
            distribution.add(bin);
        }
        
        result.put("feature", feature);
        result.put("distribution", distribution);
        result.put("totalCount", values.size());
        
        return result;
    }

    // ==================== 辅助方法 ====================
    
    private Object getFeatureValue(FarmLand land, String feature) {
        try {
            java.lang.reflect.Field field = FarmLand.class.getDeclaredField(feature);
            field.setAccessible(true);
            return field.get(land);
        } catch (Exception e) {
            return null;
        }
    }
    
    private List<Float> getFeatureValues(List<FarmLand> lands, String feature) {
        List<Float> values = new ArrayList<>();
        for (FarmLand land : lands) {
            Object value = getFeatureValue(land, feature);
            if (value != null) {
                values.add(((Number) value).floatValue());
            }
        }
        return values;
    }
    
    private float calculateMean(List<FarmLand> lands, String feature) {
        List<Float> values = getFeatureValues(lands, feature);
        return values.isEmpty() ? 0 : calculateMean(values);
    }
    
    private float calculateMean(List<Float> values) {
        return (float) values.stream().mapToDouble(Float::doubleValue).average().orElse(0);
    }
    
    private float calculateMedian(List<FarmLand> lands, String feature) {
        List<Float> values = getFeatureValues(lands, feature);
        return calculateMedian(values);
    }
    
    private float calculateMedian(List<Float> values) {
        if (values.isEmpty()) return 0;
        Collections.sort(values);
        int mid = values.size() / 2;
        return values.size() % 2 == 0 ? 
            (values.get(mid - 1) + values.get(mid)) / 2 : values.get(mid);
    }
    
    private float calculateStd(List<Float> values) {
        if (values.isEmpty()) return 0;
        double mean = values.stream().mapToDouble(Float::doubleValue).average().orElse(0);
        double variance = values.stream().mapToDouble(v -> Math.pow(v - mean, 2)).average().orElse(0);
        return (float) Math.sqrt(variance);
    }
    
    private double calculatePearsonCorrelation(List<Float> x, List<Float> y) {
        if (x.size() != y.size() || x.isEmpty()) return 0;
        
        double meanX = x.stream().mapToDouble(Float::doubleValue).average().orElse(0);
        double meanY = y.stream().mapToDouble(Float::doubleValue).average().orElse(0);
        
        double sumXY = 0, sumX2 = 0, sumY2 = 0;
        for (int i = 0; i < x.size(); i++) {
            double dx = x.get(i) - meanX;
            double dy = y.get(i) - meanY;
            sumXY += dx * dy;
            sumX2 += dx * dx;
            sumY2 += dy * dy;
        }
        
        if (sumX2 == 0 || sumY2 == 0) return 0;
        return sumXY / Math.sqrt(sumX2 * sumY2);
    }
    
    private Map<String, Float> calculateFeatureStats(List<FarmLand> lands) {
        Map<String, Float> stats = new HashMap<>();
        
        String[] features = {"nitrogen", "phosphorus", "potassium"};
        for (String feature : features) {
            List<Float> values = getFeatureValues(lands, feature);
            if (!values.isEmpty()) {
                stats.put(feature + "Max", Collections.max(values));
                stats.put(feature + "Min", Collections.min(values));
                stats.put(feature + "Mean", calculateMean(values));
            }
        }
        
        return stats;
    }
}