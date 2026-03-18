package org.example.farmrecommendsystem.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import javax.validation.Valid;
import org.example.farmrecommendsystem.common.Result;
import org.example.farmrecommendsystem.common.UserContext;
import org.example.farmrecommendsystem.entity.Crop;
import org.example.farmrecommendsystem.entity.FarmLand;
import org.example.farmrecommendsystem.service.CollaborativeFilteringService;
import org.example.farmrecommendsystem.service.CropService;
import org.example.farmrecommendsystem.service.FarmLandService;
import org.example.farmrecommendsystem.service.MachineLearningService;
import org.example.farmrecommendsystem.service.RecommendAlgorithmService;
import org.example.farmrecommendsystem.service.SeasonalRecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/farmLand")
public class FarmLandController {

    @Autowired
    private FarmLandService farmLandService;

    @Autowired
    private CropService cropService;

    @Autowired
    private RecommendAlgorithmService recommendAlgorithmService;

    @Autowired
    private MachineLearningService machineLearningService;

    @Autowired
    private CollaborativeFilteringService collaborativeFilteringService;

    @Autowired
    private SeasonalRecommendationService seasonalRecommendationService;

    // ========== 耕地基础CRUD ==========
    
    /**
     * 查询所有耕地
     */
    @GetMapping("/list")
    public Result<List<FarmLand>> listAll() {
        List<FarmLand> list = farmLandService.listAll();
        return Result.success("查询成功", list);
    }

