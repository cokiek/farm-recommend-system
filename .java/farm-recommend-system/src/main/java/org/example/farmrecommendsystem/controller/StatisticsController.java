package org.example.farmrecommendsystem.controller;

import org.example.farmrecommendsystem.common.Result;
import org.example.farmrecommendsystem.service.CropService;
import org.example.farmrecommendsystem.service.FarmLandService;
import org.example.farmrecommendsystem.service.RecommendFeedbackService;
import org.example.farmrecommendsystem.service.PlantingRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 统计数据控制器 - 为仪表盘提供统计接口
 */
@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @Autowired
    private FarmLandService farmLandService;

    @Autowired
    private CropService cropService;

    @Autowired
    private RecommendFeedbackService feedbackService;

    @Autowired
    private PlantingRecordService plantingRecordService;

    /**
     * 获取仪表盘综合统计数据
     */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboardStats() {
        Map<String, Object> dashboard = new HashMap<>();
        
        // 耕地统计
        dashboard.put("farmLand", farmLandService.getStatistics());
        
        // 作物统计
        dashboard.put("crop", cropService.getStatistics());
        
        // 聚类分布
        dashboard.put("clusterDistribution", farmLandService.getClusterDistribution());
        
        // 各聚类的作物数量
        dashboard.put("cropCountByCluster", cropService.getCropCountByCluster());

        // 反馈统计
        dashboard.put("feedback", feedbackService.getFeedbackStats());

        // 种植记录按状态统计
        dashboard.put("plantingStatusCount", plantingRecordService.countByStatus());

        // 作物评分排行
        dashboard.put("cropRatingRank", feedbackService.getCropRatingRank());
        
        return Result.success("查询成功", dashboard);
    }

    /**
     * 获取耕地统计数据
     */
    @GetMapping("/farmland")
    public Result<Map<String, Object>> getFarmLandStats() {
        return Result.success("查询成功", farmLandService.getStatistics());
    }

    /**
     * 获取作物统计数据
     */
    @GetMapping("/crop")
    public Result<Map<String, Object>> getCropStats() {
        return Result.success("查询成功", cropService.getStatistics());
    }

    /**
     * 获取聚类分布统计
     */
    @GetMapping("/cluster-distribution")
    public Result<?> getClusterDistribution() {
        return Result.success("查询成功", farmLandService.getClusterDistribution());
    }

    /**
     * 获取反馈统计
     */
    @GetMapping("/feedback")
    public Result<Map<String, Object>> getFeedbackStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("overview", feedbackService.getFeedbackStats());
        stats.put("cropRatingRank", feedbackService.getCropRatingRank());
        return Result.success("查询成功", stats);
    }

    /**
     * 获取种植记录统计
     */
    @GetMapping("/planting")
    public Result<?> getPlantingStats() {
        return Result.success("查询成功", plantingRecordService.countByStatus());
    }
}
