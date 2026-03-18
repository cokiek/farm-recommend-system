package org.example.farmrecommendsystem.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.example.farmrecommendsystem.entity.Crop;
import org.example.farmrecommendsystem.entity.CropSeason;
import org.example.farmrecommendsystem.entity.FarmLand;
import org.example.farmrecommendsystem.mapper.CropMapper;
import org.example.farmrecommendsystem.mapper.CropSeasonMapper;
import org.example.farmrecommendsystem.mapper.FarmLandMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SeasonalRecommendationService {

    @Autowired
    private CropMapper cropMapper;

    @Autowired
    private CropSeasonMapper cropSeasonMapper;

    @Autowired
    private FarmLandMapper farmLandMapper;

    /**
     * 获取当前季节
     */
    public String getCurrentSeason() {
        int month = Calendar.getInstance().get(Calendar.MONTH) + 1;
        
        if (month >= 3 && month <= 5) {
            return "SPRING";
        } else if (month >= 6 && month <= 8) {
            return "SUMMER";
        } else if (month >= 9 && month <= 11) {
            return "AUTUMN";
        } else {
            return "WINTER";
        }
    }

    /**
     * 获取当前月份
     */
    public int getCurrentMonth() {
        return Calendar.getInstance().get(Calendar.MONTH) + 1;
    }

    /**
     * 获取季节性推荐
     * 
     * @param farmLand 耕地信息
     * @return 季节性推荐结果
     */
    public JSONObject getSeasonalRecommendation(FarmLand farmLand) {
        JSONObject result = new JSONObject();
        
        String currentSeason = getCurrentSeason();
        int currentMonth = getCurrentMonth();
        
        result.put("currentSeason", currentSeason);
        result.put("currentMonth", currentMonth);
        
        // 获取当前季节适宜种植的作物
        List<CropSeason> seasonalCrops = cropSeasonMapper.selectBySeason(currentSeason);
        
        // 获取所有作物信息
        List<Crop> allCrops = cropMapper.listAll();
        Map<Integer, Crop> cropMap = new HashMap<>();
        for (Crop c : allCrops) {
            cropMap.put(c.getId(), c);
        }
        
        // 构建推荐列表
        JSONArray recommendedCrops = new JSONArray();
        Map<Integer, CropSeason> cropSeasonMap = new HashMap<>();
        for (CropSeason cs : seasonalCrops) {
            cropSeasonMap.put(cs.getCropId(), cs);
            
            Crop crop = cropMap.get(cs.getCropId());
            if (crop != null) {
                JSONObject obj = new JSONObject();
                obj.put("cropId", crop.getId());
                obj.put("cropName", crop.getCropName());
                obj.put("season", cs.getSeason());
                obj.put("plantingStartMonth", cs.getPlantingStartMonth());
                obj.put("plantingEndMonth", cs.getPlantingEndMonth());
                obj.put("harvestMonth", cs.getHarvestMonth());
                obj.put("minTemperature", cs.getMinTemperature());
                obj.put("maxTemperature", cs.getMaxTemperature());
                obj.put("frostTolerance", cs.getFrostTolerance() == 1);
                obj.put("waterRequirement", cs.getWaterRequirement());
                obj.put("growthDays", cs.getGrowthDays());
                obj.put("economicBenefit", crop.getEconomicBenefit());
                
                // 计算温度匹配度
                double tempScore = calculateTemperatureScore(farmLand, cs);
                obj.put("temperatureScore", Math.round(tempScore * 10.0) / 10.0);
                
                // 判断当前是否在适宜种植期内
                boolean inPlantingPeriod = currentMonth >= cs.getPlantingStartMonth() 
                    && currentMonth <= cs.getPlantingEndMonth();
                obj.put("inPlantingPeriod", inPlantingPeriod);
                
                // 生成推荐理由
                String reason = generateSeasonalReason(currentSeason, cs, inPlantingPeriod, farmLand);
                obj.put("recommendReason", reason);
                
                recommendedCrops.add(obj);
            }
        }
        
        // 按温度匹配度排序
        List<JSONObject> sortedList = new ArrayList<>();
        for (int i = 0; i < recommendedCrops.size(); i++) {
            sortedList.add(recommendedCrops.getJSONObject(i));
        }
        sortedList.sort((a, b) -> Double.compare(
            b.getDoubleValue("temperatureScore"),
            a.getDoubleValue("temperatureScore")));
        
        JSONArray sortedArray = new JSONArray();
        sortedArray.addAll(sortedList);
        
        result.put("recommendedCrops", sortedArray);
        
        // 添加其他季节的作物（作为参考）
        JSONArray otherSeasons = new JSONArray();
        String[] seasons = {"SPRING", "SUMMER", "AUTUMN", "WINTER"};
        for (String season : seasons) {
            if (!season.equals(currentSeason)) {
                List<CropSeason> otherSeasonCrops = cropSeasonMapper.selectBySeason(season);
                if (!otherSeasonCrops.isEmpty()) {
                    JSONObject seasonObj = new JSONObject();
                    seasonObj.put("season", season);
                    seasonObj.put("cropCount", otherSeasonCrops.size());
                    otherSeasons.add(seasonObj);
                }
            }
        }
        result.put("otherSeasons", otherSeasons);
        
        return result;
    }

    /**
     * 计算温度匹配度
     */
    private double calculateTemperatureScore(FarmLand farmLand, CropSeason cropSeason) {
        if (farmLand.getAvgTemperature() == null || cropSeason.getMinTemperature() == null || cropSeason.getMaxTemperature() == null) {
            return 50.0;
        }
        
        float avgTemp = farmLand.getAvgTemperature();
        float minTemp = cropSeason.getMinTemperature();
        float maxTemp = cropSeason.getMaxTemperature();
        
        // 温度在适宜范围内
        if (avgTemp >= minTemp && avgTemp <= maxTemp) {
            return 100.0;
        }
        
        // 温度偏离范围的程度
        double deviation;
        if (avgTemp < minTemp) {
            deviation = minTemp - avgTemp;
        } else {
            deviation = avgTemp - maxTemp;
        }
        
        // 每偏离1度扣5分
        double score = 100.0 - deviation * 5;
        return Math.max(0, Math.min(100, score));
    }

    /**
     * 生成季节性推荐理由
     */
    private String generateSeasonalReason(String season, CropSeason cs, boolean inPlantingPeriod, FarmLand farmLand) {
        StringBuilder sb = new StringBuilder();
        
        // 季节因素
        String seasonName = getSeasonName(season);
        if (inPlantingPeriod) {
            sb.append("现在是").append(seasonName).append("，正处于该作物的适宜种植期");
        } else {
            sb.append("该作物最佳种植季节为").append(seasonName);
        }
        
        // 温度因素
        if (farmLand.getAvgTemperature() != null) {
            float temp = farmLand.getAvgTemperature();
            if (temp >= cs.getMinTemperature() && temp <= cs.getMaxTemperature()) {
                sb.append("，当前温度(").append(temp).append("℃)适宜作物生长");
            } else if (temp < cs.getMinTemperature()) {
                sb.append("，但当前温度偏低，建议温室育苗");
            } else {
                sb.append("，注意做好降温遮阳措施");
            }
        }
        
        // 生长周期
        if (cs.getGrowthDays() != null) {
            sb.append("，生长周期约").append(cs.getGrowthDays()).append("天");
        }
        
        // 水分需求
        if (cs.getWaterRequirement() != null) {
            String waterDesc;
            switch (cs.getWaterRequirement()) {
                case "HIGH":
                    waterDesc = "喜水";
                    break;
                case "LOW":
                    waterDesc = "耐旱";
                    break;
                default:
                    waterDesc = "中等";
                    break;
            }
            sb.append("，需").append(waterDesc).append("管理");
        }
        
        return sb.toString();
    }

    /**
     * 获取季节中文名
     */
    private String getSeasonName(String season) {
        switch (season) {
            case "SPRING":
                return "春季";
            case "SUMMER":
                return "夏季";
            case "AUTUMN":
                return "秋季";
            case "WINTER":
                return "冬季";
            default:
                return season;
        }
    }

    /**
     * 获取即将到来的适宜种植的作物
     */
    public JSONArray getUpcomingPlanting(int daysAhead) {
        JSONArray result = new JSONArray();
        
        int currentMonth = getCurrentMonth();
        int upcomingMonth = currentMonth + (daysAhead / 30);
        if (upcomingMonth > 12) upcomingMonth -= 12;
        
        // 查找在接下来一段时间内适宜种植的作物
        List<CropSeason> allSeasons = cropSeasonMapper.selectAll();
        
        for (CropSeason cs : allSeasons) {
            // 检查是否在当前月或接下来几个月内适宜种植
            boolean isUpcoming = false;
            for (int m = currentMonth; m <= upcomingMonth; m++) {
                int checkMonth = m > 12 ? m - 12 : m;
                if (checkMonth >= cs.getPlantingStartMonth() && checkMonth <= cs.getPlantingEndMonth()) {
                    isUpcoming = true;
                    break;
                }
            }
            
            if (isUpcoming) {
                Crop crop = cropMapper.selectById(cs.getCropId());
                if (crop != null) {
                    JSONObject obj = new JSONObject();
                    obj.put("cropId", crop.getId());
                    obj.put("cropName", crop.getCropName());
                    obj.put("season", cs.getSeason());
                    obj.put("plantingStartMonth", cs.getPlantingStartMonth());
                    obj.put("plantingEndMonth", cs.getPlantingEndMonth());
                    obj.put("growthDays", cs.getGrowthDays());
                    result.add(obj);
                }
            }
        }
        
        return result;
    }
}
