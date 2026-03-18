package org.example.farmrecommendsystem.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 数据分析 Mapper 接口
 */
@Mapper
public interface AnalysisMapper {
    
    // ==================== 耕地 - 作物交叉分析 ====================
    
    /**
     * 按聚类和作物分组统计
     */
    List<Map<String, Object>> groupByClusterAndCrop();
    
    /**
     * 按土壤质地和作物分组统计
     */
    List<Map<String, Object>> groupBySoilTextureAndCrop();
    
    /**
     * 按聚类统计作物产量和评分
     */
    List<Map<String, Object>> getClusterYieldAndRating();
    
    // ==================== 时间趋势分析 ====================
    
    /**
     * 按月统计种植记录
     */
    List<Map<String, Object>> countPlantingByMonth(@Param("start") Date start, @Param("end") Date end);
    
    /**
     * 按季度统计平均产量
     */
    List<Map<String, Object>> avgYieldByQuarter(@Param("start") Date start, @Param("end") Date end);
    
    /**
     * 按年统计作物种类增长
     */
    List<Map<String, Object>> countCropsByYear(@Param("start") Date start, @Param("end") Date end);
    
    /**
     * 按月统计反馈数量
     */
    List<Map<String, Object>> countFeedbackByMonth(@Param("start") Date start, @Param("end") Date end);
    
    // ==================== 相关性分析 ====================
    
    /**
     * 获取土壤肥力与产量的相关数据
     */
    List<Map<String, Object>> getFertilityYieldData();
    
    /**
     * 获取降水量与评分的相关数据
     */
    List<Map<String, Object>> getRainfallRatingData();
    
    /**
     * 获取日照时长与经济效益的相关数据
     */
    List<Map<String, Object>> getSunshineBenefitData();
    
    /**
     * 获取任意两个因子的相关数据（通用方法）
     */
    List<Map<String, Object>> getCorrelationData(@Param("factor1") String factor1, 
                                                  @Param("factor2") String factor2);
    
    // ==================== 用户行为分析 ====================
    
    /**
     * 用户种植偏好统计
     */
    List<Map<String, Object>> getUserPlantingPreference();
    
    /**
     * 用户活跃度分布
     */
    List<Map<String, Object>> getUserActivityDistribution();
    
    /**
     * 用户评分统计
     */
    List<Map<String, Object>> getUserRatingStats();
    
    /**
     * 用户综合行为数据
     */
    List<Map<String, Object>> getUserComprehensiveData();
    
    // ==================== 管理员驾驶舱 ====================
    
    /**
     * 关键指标统计
     */
    Map<String, Object> getKeyMetrics();
    
    /**
     * 最近活动记录
     */
    List<Map<String, Object>> getRecentActivities(@Param("limit") int limit);
    
    /**
     * 数据增长率统计
     */
    Map<String, Object> getDataGrowthRate();
}
