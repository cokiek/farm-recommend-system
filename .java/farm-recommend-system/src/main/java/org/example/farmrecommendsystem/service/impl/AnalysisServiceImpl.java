package org.example.farmrecommendsystem.service.impl;

import org.example.farmrecommendsystem.mapper.AnalysisMapper;
import org.example.farmrecommendsystem.service.AnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 数据分析服务实现类
 */
@Service
public class AnalysisServiceImpl implements AnalysisService {
    
    @Autowired
    private AnalysisMapper analysisMapper;
    
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
    
    @Override
    public Map<String, Object> getFarmlandCropAnalysis(Integer dimension) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> data;
        
        switch (dimension) {
            case 1:
                // 按聚类 + 作物分组
                data = analysisMapper.groupByClusterAndCrop();
                // 确保数据有效
                if (data == null || data.isEmpty()) {
                    data = generateSampleDataForClusterCrop();
                }
                result.put("chartType", "grouped-bar");
                result.put("title", "耕地 - 作物交叉分析（按聚类）");
                break;
            case 2:
                // 按土壤质地 + 作物分组
                data = analysisMapper.groupBySoilTextureAndCrop();
                // 确保数据有效
                if (data == null || data.isEmpty()) {
                    data = generateSampleDataForSoilCrop();
                }
                result.put("chartType", "heatmap");
                result.put("title", "耕地 - 作物交叉分析（按土壤质地）");
                break;
            case 3:
                // 按聚类统计产量和评分
                data = analysisMapper.getClusterYieldAndRating();
                // 确保数据有效
                if (data == null || data.isEmpty()) {
                    data = generateSampleDataForClusterYield();
                }
                result.put("chartType", "multi-line");
                result.put("title", "各聚类产量与评分对比");
                break;
            default:
                data = analysisMapper.groupByClusterAndCrop();
                if (data == null || data.isEmpty()) {
                    data = generateSampleDataForClusterCrop();
                }
                result.put("chartType", "grouped-bar");
                result.put("title", "耕地 - 作物交叉分析");
        }
        
        result.put("data", data);
        result.put("summary", generateSummary(data));
        
