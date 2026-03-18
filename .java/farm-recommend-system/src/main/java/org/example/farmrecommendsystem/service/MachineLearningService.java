package org.example.farmrecommendsystem.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.example.farmrecommendsystem.entity.Crop;
import org.example.farmrecommendsystem.entity.FarmLand;
import org.example.farmrecommendsystem.mapper.CropMapper;
import org.example.farmrecommendsystem.mapper.FarmLandMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class MachineLearningService {

    @Autowired
    private FarmLandMapper farmLandMapper;

    @Autowired
    private CropMapper cropMapper;

    private static final String PYTHON_EXEC = "C:\\Users\\86191\\AppData\\Local\\Programs\\Python\\Python39\\python.exe";
    // 使用绝对路径
    private static final String SCRIPT_BASE = "D:\\Graduation Project\\.java\\farm-recommend-system\\src\\main\\resources\\static\\scripts\\";
    private static final String RF_SCRIPT = SCRIPT_BASE + "random_forest.py";
    private static final String NN_SCRIPT = SCRIPT_BASE + "neural_network.py";

    /**
     * 使用随机森林进行作物推荐
     */
    public JSONObject randomForestRecommend(FarmLand farmLand) {
        JSONObject result = new JSONObject();
        
        try {
            // 准备耕地数据
            JSONObject landData = new JSONObject();
            landData.put("landCode", farmLand.getLandCode());
            landData.put("soilFertility", farmLand.getSoilFertility());
            landData.put("soilPh", farmLand.getSoilPh());
            landData.put("rainfall", farmLand.getRainfall());
            landData.put("sunshine", farmLand.getSunshine());
            landData.put("nitrogen", farmLand.getNitrogen());
            landData.put("phosphorus", farmLand.getPhosphorus());
            landData.put("potassium", farmLand.getPotassium());
            landData.put("avgTemperature", farmLand.getAvgTemperature());
            if (farmLand.getClusterLabel() != null) {
                landData.put("clusterLabel", farmLand.getClusterLabel());
            }
            
            // 获取所有耕地数据用于训练
            List<FarmLand> allLands = farmLandMapper.listAll();
            JSONArray landArray = new JSONArray();
            for (FarmLand land : allLands) {
                JSONObject obj = new JSONObject();
                obj.put("landCode", land.getLandCode());
                obj.put("soilFertility", land.getSoilFertility());
                obj.put("soilPh", land.getSoilPh());
                obj.put("rainfall", land.getRainfall());
                obj.put("sunshine", land.getSunshine());
                obj.put("nitrogen", land.getNitrogen());
                obj.put("phosphorus", land.getPhosphorus());
                obj.put("potassium", land.getPotassium());
                obj.put("avgTemperature", land.getAvgTemperature());
                if (land.getClusterLabel() != null) {
                    obj.put("clusterLabel", land.getClusterLabel());
                }
                landArray.add(obj);
            }
            
            // 调用随机森林脚本
            ProcessBuilder pb = new ProcessBuilder(PYTHON_EXEC, RF_SCRIPT, "--stdin");
            pb.redirectErrorStream(false);
            Process process = pb.start();
            
            OutputStream os = process.getOutputStream();
            os.write(landArray.toJSONString().getBytes("UTF-8"));
            os.flush();
            os.close();
            
            String output = readProcessOutput(process);
            process.waitFor(60, TimeUnit.SECONDS);
            
            if (output.startsWith("{")) {
                JSONObject rfResult = JSONObject.parseObject(output);
                result.put("rfPredictions", rfResult.getJSONArray("predictions"));
                result.put("featureImportance", rfResult.getJSONObject("featureImportance"));
                result.put("modelInfo", rfResult.getJSONObject("modelInfo"));
                
                // 解析当前耕地的预测结果
                JSONArray predictions = rfResult.getJSONArray("predictions");
                if (predictions != null) {
                    for (int i = 0; i < predictions.size(); i++) {
                        JSONObject pred = predictions.getJSONObject(i);
                        if (farmLand.getLandCode().equals(pred.getString("landCode"))) {
                            result.put("currentLandPrediction", pred);
                            break;
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("error", e.getMessage());
        }
        
        return result;
    }

    /**
     * 使用神经网络进行作物推荐
     */
    public JSONObject neuralNetworkRecommend(FarmLand farmLand) {
        JSONObject result = new JSONObject();
        
        try {
            // 准备数据
            List<FarmLand> allLands = farmLandMapper.listAll();
            JSONArray landArray = new JSONArray();
            for (FarmLand land : allLands) {
                JSONObject obj = new JSONObject();
                obj.put("landCode", land.getLandCode());
                obj.put("soilFertility", land.getSoilFertility());
                obj.put("soilPh", land.getSoilPh());
                obj.put("rainfall", land.getRainfall());
                obj.put("sunshine", land.getSunshine());
                obj.put("nitrogen", land.getNitrogen());
                obj.put("phosphorus", land.getPhosphorus());
                obj.put("potassium", land.getPotassium());
                obj.put("avgTemperature", land.getAvgTemperature());
                if (land.getClusterLabel() != null) {
                    obj.put("clusterLabel", land.getClusterLabel());
                }
                landArray.add(obj);
            }
            
            // 调用神经网络脚本
            ProcessBuilder pb = new ProcessBuilder(PYTHON_EXEC, NN_SCRIPT, "--stdin");
            pb.redirectErrorStream(false);
            Process process = pb.start();
            
            OutputStream os = process.getOutputStream();
            os.write(landArray.toJSONString().getBytes("UTF-8"));
            os.flush();
            os.close();
            
            String output = readProcessOutput(process);
            process.waitFor(60, TimeUnit.SECONDS);
            
            if (output.startsWith("{")) {
                JSONObject nnResult = JSONObject.parseObject(output);
                result.put("nnPredictions", nnResult.getJSONArray("predictions"));
                result.put("modelInfo", nnResult.getJSONObject("modelInfo"));
                
                // 解析当前耕地的预测结果
                JSONArray predictions = nnResult.getJSONArray("predictions");
                if (predictions != null) {
                    for (int i = 0; i < predictions.size(); i++) {
                        JSONObject pred = predictions.getJSONObject(i);
                        if (farmLand.getLandCode().equals(pred.getString("landCode"))) {
                            result.put("currentLandPrediction", pred);
                            break;
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("error", e.getMessage());
        }
        
        return result;
    }

    /**
     * 综合多种算法的推荐结果
     */
    public JSONObject ensembleRecommend(FarmLand farmLand) {
        JSONObject result = new JSONObject();
        
        // 1. 随机森林推荐
        JSONObject rfResult = randomForestRecommend(farmLand);
        result.put("randomForest", rfResult);
        
        // 2. 神经网络推荐
        JSONObject nnResult = neuralNetworkRecommend(farmLand);
        result.put("neuralNetwork", nnResult);
        
        // 3. 综合评分
        JSONArray combinedRecommendations = new JSONArray();
        
        // 获取所有作物
        List<Crop> allCrops = cropMapper.listAll();
        
        // 计算每个作物的综合得分
        Map<Integer, Double> cropScores = new HashMap<>();
        
        // 从随机森林获取推荐
        JSONArray rfPredictions = rfResult.getJSONArray("rfPredictions");
        if (rfPredictions != null) {
            for (int i = 0; i < rfPredictions.size(); i++) {
                JSONObject pred = rfPredictions.getJSONObject(i);
                if (farmLand.getLandCode().equals(pred.getString("landCode"))) {
                    JSONArray crops = pred.getJSONArray("recommendedCrops");
                    if (crops != null) {
                        for (int j = 0; j < crops.size(); j++) {
                            String cropName = crops.getString(j);
                            double score = (crops.size() - j) * 10.0; // 排名得分
                            cropScores.merge(getCropIdByName(cropName), score, (a, b) -> a + b * 0.4);
                        }
                    }
                    break;
                }
            }
        }
        
        // 从神经网络获取推荐
        JSONArray nnPredictions = nnResult.getJSONArray("nnPredictions");
        if (nnPredictions != null) {
            for (int i = 0; i < nnPredictions.size(); i++) {
                JSONObject pred = nnPredictions.getJSONObject(i);
                if (farmLand.getLandCode().equals(pred.getString("landCode"))) {
                    JSONArray crops = pred.getJSONArray("recommendedCrops");
                    if (crops != null) {
                        for (int j = 0; j < crops.size(); j++) {
                            String cropName = crops.getString(j);
                            double score = (crops.size() - j) * 10.0;
                            cropScores.merge(getCropIdByName(cropName), score, (a, b) -> a + b * 0.4);
                        }
                    }
                    break;
                }
            }
        }
        
        // 排序并返回Top N
        List<Map.Entry<Integer, Double>> sorted = cropScores.entrySet().stream()
            .sorted(Map.Entry.<Integer, Double>comparingByValue().reversed())
            .limit(10)
            .collect(Collectors.toList());
        
        for (Map.Entry<Integer, Double> entry : sorted) {
            Crop crop = cropMapper.selectById(entry.getKey());
            if (crop != null) {
                JSONObject obj = new JSONObject();
                obj.put("cropId", crop.getId());
                obj.put("cropName", crop.getCropName());
                obj.put("mlScore", Math.round(entry.getValue() * 10.0) / 10.0);
                obj.put("economicBenefit", crop.getEconomicBenefit());
                combinedRecommendations.add(obj);
            }
        }
        
        result.put("combinedRecommendations", combinedRecommendations);
        
        return result;
    }

    private Integer getCropIdByName(String cropName) {
        List<Crop> crops = cropMapper.listAll();
        for (Crop c : crops) {
            if (c.getCropName().equals(cropName)) {
                return c.getId();
            }
        }
        return 0;
    }

    private String readProcessOutput(Process process) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        reader.close();
        
        BufferedReader errReader = new BufferedReader(new InputStreamReader(process.getErrorStream(), "UTF-8"));
        StringBuilder errSb = new StringBuilder();
        while ((line = errReader.readLine()) != null) {
            errSb.append(line);
        }
        errReader.close();
        
        if (errSb.length() > 0) {
            System.err.println("Python Error: " + errSb.toString());
        }
        
        return sb.toString();
    }
}
