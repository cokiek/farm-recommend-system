package org.example.farmrecommendsystem.dto;

import lombok.Data;

/**
 * 耕地 - 作物分析数据传输对象
 */
@Data
public class FarmlandCropAnalysisDTO {
    
    /**
     * 聚类标签
     */
    private Integer clusterLabel;
    
    /**
     * 聚类名称
     */
    private String clusterName;
    
    /**
     * 作物名称
     */
    private String cropName;
    
    /**
     * 耕地数量
     */
    private Long farmlandCount;
    
    /**
     * 平均产量 (kg/亩)
     */
    private Double avgYield;
    
    /**
     * 平均经济效益 (元/亩)
     */
    private Double avgBenefit;
    
    /**
     * 平均评分
     */
    private Double avgRating;
    
    /**
     * 反馈数量
     */
    private Long feedbackCount;
}