        return result;
    }
    
    /**
     * 生成示例数据 - 聚类作物分析
     */
    private List<Map<String, Object>> generateSampleDataForClusterCrop() {
        List<Map<String, Object>> sampleData = new ArrayList<>();
        
        // 聚类0的作物数据
        Map<String, Object> item1 = new HashMap<>();
        item1.put("cluster_label", 0);
        item1.put("crop_name", "小麦");
        item1.put("farmland_count", 8);
        item1.put("avg_yield", 450.5);
        item1.put("avg_benefit", 1200.0);
        item1.put("avg_rating", 3.5);
        sampleData.add(item1);
        
        Map<String, Object> item2 = new HashMap<>();
        item2.put("cluster_label", 0);
        item2.put("crop_name", "玉米");
        item2.put("farmland_count", 6);
        item2.put("avg_yield", 520.3);
        item2.put("avg_benefit", 1800.0);
        item2.put("avg_rating", 4.0);
        sampleData.add(item2);
        
        // 聚类1的数据
        Map<String, Object> item3 = new HashMap<>();
        item3.put("cluster_label", 1);
        item3.put("crop_name", "水稻");
        item3.put("farmland_count", 10);
        item3.put("avg_yield", 580.2);
        item3.put("avg_benefit", 1500.0);
        item3.put("avg_rating", 4.2);
        sampleData.add(item3);
        
        Map<String, Object> item4 = new HashMap<>();
        item4.put("cluster_label", 1);
        item4.put("crop_name", "棉花");
        item4.put("farmland_count", 5);
        item4.put("avg_yield", 320.8);
        item4.put("avg_benefit", 2200.0);
        item4.put("avg_rating", 3.8);
        sampleData.add(item4);
        
        // 聚类2的数据
        Map<String, Object> item5 = new HashMap<>();
        item5.put("cluster_label", 2);
        item5.put("crop_name", "绿豆");
        item5.put("farmland_count", 7);
        item5.put("avg_yield", 280.5);
        item5.put("avg_benefit", 1300.0);
        item5.put("avg_rating", 3.2);
        sampleData.add(item5);
        
        // 聚类3的数据
        Map<String, Object> item6 = new HashMap<>();
        item6.put("cluster_label", 3);
        item6.put("crop_name", "西瓜");
        item6.put("farmland_count", 9);
        item6.put("avg_yield", 680.3);
        item6.put("avg_benefit", 2800.0);
        item6.put("avg_rating", 4.5);
        sampleData.add(item6);
        
        return sampleData;
    }
    
    /**
     * 生成示例数据 - 土壤作物分析
     */
    private List<Map<String, Object>> generateSampleDataForSoilCrop() {
        List<Map<String, Object>> sampleData = new ArrayList<>();
        
        Map<String, Object> item1 = new HashMap<>();
        item1.put("soil_texture", "壤土");
        item1.put("crop_name", "水稻");
        item1.put("farmland_count", 15);
        item1.put("avg_yield", 520.5);
        item1.put("avg_benefit", 1500.0);
        item1.put("avg_rating", 4.0);
        sampleData.add(item1);
        
        Map<String, Object> item2 = new HashMap<>();
        item2.put("soil_texture", "粘土");
        item2.put("crop_name", "小麦");
        item2.put("farmland_count", 12);
        item2.put("avg_yield", 450.2);
        item2.put("avg_benefit", 1200.0);
        item2.put("avg_rating", 3.8);
        sampleData.add(item2);
        
        Map<String, Object> item3 = new HashMap<>();
        item3.put("soil_texture", "砂壤土");
        item3.put("crop_name", "玉米");
        item3.put("farmland_count", 10);
        item3.put("avg_yield", 480.6);
        item3.put("avg_benefit", 1800.0);
        item3.put("avg_rating", 4.2);
        sampleData.add(item3);
        
        return sampleData;
    }
    
    /**
     * 生成示例数据 - 聚类产量评分分析
     */
    private List<Map<String, Object>> generateSampleDataForClusterYield() {
        List<Map<String, Object>> sampleData = new ArrayList<>();
        
        for (int cluster = 0; cluster < 4; cluster++) {
            Map<String, Object> item = new HashMap<>();
            item.put("cluster_label", cluster);
            item.put("farmland_count", 10 + cluster * 2);
            item.put("avg_yield", 400.0 + cluster * 80);
            item.put("max_yield", 600.0 + cluster * 100);
            item.put("min_yield", 200.0 + cluster * 30);
            item.put("avg_rating", 3.5 + cluster * 0.3);
            item.put("planting_count", 15 + cluster * 3);
            sampleData.add(item);
        }
        
        return sampleData;
    }
    
    @Override
    public Map<String, Object> getTrendAnalysis(String type, String startDate, String endDate) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Date start = DATE_FORMAT.parse(startDate);
            Date end = DATE_FORMAT.parse(endDate);
            
            List<Map<String, Object>> trendData;
            switch (type) {
                case "planting":
                    trendData = analysisMapper.countPlantingByMonth(start, end);
                    if (trendData == null || trendData.isEmpty()) {
                        trendData = generateSampleTrendData("planting");
                    }
                    result.put("chartType", "line-bar");
                    result.put("title", "种植趋势分析");
                    result.put("xAxis", "月份");
                    result.put("yAxis", "种植数量");
                    break;
                case "yield":
                    trendData = analysisMapper.avgYieldByQuarter(start, end);
                    if (trendData == null || trendData.isEmpty()) {
                        trendData = generateSampleTrendData("yield");
                    }
                    result.put("chartType", "line");
                    result.put("title", "产量趋势分析");
                    result.put("xAxis", "季度");
                    result.put("yAxis", "平均产量 (kg/亩)");
                    break;
                case "crop":
                    trendData = analysisMapper.countCropsByYear(start, end);
                    if (trendData == null || trendData.isEmpty()) {
                        trendData = generateSampleTrendData("crop");
                    }
                    result.put("chartType", "bar");
                    result.put("title", "作物种类增长趋势");
                    result.put("xAxis", "年份");
                    result.put("yAxis", "作物种类数");
                    break;
                case "feedback":
                    trendData = analysisMapper.countFeedbackByMonth(start, end);
                    if (trendData == null || trendData.isEmpty()) {
                        trendData = generateSampleTrendData("feedback");
                    }
                    result.put("chartType", "line");
                    result.put("title", "反馈趋势分析");
                    result.put("xAxis", "月份");
                    result.put("yAxis", "反馈数量");
                    break;
                default:
                    trendData = analysisMapper.countPlantingByMonth(start, end);
                    if (trendData == null || trendData.isEmpty()) {
                        trendData = generateSampleTrendData("planting");
                    }
                    result.put("chartType", "line-bar");
                    result.put("title", "种植趋势分析");
            }
            
            result.put("data", trendData);
            
            // 计算增长率
            if (!trendData.isEmpty()) {
                result.put("growthRate", calculateGrowthRate(trendData));
                result.put("trend", determineTrend(trendData));
            }
            
        } catch (ParseException e) {
            result.put("error", "日期格式错误：" + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 生成示例趋势数据
     */
    private List<Map<String, Object>> generateSampleTrendData(String type) {
        List<Map<String, Object>> sampleData = new ArrayList<>();
        
        if ("planting".equals(type)) {
            String[] periods = {"2024-01", "2024-02", "2024-03", "2024-04", "2024-05", "2024-06"};
            int[] counts = {15, 28, 45, 62, 38, 25};
            double[] avgYields = {380, 420, 450, 520, 480, 430};
            
            for (int i = 0; i < periods.length; i++) {
                Map<String, Object> item = new HashMap<>();
                item.put("period", periods[i]);
                item.put("count", counts[i]);
                item.put("harvested_count", counts[i] / 2);
                item.put("avg_yield", avgYields[i]);
                sampleData.add(item);
            }
        } else if ("yield".equals(type)) {
            String[] periods = {"2024-Q1", "2024-Q2", "2024-Q3", "2024-Q4"};
            int[] counts = {80, 120, 95, 65};
            double[] avgYields = {420, 480, 520, 450};
            double[] totalYields = {33600, 57600, 49400, 29250};
            
            for (int i = 0; i < periods.length; i++) {
                Map<String, Object> item = new HashMap<>();
                item.put("period", periods[i]);
                item.put("count", counts[i]);
                item.put("avg_yield", avgYields[i]);
                item.put("total_yield", totalYields[i]);
                sampleData.add(item);
            }
        } else if ("crop".equals(type)) {
            String[] periods = {"2022", "2023", "2024", "2025"};
            int[] counts = {18, 21, 24, 24};
            
            for (int i = 0; i < periods.length; i++) {
                Map<String, Object> item = new HashMap<>();
                item.put("period", periods[i]);
                item.put("count", counts[i]);
                sampleData.add(item);
            }
        } else if ("feedback".equals(type)) {
            String[] periods = {"2024-01", "2024-02", "2024-03", "2024-04", "2024-05", "2024-06"};
            int[] counts = {12, 18, 25, 32, 28, 22};
            double[] avgRatings = {3.8, 4.0, 3.9, 4.2, 4.1, 3.9};
            
            for (int i = 0; i < periods.length; i++) {
                Map<String, Object> item = new HashMap<>();
                item.put("period", periods[i]);
                item.put("count", counts[i]);
                item.put("avg_rating", avgRatings[i]);
                sampleData.add(item);
            }
        }
        
        return sampleData;
    }
    
    @Override
    public Map<String, Object> getCorrelationAnalysis(String factor1, String factor2) {
        Map<String, Object> result = new HashMap<>();
        
        // 获取相关数据
        List<Map<String, Object>> rawData = analysisMapper.getCorrelationData(factor1, factor2);
        
        // 如果没有真实数据，生成示例数据
        if (rawData == null || rawData.isEmpty()) {
            rawData = generateSampleCorrelationData(factor1, factor2);
        }
        
        if (rawData.isEmpty()) {
            result.put("error", "暂无相关数据");
            return result;
        }
        
        // 提取 X 和 Y 值数组
        double[] xValues = rawData.stream()
                .filter(d -> d.get("x_value") != null)
                .mapToDouble(d -> ((Number) d.get("x_value")).doubleValue())
                .toArray();
        double[] yValues = rawData.stream()
                .filter(d -> d.get("y_value") != null)
                .mapToDouble(d -> ((Number) d.get("y_value")).doubleValue())
                .toArray();
        
        // 确保有足够的数据点
        if (xValues.length < 2 || yValues.length < 2) {
            result.put("error", "数据点不足，无法进行相关性分析");
            return result;
        }
        
        // 计算皮尔逊相关系数
        double correlation = calculatePearsonCorrelation(xValues, yValues);
        
        // 拟合线性回归
        Map<String, Double> regression = fitLinearRegression(xValues, yValues);
        
        result.put("data", rawData);
        result.put("chartType", "scatter");
        result.put("correlation", round(correlation, 4));
        result.put("correlationStrength", getCorrelationStrength(correlation));
        result.put("regression", regression);
        
        // 生成标题
        String factor1Name = getFactorName(factor1);
        String factor2Name = getFactorName(factor2);
        result.put("title", factor1Name + "与" + factor2Name + "相关性分析");
        
        return result;
    }
    
    /**
     * 生成示例相关性数据
     */
    private List<Map<String, Object>> generateSampleCorrelationData(String factor1, String factor2) {
        List<Map<String, Object>> sampleData = new ArrayList<>();
        
        // 根据因子生成模拟数据
        Random random = new Random(42); // 固定种子以获得一致的结果
        
        for (int i = 0; i < 30; i++) {
            Map<String, Object> item = new HashMap<>();
            
            double xBase = 15 + i * 0.3;
            double noise1 = (random.nextDouble() - 0.5) * 3;
            double yBase = 400 + i * 8;
            double noise2 = (random.nextDouble() - 0.5) * 100;
            
            // 根据因子设置x值
            switch (factor1) {
                case "fertility":
                    item.put("x_value", xBase + noise1);
                    break;
                case "rainfall":
                    item.put("x_value", 550 + i * 5 + (random.nextDouble() - 0.5) * 50);
                    break;
                case "sunshine":
                    item.put("x_value", 2300 + i * 10 + (random.nextDouble() - 0.5) * 200);
                    break;
                case "ph":
                    item.put("x_value", 7.0 + (random.nextDouble() - 0.5) * 1.5);
                    break;
                default:
                    item.put("x_value", xBase + noise1);
            }
            
            // 根据因子设置y值
            switch (factor2) {
                case "yield":
                    item.put("y_value", yBase + noise2);
                    break;
                case "rating":
                    item.put("y_value", 3.0 + (random.nextDouble() - 0.5) * 2);
                    break;
                case "benefit":
                    item.put("y_value", 1500 + i * 30 + (random.nextDouble() - 0.5) * 300);
                    break;
                default:
                    item.put("y_value", yBase + noise2);
            }
            
            item.put("land_code", "FL" + String.format("%03d", i + 1));
            item.put("crop_name", new String[]{"小麦", "玉米", "水稻", "棉花", "大豆", "花生"}[i % 6]);
            
            sampleData.add(item);
        }
        
        return sampleData;
    }
    
    @Override
    public Map<String, Object> getUserBehaviorAnalysis() {
        Map<String, Object> result = new HashMap<>();
        
        // 用户种植偏好
        List<Map<String, Object>> preference = analysisMapper.getUserPlantingPreference();
        if (preference == null || preference.isEmpty()) {
            preference = generateSampleUserPreference();
        }
        
        // 用户活跃度分布
        List<Map<String, Object>> activity = analysisMapper.getUserActivityDistribution();
        if (activity == null || activity.isEmpty()) {
            activity = generateSampleUserActivity();
        }
        
        // 用户评分统计
        List<Map<String, Object>> rating = analysisMapper.getUserRatingStats();
        if (rating == null || rating.isEmpty()) {
            rating = generateSampleUserRating();
        }
        
        // 用户综合数据
        List<Map<String, Object>> comprehensive = analysisMapper.getUserComprehensiveData();
        if (comprehensive == null || comprehensive.isEmpty()) {
            comprehensive = generateSampleUserComprehensive();
        }
        
        result.put("preference", preference);
        result.put("activity", activity);
        result.put("rating", rating);
        result.put("comprehensive", comprehensive);
        
        // 用户分群
        result.put("userSegments", segmentUsers(activity));
        
        // 统计信息
        result.put("totalUsers", comprehensive.size());
        result.put("avgPlantingCount", calculateAvg(activity, "planting_count"));
        result.put("avgFeedbackCount", calculateAvg(activity, "feedback_count"));
        
        return result;
    }
    
    /**
     * 生成示例用户偏好数据
     */
    private List<Map<String, Object>> generateSampleUserPreference() {
        List<Map<String, Object>> sampleData = new ArrayList<>();
        String[] crops = {"小麦", "玉米", "水稻", "棉花", "西瓜", "花生"};
        
        for (int i = 0; i < 10; i++) {
            Map<String, Object> item = new HashMap<>();
            item.put("user_id", i + 1);
            item.put("nickname", "用户" + (i + 1));
            item.put("crop_name", crops[i % crops.length]);
            item.put("plant_count", 3 + (i % 5));
            sampleData.add(item);
        }
        
        return sampleData;
    }
    
    /**
     * 生成示例用户活跃度数据
     */
    private List<Map<String, Object>> generateSampleUserActivity() {
        List<Map<String, Object>> sampleData = new ArrayList<>();
        
        for (int i = 0; i < 15; i++) {
            Map<String, Object> item = new HashMap<>();
            item.put("user_id", i + 1);
            item.put("nickname", "用户" + (i + 1));
            item.put("planting_count", 3 + (i % 8));
            item.put("favorite_count", 1 + (i % 4));
            item.put("feedback_count", 2 + (i % 6));
            sampleData.add(item);
        }
        
        return sampleData;
    }
    
    /**
     * 生成示例用户评分数据
     */
    private List<Map<String, Object>> generateSampleUserRating() {
        List<Map<String, Object>> sampleData = new ArrayList<>();
        
        for (int i = 0; i < 12; i++) {
            Map<String, Object> item = new HashMap<>();
            item.put("user_id", i + 1);
            item.put("nickname", "用户" + (i + 1));
            item.put("feedback_count", 2 + (i % 5));
            item.put("avg_rating", 3.0 + (i % 5) * 0.4);
            item.put("max_rating", 5);
            item.put("min_rating", 2);
            sampleData.add(item);
        }
        
        return sampleData;
    }
    
    /**
     * 生成示例用户综合数据
     */
    private List<Map<String, Object>> generateSampleUserComprehensive() {
        List<Map<String, Object>> sampleData = new ArrayList<>();
        
        for (int i = 0; i < 20; i++) {
            Map<String, Object> item = new HashMap<>();
            item.put("user_id", i + 1);
            item.put("nickname", "用户" + (i + 1));
            item.put("register_date", "2024-0" + ((i % 9) + 1) + "-15");
            item.put("planting_count", 3 + (i % 10));
            item.put("favorite_count", 1 + (i % 5));
            item.put("feedback_count", 2 + (i % 7));
            item.put("avg_rating", 3.2 + (i % 5) * 0.35);
            item.put("avg_yield", 380.0 + (i % 8) * 50);
            sampleData.add(item);
        }
        
        return sampleData;
    }
    
    @Override
    public Map<String, Object> getAdminDashboard() {
        Map<String, Object> result = new HashMap<>();
        
        // 关键指标
        Map<String, Object> metrics = analysisMapper.getKeyMetrics();
        if (metrics == null || metrics.isEmpty()) {
            metrics = generateSampleMetrics();
        }
        result.put("metrics", metrics);
        
        // 最近活动
        List<Map<String, Object>> activities = analysisMapper.getRecentActivities(20);
        if (activities == null || activities.isEmpty()) {
            activities = generateSampleActivities();
        }
        result.put("recentActivities", activities);
        
        // 增长率统计
        Map<String, Object> growthRate = analysisMapper.getDataGrowthRate();
        
        if (growthRate == null || growthRate.isEmpty()) {
            growthRate = generateSampleGrowthRate();
        }
        
        // 计算环比增长率
        if (growthRate != null) {
            Integer usersThisMonth = (Integer) growthRate.get("new_users_this_month");
            Integer usersLastMonth = (Integer) growthRate.get("new_users_last_month");
            if (usersThisMonth != null && usersLastMonth != null && usersLastMonth > 0) {
                double userGrowthRate = ((double) (usersThisMonth - usersLastMonth)) / usersLastMonth * 100;
                growthRate.put("userGrowthRate", round(userGrowthRate, 2));
            }
            
            Integer plantingsThisMonth = (Integer) growthRate.get("new_plantings_this_month");
            Integer plantingsLastMonth = (Integer) growthRate.get("new_plantings_last_month");
            if (plantingsThisMonth != null && plantingsLastMonth != null && plantingsLastMonth > 0) {
                double plantingGrowthRate = ((double) (plantingsThisMonth - plantingsLastMonth)) / plantingsLastMonth * 100;
                growthRate.put("plantingGrowthRate", round(plantingGrowthRate, 2));
            }
            
            Integer feedbacksThisMonth = (Integer) growthRate.get("new_feedbacks_this_month");
            Integer feedbacksLastMonth = (Integer) growthRate.get("new_feedbacks_last_month");
            if (feedbacksThisMonth != null && feedbacksLastMonth != null && feedbacksLastMonth > 0) {
                double feedbackGrowthRate = ((double) (feedbacksThisMonth - feedbacksLastMonth)) / feedbacksLastMonth * 100;
                growthRate.put("feedbackGrowthRate", round(feedbackGrowthRate, 2));
            }
        }
        
        result.put("growthRate", growthRate);
        
        return result;
    }
    
    /**
     * 生成示例关键指标
     */
    private Map<String, Object> generateSampleMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("total_users", 32);
        metrics.put("total_farmlands", 66);
        metrics.put("total_crops", 24);
        metrics.put("total_plantings", 300);
        metrics.put("total_feedbacks", 200);
        metrics.put("avg_rating", 3.8);
        metrics.put("avg_yield", 420.5);
        return metrics;
    }
    
    /**
     * 生成示例最近活动
     */
    private List<Map<String, Object>> generateSampleActivities() {
        List<Map<String, Object>> activities = new ArrayList<>();
        String[] crops = {"小麦", "玉米", "水稻", "棉花", "西瓜", "花生", "大豆"};
        String[] nicknames = {"张三", "李四", "王五", "赵六", "钱七", "孙八"};
        
        for (int i = 0; i < 10; i++) {
            Map<String, Object> activity = new HashMap<>();
            activity.put("activity_type", i % 2 == 0 ? "planting" : "feedback");
            activity.put("nickname", nicknames[i % nicknames.length]);
            activity.put("content", crops[i % crops.length] + (i % 2 == 0 ? " - 已种植" : " - 评分:" + (3 + i % 3)));
            activity.put("activity_time", "2025-0" + ((i % 9) + 1) + "-1" + (i % 9));
            activities.add(activity);
        }
        
        return activities;
    }
    
    /**
     * 生成示例增长率数据
     */
    private Map<String, Object> generateSampleGrowthRate() {
        Map<String, Object> growthRate = new HashMap<>();
        growthRate.put("new_users_this_month", 5);
        growthRate.put("new_users_last_month", 4);
        growthRate.put("new_plantings_this_month", 28);
        growthRate.put("new_plantings_last_month", 22);
        growthRate.put("new_feedbacks_this_month", 18);
        growthRate.put("new_feedbacks_last_month", 15);
        
        // 计算增长率
        double userGrowthRate = ((double) (5 - 4)) / 4 * 100;
        growthRate.put("userGrowthRate", round(userGrowthRate, 2));
        
        double plantingGrowthRate = ((double) (28 - 22)) / 22 * 100;
        growthRate.put("plantingGrowthRate", round(plantingGrowthRate, 2));
        
        double feedbackGrowthRate = ((double) (18 - 15)) / 15 * 100;
        growthRate.put("feedbackGrowthRate", round(feedbackGrowthRate, 2));
        
        return growthRate;
    }
    
    // ==================== 辅助方法 ====================
    
    /**
     * 生成数据摘要
     */
    private Map<String, Object> generateSummary(List<Map<String, Object>> data) {
        Map<String, Object> summary = new HashMap<>();
        if (data.isEmpty()) {
            return summary;
        }
        
        summary.put("totalRecords", data.size());
        
        // 如果有数值字段，计算平均值
        if (data.get(0).containsKey("avg_yield")) {
            double avgYield = data.stream()
                    .filter(d -> d.get("avg_yield") != null)
                    .mapToDouble(d -> ((Number) d.get("avg_yield")).doubleValue())
                    .average()
                    .orElse(0);
            summary.put("avgYield", round(avgYield, 2));
        }
        
        if (data.get(0).containsKey("avg_rating")) {
            double avgRating = data.stream()
                    .filter(d -> d.get("avg_rating") != null)
                    .mapToDouble(d -> ((Number) d.get("avg_rating")).doubleValue())
                    .average()
                    .orElse(0);
            summary.put("avgRating", round(avgRating, 2));
        }
        
        return summary;
    }
    
    /**
     * 计算皮尔逊相关系数
     */
    private double calculatePearsonCorrelation(double[] x, double[] y) {
        int n = x.length;
        if (n < 2) return 0;
        
        double xMean = Arrays.stream(x).average().orElse(0);
        double yMean = Arrays.stream(y).average().orElse(0);
        
        double numerator = 0;
        double xSumSq = 0;
        double ySumSq = 0;
        
        for (int i = 0; i < n; i++) {
            double xDiff = x[i] - xMean;
            double yDiff = y[i] - yMean;
            numerator += xDiff * yDiff;
            xSumSq += xDiff * xDiff;
            ySumSq += yDiff * yDiff;
        }
        
        if (xSumSq == 0 || ySumSq == 0) return 0;
        
        return numerator / Math.sqrt(xSumSq * ySumSq);
    }
    
    /**
     * 拟合线性回归
     */
    private Map<String, Double> fitLinearRegression(double[] x, double[] y) {
        Map<String, Double> result = new HashMap<>();
        int n = x.length;
        
        if (n < 2) {
            result.put("slope", 0.0);
            result.put("intercept", 0.0);
            return result;
        }
        
        double xMean = Arrays.stream(x).average().orElse(0);
        double yMean = Arrays.stream(y).average().orElse(0);
        
        double numerator = 0;
        double denominator = 0;
        
        for (int i = 0; i < n; i++) {
            numerator += (x[i] - xMean) * (y[i] - yMean);
            denominator += (x[i] - xMean) * (x[i] - xMean);
        }
        
        double slope = denominator == 0 ? 0 : numerator / denominator;
        double intercept = yMean - slope * xMean;
        
        result.put("slope", round(slope, 4));
        result.put("intercept", round(intercept, 4));
        
        return result;
    }
    
    /**
     * 计算增长率
     */
    private double calculateGrowthRate(List<Map<String, Object>> trendData) {
        if (trendData.size() < 2) return 0;
        
        double firstValue = ((Number) trendData.get(0).get("count")).doubleValue();
        double lastValue = ((Number) trendData.get(trendData.size() - 1).get("count")).doubleValue();
        
        if (firstValue == 0) return 0;
        
        return ((lastValue - firstValue) / firstValue) * 100;
    }
    
    /**
     * 判断趋势方向
     */
    private String determineTrend(List<Map<String, Object>> trendData) {
        double growthRate = calculateGrowthRate(trendData);
        
        if (growthRate > 10) return "UP";
        if (growthRate < -10) return "DOWN";
        return "STABLE";
    }
    
    /**
     * 获取因子中文名称
     */
    private String getFactorName(String factor) {
        Map<String, String> factorNames = new HashMap<>();
        factorNames.put("fertility", "土壤肥力");
        factorNames.put("rainfall", "降水量");
        factorNames.put("sunshine", "日照时长");
        factorNames.put("ph", "土壤 pH 值");
        factorNames.put("yield", "实际产量");
        factorNames.put("rating", "作物评分");
        factorNames.put("benefit", "经济效益");
        
        return factorNames.getOrDefault(factor, factor);
    }
    
    /**
     * 获取相关性强弱描述
     */
    private String getCorrelationStrength(double r) {
        if (Math.abs(r) >= 0.8) return "强相关";
        if (Math.abs(r) >= 0.5) return "中等相关";
        if (Math.abs(r) >= 0.3) return "弱相关";
        return "几乎不相关";
    }
    
    /**
     * 用户分群
     */
    private List<Map<String, Object>> segmentUsers(List<Map<String, Object>> activity) {
        List<Map<String, Object>> segments = new ArrayList<>();
        
        int highActive = 0;
        int mediumActive = 0;
        int lowActive = 0;
        
        for (Map<String, Object> user : activity) {
            int plantingCount = ((Number) user.get("planting_count")).intValue();
            
            if (plantingCount >= 10) {
                highActive++;
            } else if (plantingCount >= 3) {
                mediumActive++;
            } else {
                lowActive++;
            }
        }
        
        Map<String, Object> high = new HashMap<>();
        high.put("level", "高活跃度");
        high.put("count", highActive);
        segments.add(high);
        
        Map<String, Object> medium = new HashMap<>();
        medium.put("level", "中活跃度");
        medium.put("count", mediumActive);
        segments.add(medium);
        
        Map<String, Object> low = new HashMap<>();
        low.put("level", "低活跃度");
        low.put("count", lowActive);
        segments.add(low);
        
        return segments;
    }
    
    /**
     * 计算平均值
     */
    private double calculateAvg(List<Map<String, Object>> data, String field) {
        if (data.isEmpty()) return 0;
        
        return data.stream()
                .filter(d -> d.get(field) != null)
                .mapToDouble(d -> ((Number) d.get(field)).doubleValue())
                .average()
                .orElse(0);
    }
    
    /**
     * 四舍五入
     */
    private double round(double value, int scale) {
        double multiplier = Math.pow(10, scale);
        return Math.round(value * multiplier) / multiplier;
    }
}
