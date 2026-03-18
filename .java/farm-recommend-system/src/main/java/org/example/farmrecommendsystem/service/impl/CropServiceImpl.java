package org.example.farmrecommendsystem.service.impl;

import org.example.farmrecommendsystem.entity.Crop;
import org.example.farmrecommendsystem.mapper.CropMapper;
import org.example.farmrecommendsystem.service.CropService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CropServiceImpl implements CropService {

    @Autowired
    private CropMapper cropMapper;

    @Override
    public List<Crop> listAll() {
        return cropMapper.listAll();
    }

    @Override
    public List<Crop> getByClusterLabel(Integer clusterLabel) {
        return cropMapper.getCropByClusterLabel(clusterLabel);
    }

    @Override
    public Crop getByName(String cropName) {
        return cropMapper.getByName(cropName);
    }

    @Override
    public Crop getById(Integer id) {
        return cropMapper.selectById(id);
    }

    @Override
    public boolean addCrop(Crop crop) {
        // 检查作物名称是否已存在
        if (cropMapper.getByName(crop.getCropName()) != null) {
            return false;
        }
        return cropMapper.addCrop(crop) > 0;
    }

    @Override
    public boolean updateCrop(Crop crop) {
        // 检查作物是否存在
        if (cropMapper.getByName(crop.getCropName()) == null) {
            return false;
        }
        return cropMapper.updateCrop(crop) > 0;
    }

    @Override
    public boolean deleteCrop(String cropName) {
        // 检查作物是否存在
        if (cropMapper.getByName(cropName) == null) {
            return false;
        }
        return cropMapper.deleteCrop(cropName) > 0;
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCount", cropMapper.countAll());
        stats.put("avgBenefit", String.format("%.2f", cropMapper.avgEconomicBenefit()));
        
        Crop topCrop = cropMapper.getTopEconomicCrop();
        if (topCrop != null) {
            stats.put("topCropName", topCrop.getCropName());
            stats.put("topCropBenefit", topCrop.getEconomicBenefit());
        }
        
        return stats;
    }

    @Override
    public List<Map<String, Object>> getCropCountByCluster() {
        return cropMapper.getCropCountByCluster();
    }

    @Override
    public Map<String, Object> listPage(int pageNum, int pageSize, String keyword) {
        int offset = (pageNum - 1) * pageSize;
        List<Crop> records = cropMapper.listPage(offset, pageSize, keyword);
        int total = cropMapper.countPage(keyword);
        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", total);
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        return result;
    }
}
