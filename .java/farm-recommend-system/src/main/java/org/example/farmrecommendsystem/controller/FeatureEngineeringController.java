package org.example.farmrecommendsystem.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.example.farmrecommendsystem.common.Result;
import org.example.farmrecommendsystem.common.UserContext;
import org.example.farmrecommendsystem.service.FeatureEngineeringService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 特征工程控制器
 * 提供特征预处理、特征选择、特征转换、特征生成、统计分析等接口
 * 需要管理员或工厂农场权限
 */
@CrossOrigin
@RestController
@RequestMapping("/api/feature-engineering")
public class FeatureEngineeringController {

    @Autowired
    private FeatureEngineeringService featureEngineeringService;

    /**
     * 检查高级功能权限
     * 管理员和工厂农场有权限
     */
    private boolean checkAdvancedAccess() {
        return UserContext.hasAdvancedAccess();
    }

    private Result<?> checkAccess() {
        if (!checkAdvancedAccess()) {
            return Result.error(403, "权限不足，需要管理员或工厂农场账号才能访问特征工程功能");
        }
        return null;
    }

    /**
     * 获取所有可用特征列表
     */
    @GetMapping("/features")
    public Result getFeatureList() {
        Result<?> accessCheck = checkAccess();
        if (accessCheck != null) return accessCheck;

        JSONObject data = featureEngineeringService.getFeatureList();
        return Result.success(data);
    }

    // ==================== 特征预处理接口 ====================
    
    /**
     * 缺失值分析
     */
    @GetMapping("/preprocessing/missing-analysis")
    public Result analyzeMissingValues() {
        JSONObject data = featureEngineeringService.analyzeMissingValues();
        return Result.success(data);
    }
    
    /**
     * 缺失值填充
     * @param method 填充方法：mean(均值)、median(中位数)、zero(零值)
     */
    @GetMapping("/preprocessing/fill-missing")
    public Result fillMissingValues(@RequestParam(defaultValue = "mean") String method) {
        JSONArray data = featureEngineeringService.fillMissingValues(method);
        return Result.success("缺失值填充完成", data);
    }
    
    /**
     * 异常值检测（IQR方法）
     */
    @GetMapping("/preprocessing/outlier-detection")
    public Result detectOutliers() {
        JSONObject data = featureEngineeringService.detectOutliers();
        return Result.success(data);
    }
    
    /**
     * 特征标准化
     * @param method 标准化方法：z-score(标准化)、min-max(归一化)
     */
    @GetMapping("/preprocessing/standardize")
    public Result standardizeFeatures(@RequestParam(defaultValue = "z-score") String method) {
        JSONObject data = featureEngineeringService.standardizeFeatures(method);
        return Result.success(data);
    }

    // ==================== 特征选择接口 ====================
    
    /**
     * 相关性分析
     */
    @GetMapping("/selection/correlation")
    public Result analyzeCorrelation() {
        JSONObject data = featureEngineeringService.analyzeCorrelation();
        return Result.success(data);
    }
    
    /**
     * 特征重要性分析（基于随机森林）
     */
    @GetMapping("/selection/importance")
    public Result analyzeFeatureImportance() {
        JSONObject data = featureEngineeringService.analyzeFeatureImportance();
        return Result.success(data);
    }

    // ==================== 特征转换接口 ====================
    
    /**
     * 独热编码
     * @param feature 要编码的特征名
     */
    @GetMapping("/transform/one-hot")
    public Result oneHotEncode(@RequestParam String feature) {
        JSONObject data = featureEngineeringService.oneHotEncode(feature);
        return Result.success(data);
    }
    
    /**
     * 特征分箱（离散化）
     * @param feature 要分箱的特征名
     * @param binCount 分箱数量
     * @param method 分箱方法：equal-width(等宽)、equal-frequency(等频)
     */
    @GetMapping("/transform/binning")
    public Result binFeatures(
            @RequestParam String feature,
            @RequestParam(defaultValue = "5") int binCount,
            @RequestParam(defaultValue = "equal-width") String method) {
        JSONObject data = featureEngineeringService.binFeatures(feature, binCount, method);
        return Result.success(data);
    }
    
    /**
     * 特征组合
     * @param features 特征列表（逗号分隔）
     * @param operation 操作类型：multiply(乘)、divide(除)、add(加)
     */
    @GetMapping("/transform/combine")
    public Result createFeatureCombinations(
            @RequestParam String features,
            @RequestParam(defaultValue = "multiply") String operation) {
        String[] featureArray = features.split(",");
        JSONObject data = featureEngineeringService.createFeatureCombinations(featureArray, operation);
        return Result.success(data);
    }

    // ==================== 特征生成接口 ====================
    
    /**
     * 生成衍生特征
     */
    @GetMapping("/generate/derived")
    public Result generateDerivedFeatures() {
        JSONObject data = featureEngineeringService.generateDerivedFeatures();
        return Result.success(data);
    }

    // ==================== 统计分析接口 ====================
    
    /**
     * 特征描述性统计
     */
    @GetMapping("/statistics/descriptive")
    public Result getDescriptiveStatistics() {
        JSONObject data = featureEngineeringService.getDescriptiveStatistics();
        return Result.success(data);
    }
    
    /**
     * 特征分布分析
     * @param feature 特征名
     * @param binCount 分箱数量
     */
    @GetMapping("/statistics/distribution")
    public Result analyzeDistribution(
            @RequestParam String feature,
            @RequestParam(defaultValue = "10") int binCount) {
        JSONObject data = featureEngineeringService.analyzeDistribution(feature, binCount);
        return Result.success(data);
    }

    // ==================== 综合接口 ====================
    
    /**
     * 完整的特征工程流程
     * 一次性执行所有特征工程步骤
     */
    @GetMapping("/pipeline/full")
    public Result runFullPipeline() {
        JSONObject result = new JSONObject();
        
        // 1. 缺失值分析
        result.put("missingAnalysis", featureEngineeringService.analyzeMissingValues());
        
        // 2. 异常值检测
        result.put("outlierDetection", featureEngineeringService.detectOutliers());
        
        // 3. 描述性统计
        result.put("descriptiveStats", featureEngineeringService.getDescriptiveStatistics());
        
        // 4. 相关性分析
        result.put("correlationAnalysis", featureEngineeringService.analyzeCorrelation());
        
        // 5. 特征重要性
        result.put("featureImportance", featureEngineeringService.analyzeFeatureImportance());
        
        // 6. 衍生特征生成
        result.put("derivedFeatures", featureEngineeringService.generateDerivedFeatures());
        
        return Result.success("完整特征工程流程执行完成", result);
    }
}