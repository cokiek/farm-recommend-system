package org.example.farmrecommendsystem.dto;

import lombok.Data;

/**
 * 相关性分析数据点
 */
@Data
public class CorrelationDataPoint {
    
    /**
     * X 轴值
     */
    private Double xValue;
    
    /**
     * Y 轴值
     */
    private Double yValue;
    
    /**
     * 关联的耕地编号（可选）
     */
    private String landCode;
    
    /**
     * 关联的作物名称（可选）
     */
    private String cropName;
}
