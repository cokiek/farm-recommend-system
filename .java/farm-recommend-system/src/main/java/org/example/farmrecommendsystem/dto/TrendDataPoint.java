package org.example.farmrecommendsystem.dto;

import lombok.Data;

/**
 * 趋势数据点
 */
@Data
public class TrendDataPoint {
    
    /**
     * 时间标识（年 - 月/季度/年）
     */
    private String period;
    
    /**
     * 数值
     */
    private Double value;
    
    /**
     * 数量
     */
    private Long count;
    
    /**
     * 增长率（%）
     */
    private Double growthRate;
    
    /**
     * 累计值
     */
    private Double cumulativeValue;
}
