package org.example.farmrecommendsystem.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.example.farmrecommendsystem.entity.FarmLand;
import org.example.farmrecommendsystem.mapper.FarmLandMapper;
import org.example.farmrecommendsystem.service.FarmLandService;
import org.example.farmrecommendsystem.util.PythonCallUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FarmLandServiceImpl implements FarmLandService {

    @Autowired
    private FarmLandMapper farmLandMapper;

    @Override
    public List<FarmLand> listAll() {
        return farmLandMapper.listAll();
    }

    @Override
    public FarmLand getByLandCode(String landCode) {
        return farmLandMapper.getByLandCode(landCode);
    }

    @Override
    public boolean addFarmLand(FarmLand farmLand) {
        // 检查编号是否已存在
        if (farmLandMapper.getByLandCode(farmLand.getLandCode()) != null) {
            return false;
        }
        return farmLandMapper.addFarmLand(farmLand) > 0;
    }

    @Override
    public boolean updateFarmLand(FarmLand farmLand) {
        // 检查耕地是否存在
        if (farmLandMapper.getByLandCode(farmLand.getLandCode()) == null) {
            return false;
        }
        return farmLandMapper.updateFarmLand(farmLand) > 0;
    }

    @Override
    public boolean deleteFarmLand(String landCode) {
        // 检查耕地是否存在
        if (farmLandMapper.getByLandCode(landCode) == null) {
            return false;
        }
        return farmLandMapper.deleteFarmLand(landCode) > 0;
    }

    @Override
    @Transactional
    public String doCluster(Integer nClusters) {
        List<FarmLand> farmLandList = farmLandMapper.listAll();
        if (farmLandList.isEmpty()) {
            return "[]";
        }
        
        // 调用Python脚本进行聚类
        String clusterResult = PythonCallUtil.callFarmClusterScript(farmLandList, nClusters);
        
        // 解析结果并持久化到数据库（兼容新旧格式）
        try {
            JSONArray resultArray = null;
            // 新格式：{"clusters": [...], "centers": [...], "features": [...]}
            if (clusterResult.startsWith("{")) {
                JSONObject resultObj = JSONObject.parseObject(clusterResult);
                resultArray = resultObj.getJSONArray("clusters");
            } else if (clusterResult.startsWith("[")) {
                // 旧格式：[{"landCode":"FL001","clusterLabel":0}, ...]
                resultArray = JSONArray.parseArray(clusterResult);
            }
            if (resultArray != null && !resultArray.isEmpty()) {
                for (int i = 0; i < resultArray.size(); i++) {
                    JSONObject obj = resultArray.getJSONObject(i);
                    String landCode = obj.getString("landCode");
                    Integer clusterLabel = obj.getInteger("clusterLabel");
                    farmLandMapper.updateClusterLabel(landCode, clusterLabel);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return clusterResult;
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCount", farmLandMapper.countAll());
        stats.put("avgFertility", String.format("%.2f", farmLandMapper.avgSoilFertility()));
        stats.put("avgPh", String.format("%.2f", farmLandMapper.avgSoilPh()));
        stats.put("clusterCount", farmLandMapper.countClusters());
        stats.put("fertilityDistribution", farmLandMapper.getFertilityDistribution());
        return stats;
    }

    @Override
    public List<FarmLand> getByClusterLabel(Integer clusterLabel) {
        return farmLandMapper.getByClusterLabel(clusterLabel);
    }

    @Override
    public List<Map<String, Object>> getClusterDistribution() {
        return farmLandMapper.getClusterDistribution();
    }

    @Override
    public Map<String, Object> listPage(int pageNum, int pageSize, String keyword) {
        int offset = (pageNum - 1) * pageSize;
        List<FarmLand> records = farmLandMapper.listPage(offset, pageSize, keyword);
        int total = farmLandMapper.countPage(keyword);
        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", total);
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        return result;
    }

    @Override
    public List<Map<String, Object>> getClusterVisualizationData() {
        return farmLandMapper.getClusterVisualizationData();
    }
}
