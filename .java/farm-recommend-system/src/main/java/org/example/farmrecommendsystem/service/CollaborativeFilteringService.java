package org.example.farmrecommendsystem.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.example.farmrecommendsystem.entity.Crop;
import org.example.farmrecommendsystem.entity.FarmLand;
import org.example.farmrecommendsystem.entity.UserBehavior;
import org.example.farmrecommendsystem.mapper.CropMapper;
import org.example.farmrecommendsystem.mapper.FarmLandMapper;
import org.example.farmrecommendsystem.mapper.UserBehaviorMapper;
import org.example.farmrecommendsystem.util.PythonCallUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CollaborativeFilteringService {

    @Autowired
    private UserBehaviorMapper userBehaviorMapper;

    @Autowired
    private CropMapper cropMapper;

    @Autowired
    private FarmLandMapper farmLandMapper;

    private static final String PYTHON_SCRIPT = "D:\\Graduation Project\\.java\\farm-recommend-system\\src\\main\\resources\\static\\scripts\\collaborative_filtering.py";
    private static final String PYTHON_EXEC = "C:\\Users\\86191\\AppData\\Local\\Programs\\Python\\Python39\\python.exe";

    /**
     * 记录用户行为
     */
    public void recordBehavior(Long userId, Integer cropId, String behaviorType, String farmLandCode) {
        UserBehavior behavior = new UserBehavior();
        behavior.setUserId(userId);
        behavior.setCropId(cropId);
        behavior.setBehaviorType(behaviorType);
        behavior.setFarmLandCode(farmLandCode);
        
        // 行为权重
        float weight;
        switch (behaviorType) {
            case "VIEW":
                weight = 1.0f;
                break;
            case "FAVORITE":
                weight = 2.0f;
                break;
            case "PLANT":
                weight = 3.0f;
                break;
            case "RATE":
                weight = 4.0f;
                break;
            default:
                weight = 1.0f;
                break;
        }
        behavior.setWeight(weight);
        
        userBehaviorMapper.insert(behavior);
    }

    /**
     * 为用户获取协同过滤推荐
     */
    public JSONObject getRecommendations(Long userId, int limit) {
        JSONObject result = new JSONObject();
        
        // 获取所有用户行为
        List<UserBehavior> behaviors = userBehaviorMapper.selectAll();
        
        if (behaviors.isEmpty()) {
            result.put("recommendations", new JSONArray());
            result.put("message", "暂无用户行为数据");
            return result;
        }
        
        try {
            // 转换为JSON格式
            JSONArray behaviorArray = new JSONArray();
            for (UserBehavior b : behaviors) {
                JSONObject obj = new JSONObject();
                obj.put("user_id", b.getUserId());
                obj.put("crop_id", b.getCropId());
                obj.put("behavior_type", b.getBehaviorType());
                obj.put("weight", b.getWeight());
                behaviorArray.add(obj);
            }
            
            // 调用Python协同过滤脚本
            String behaviorJson = behaviorArray.toJSONString();
            String pythonCmd = PYTHON_EXEC + " " + PYTHON_SCRIPT + " recommend " + userId;
            
            ProcessBuilder pb = new ProcessBuilder(PYTHON_EXEC, PYTHON_SCRIPT, "recommend", userId.toString());
            pb.redirectErrorStream(false);
            Process process = pb.start();
            
            java.io.OutputStream os = process.getOutputStream();
            os.write(behaviorJson.getBytes("UTF-8"));
            os.flush();
            os.close();
            
            // 读取结果
            java.io.BufferedReader reader = new java.io.BufferedReader(
                new java.io.InputStreamReader(process.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            reader.close();
            process.waitFor();
            
            String output = sb.toString();
            if (output.startsWith("{")) {
                JSONObject cfResult = JSONObject.parseObject(output);
                
                // 转换作物ID为作物信息
                JSONArray recommendations = cfResult.getJSONArray("recommendations");
                JSONArray enrichedRecommendations = new JSONArray();
                
                for (int i = 0; i < recommendations.size(); i++) {
                    JSONObject rec = recommendations.getJSONObject(i);
                    Integer cropId = rec.getInteger("crop_id");
                    
                    // 获取作物详情
                    Crop crop = cropMapper.selectById(cropId);
                    if (crop != null) {
                        JSONObject enriched = new JSONObject();
                        enriched.put("cropId", cropId);
                        enriched.put("cropName", crop.getCropName());
                        enriched.put("score", rec.getFloat("score"));
                        enriched.put("reason", rec.getString("reason"));
                        enriched.put("economicBenefit", crop.getEconomicBenefit());
                        enrichedRecommendations.add(enriched);
                    }
                }
                
                result.put("recommendations", enrichedRecommendations);
                result.put("similarUsers", cfResult.getJSONArray("similarUsers"));
                result.put("userProfile", cfResult.getJSONObject("userProfile"));
            } else {
                // 备用方案：基于用户历史行为的简单推荐
                result.put("recommendations", getFallbackRecommendations(userId, limit));
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("recommendations", getFallbackRecommendations(userId, limit));
        }
        
        return result;
    }

    /**
     * 备用推荐方案：基于用户历史行为
     */
    private JSONArray getFallbackRecommendations(Long userId, int limit) {
        JSONArray result = new JSONArray();
        
        // 获取用户历史种植的作物
        List<UserBehavior> userBehaviors = userBehaviorMapper.selectByUserId(userId);
        
        if (userBehaviors.isEmpty()) {
            // 新用户，返回热门作物
            List<Crop> allCrops = cropMapper.listAll();
            for (int i = 0; i < Math.min(limit, allCrops.size()); i++) {
                Crop c = allCrops.get(i);
                JSONObject obj = new JSONObject();
                obj.put("cropId", c.getId());
                obj.put("cropName", c.getCropName());
                obj.put("score", 5.0 - i * 0.5);
                obj.put("reason", "热门推荐");
                obj.put("economicBenefit", c.getEconomicBenefit());
                result.add(obj);
            }
            return result;
        }
        
        // 统计用户偏好
        Map<Integer, Float> cropScores = new HashMap<>();
        for (UserBehavior b : userBehaviors) {
            float current = cropScores.getOrDefault(b.getCropId(), 0f);
            cropScores.put(b.getCropId(), current + b.getWeight());
        }
        
        // 排序并获取Top N
        List<Map.Entry<Integer, Float>> sorted = cropScores.entrySet().stream()
            .sorted(Map.Entry.<Integer, Float>comparingByValue().reversed())
            .limit(limit)
            .collect(Collectors.toList());
        
        // 获取相似用户偏好的作物
        List<UserBehavior> otherBehaviors = userBehaviorMapper.selectAll().stream()
            .filter(b -> !b.getUserId().equals(userId))
            .collect(Collectors.toList());
        
        for (Map.Entry<Integer, Float> entry : sorted) {
            Crop crop = cropMapper.selectById(entry.getKey());
            if (crop != null) {
                JSONObject obj = new JSONObject();
                obj.put("cropId", crop.getId());
                obj.put("cropName", crop.getCropName());
                obj.put("score", entry.getValue());
                obj.put("reason", "基于您的种植历史");
                obj.put("economicBenefit", crop.getEconomicBenefit());
                result.add(obj);
            }
        }
        
        return result;
    }

    /**
     * 获取用户相似度
     */
    public JSONArray getUserSimilarity() {
        List<UserBehavior> behaviors = userBehaviorMapper.selectAll();
        
        if (behaviors.isEmpty()) {
            return new JSONArray();
        }
        
        // 构建用户-作物矩阵并计算相似度
        Map<Long, Map<Integer, Float>> userCropMatrix = new HashMap<>();
        
        for (UserBehavior b : behaviors) {
            userCropMatrix.computeIfAbsent(b.getUserId(), k -> new HashMap<>());
            Map<Integer, Float> cropScores = userCropMatrix.get(b.getUserId());
            cropScores.put(b.getCropId(), cropScores.getOrDefault(b.getCropId(), 0f) + b.getWeight());
        }
        
        // 计算余弦相似度
        JSONArray similarities = new JSONArray();
        List<Long> userIds = new ArrayList<>(userCropMatrix.keySet());
        
        for (int i = 0; i < userIds.size(); i++) {
            for (int j = i + 1; j < userIds.size(); j++) {
                Long uid1 = userIds.get(i);
                Long uid2 = userIds.get(j);
                
                double sim = cosineSimilarity(userCropMatrix.get(uid1), userCropMatrix.get(uid2));
                
                if (sim > 0.1) {
                    JSONObject obj = new JSONObject();
                    obj.put("userId1", uid1);
                    obj.put("userId2", uid2);
                    obj.put("similarity", Math.round(sim * 1000) / 1000.0);
                    similarities.add(obj);
                }
            }
        }
        
        return similarities;
    }

    /**
     * 计算余弦相似度
     */
    private double cosineSimilarity(Map<Integer, Float> vec1, Map<Integer, Float> vec2) {
        if (vec1 == null || vec2 == null || vec1.isEmpty() || vec2.isEmpty()) {
            return 0;
        }
        
        Set<Integer> keys = new HashSet<>(vec1.keySet());
        keys.retainAll(vec2.keySet());
        
        if (keys.isEmpty()) {
            return 0;
        }
        
        double dotProduct = 0;
        double norm1 = 0;
        double norm2 = 0;
        
        for (Integer key : keys) {
            dotProduct += vec1.get(key) * vec2.get(key);
        }
        
        for (Float v : vec1.values()) {
            norm1 += v * v;
        }
        for (Float v : vec2.values()) {
            norm2 += v * v;
        }
        
        if (norm1 == 0 || norm2 == 0) {
            return 0;
        }
        
        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }
}
