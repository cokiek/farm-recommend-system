package org.example.farmrecommendsystem.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * 用户行为统计
 */
@Data
public class UserBehaviorStats {
    
    /**
     * 用户 ID
     */
    private Long userId;
    
    /**
     * 用户昵称
     */
    private String nickname;
    
    /**
     * 种植记录数
     */
    private Integer plantingCount;
    
    /**
     * 收藏数量
     */
    private Integer favoriteCount;
    
    /**
     * 反馈数量
     */
    private Integer feedbackCount;
    
    /**
     * 平均评分
     */
    private Double avgRating;
    
    /**
     * 偏好作物列表
     */
    private List<String> preferredCrops;
    
    /**
     * 偏好聚类标签
     */
    private List<Integer> preferredClusters;
    
    /**
     * 活跃度等级（HIGH/MEDIUM/LOW）
     */
    private String activityLevel;
}