    /**
     * 分页查询耕地
     */
    @GetMapping("/page")
    public Result<Map<String, Object>> listPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        return Result.success("查询成功", farmLandService.listPage(pageNum, pageSize, keyword));
    }

    /**
     * 按编号查询耕地
     */
    @GetMapping("/get/{landCode}")
    public Result<FarmLand> getByLandCode(@PathVariable String landCode) {
        FarmLand farmLand = farmLandService.getByLandCode(landCode);
        if (farmLand == null) {
            return Result.error(404, "未找到该耕地");
        }
        return Result.success("查询成功", farmLand);
    }

    /**
     * 新增耕地
     */
    @PostMapping("/add")
    public Result<String> addFarmLand(@Valid @RequestBody FarmLand farmLand) {
        if (farmLandService.getByLandCode(farmLand.getLandCode()) != null) {
            return Result.error(400, "耕地编号已存在");
        }
        boolean success = farmLandService.addFarmLand(farmLand);
        return success ? Result.success("新增成功", farmLand.getLandCode()) : Result.error("新增失败");
    }

    /**
     * 修改耕地
     */
    @PutMapping("/update")
    public Result<String> updateFarmLand(@Valid @RequestBody FarmLand farmLand) {
        if (farmLandService.getByLandCode(farmLand.getLandCode()) == null) {
            return Result.error(404, "耕地不存在");
        }
        boolean success = farmLandService.updateFarmLand(farmLand);
        return success ? Result.success("修改成功", farmLand.getLandCode()) : Result.error("修改失败");
    }

    /**
     * 删除耕地
     */
    @DeleteMapping("/delete/{landCode}")
    public Result<String> deleteFarmLand(@PathVariable String landCode) {
        if (farmLandService.getByLandCode(landCode) == null) {
            return Result.error(404, "耕地不存在");
        }
        boolean success = farmLandService.deleteFarmLand(landCode);
        return success ? Result.success("删除成功", landCode) : Result.error("删除失败");
    }

    // ========== 聚类算法 ==========
    
    /**
     * 执行聚类分析（支持动态调整聚类数）
     */
    @GetMapping("/cluster")
    public Result<String> clusterFarmLand(@RequestParam(defaultValue = "4") Integer nClusters) {
        List<FarmLand> farmLandList = farmLandService.listAll();
        if (farmLandList.isEmpty()) {
            return Result.error(400, "无耕地数据，无法聚类");
        }
        String clusterResult = farmLandService.doCluster(nClusters);
        // 更新推荐算法的聚类中心缓存
        recommendAlgorithmService.updateClusterCenters(clusterResult);
        return Result.success("聚类成功，结果已保存", clusterResult);
    }

    /**
     * 按聚类标签查询耕地
     */
    @GetMapping("/getByCluster/{clusterLabel}")
    public Result<List<FarmLand>> getByClusterLabel(@PathVariable Integer clusterLabel) {
        List<FarmLand> list = farmLandService.getByClusterLabel(clusterLabel);
        return Result.success("查询成功", list);
    }

    /**
     * 获取聚类可视化数据（供ECharts散点图使用）
     */
    @GetMapping("/cluster/bindData")
    public Result<List<Map<String, Object>>> getClusterVisualizationData() {
        return Result.success("查询成功", farmLandService.getClusterVisualizationData());
    }

    // ========== 作物推荐 ==========
    
    /**
     * 根据耕地编号推荐作物（智能推荐算法）
     */
    @GetMapping("/recommendCrop")
    public Result<JSONObject> recommendCrop(@RequestParam String landCode) {
        // 1. 查询耕地信息
        FarmLand farmLand = farmLandService.getByLandCode(landCode);
        if (farmLand == null) {
            return Result.error(404, "未找到该耕地");
        }
        
        // 2. 检查是否已有聚类标签，若无则执行聚类
        Integer clusterLabel = farmLand.getClusterLabel();
        if (clusterLabel == null) {
            String clusterResult = farmLandService.doCluster(4);
            
            // 更新聚类中心缓存
            recommendAlgorithmService.updateClusterCenters(clusterResult);
            
            // 兼容新旧格式解析
            JSONArray clusterArray = null;
            try {
                if (clusterResult.startsWith("{")) {
                    JSONObject resultObj = JSONObject.parseObject(clusterResult);
                    clusterArray = resultObj.getJSONArray("clusters");
                } else if (clusterResult.startsWith("[")) {
                    clusterArray = JSONArray.parseArray(clusterResult);
                }
            } catch (Exception e) {
                System.err.println("[recommendCrop] 解析聚类结果失败: " + e.getMessage());
            }
            
            if (clusterArray != null && !clusterArray.isEmpty()) {
                for (int i = 0; i < clusterArray.size(); i++) {
                    JSONObject obj = clusterArray.getJSONObject(i);
                    if (landCode.equals(obj.getString("landCode"))) {
                        clusterLabel = obj.getInteger("clusterLabel");
                        break;
                    }
                }
            }
            
            // 重新查询耕地（已更新聚类标签）
            farmLand = farmLandService.getByLandCode(landCode);
        }
        // 新耕地或聚类失败时不再直接报错，由智能推荐内部做“按最近聚类推断”或“无聚类通用推荐”

        // 3. 确保聚类中心已缓存（有缓存时新耕地可推断最近聚类）
        if (!recommendAlgorithmService.hasCachedCenters()) {
            String clusterResult = farmLandService.doCluster(4);
            recommendAlgorithmService.updateClusterCenters(clusterResult);
        }

        // 4. 调用智能推荐算法
        try {
            JSONObject result = recommendAlgorithmService.smartRecommend(farmLand);
            return Result.success("推荐成功", result);
        } catch (Exception e) {
            System.err.println("[recommendCrop] 智能推荐算法执行异常: " + e.getMessage());
            e.printStackTrace();
            return Result.error(500, "推荐算法执行失败：" + e.getMessage());
        }
    }

    // ========== 机器学习推荐（随机森林+神经网络） ==========

    /**
     * 使用随机森林进行作物推荐
     */
    @GetMapping("/recommend/randomForest")
    public Result<JSONObject> randomForestRecommend(@RequestParam String landCode) {
        FarmLand farmLand = farmLandService.getByLandCode(landCode);
        if (farmLand == null) {
            return Result.error(404, "未找到该耕地");
        }

        try {
            JSONObject result = machineLearningService.randomForestRecommend(farmLand);
            return Result.success("随机森林推荐成功", result);
        } catch (Exception e) {
            return Result.error(500, "随机森林推荐失败：" + e.getMessage());
        }
    }

    /**
     * 使用神经网络进行作物推荐
     */
    @GetMapping("/recommend/neuralNetwork")
    public Result<JSONObject> neuralNetworkRecommend(@RequestParam String landCode) {
        FarmLand farmLand = farmLandService.getByLandCode(landCode);
        if (farmLand == null) {
            return Result.error(404, "未找到该耕地");
        }

        try {
            JSONObject result = machineLearningService.neuralNetworkRecommend(farmLand);
            return Result.success("神经网络推荐成功", result);
        } catch (Exception e) {
            return Result.error(500, "神经网络推荐失败：" + e.getMessage());
        }
    }

    /**
     * 综合多种机器学习算法的推荐
     */
    @GetMapping("/recommend/ensemble")
    public Result<JSONObject> ensembleRecommend(@RequestParam String landCode) {
        FarmLand farmLand = farmLandService.getByLandCode(landCode);
        if (farmLand == null) {
            return Result.error(404, "未找到该耕地");
        }

        try {
            JSONObject result = machineLearningService.ensembleRecommend(farmLand);
            return Result.success("综合推荐成功", result);
        } catch (Exception e) {
            return Result.error(500, "综合推荐失败：" + e.getMessage());
        }
    }

    // ========== 协同过滤推荐 ==========

    /**
     * 获取协同过滤推荐（基于相似用户）
     */
    @GetMapping("/recommend/collaborative")
    public Result<JSONObject> collaborativeRecommend(@RequestParam(defaultValue = "10") Integer limit) {
        Long userId = UserContext.getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }

        try {
            JSONObject result = collaborativeFilteringService.getRecommendations(userId, limit);
            return Result.success("协同过滤推荐成功", result);
        } catch (Exception e) {
            return Result.error(500, "协同过滤推荐失败：" + e.getMessage());
        }
    }

    /**
     * 记录用户行为
     */
    @PostMapping("/behavior/record")
    public Result<String> recordBehavior(@RequestParam Integer cropId,
            @RequestParam String behaviorType,
            @RequestParam(required = false) String farmLandCode) {
        Long userId = UserContext.getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }

        try {
            collaborativeFilteringService.recordBehavior(userId, cropId, behaviorType, farmLandCode);
            return Result.success("行为记录成功", null);
        } catch (Exception e) {
            return Result.error(500, "行为记录失败：" + e.getMessage());
        }
    }

    /**
     * 获取用户相似度
     */
    @GetMapping("/user/similarity")
    public Result<JSONArray> getUserSimilarity() {
        try {
            JSONArray result = collaborativeFilteringService.getUserSimilarity();
            return Result.success("查询成功", result);
        } catch (Exception e) {
            return Result.error(500, "查询失败：" + e.getMessage());
        }
    }

    // ========== 季节性推荐 ==========

    /**
     * 获取当前季节的作物推荐
     */
    @GetMapping("/recommend/seasonal")
    public Result<JSONObject> seasonalRecommend(@RequestParam String landCode) {
        FarmLand farmLand = farmLandService.getByLandCode(landCode);
        if (farmLand == null) {
            return Result.error(404, "未找到该耕地");
        }

        try {
            JSONObject result = seasonalRecommendationService.getSeasonalRecommendation(farmLand);
            return Result.success("季节性推荐成功", result);
        } catch (Exception e) {
            return Result.error(500, "季节性推荐失败：" + e.getMessage());
        }
    }

    /**
     * 获取即将适宜种植的作物
     */
    @GetMapping("/recommend/upcoming")
    public Result<JSONArray> upcomingRecommend(@RequestParam(defaultValue = "60") Integer daysAhead) {
        try {
            JSONArray result = seasonalRecommendationService.getUpcomingPlanting(daysAhead);
            return Result.success("查询成功", result);
        } catch (Exception e) {
            return Result.error(500, "查询失败：" + e.getMessage());
        }
    }
}
