package org.example.farmrecommendsystem.service.impl;

import org.example.farmrecommendsystem.entity.PlantingRecord;
import org.example.farmrecommendsystem.mapper.PlantingRecordMapper;
import org.example.farmrecommendsystem.service.PlantingRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PlantingRecordServiceImpl implements PlantingRecordService {

    @Autowired
    private PlantingRecordMapper recordMapper;

    @Override
    public List<PlantingRecord> listByUserId(Long userId) {
        return recordMapper.listByUserId(userId);
    }

    @Override
    public Map<String, Object> listPage(Long userId, String status, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<PlantingRecord> records = recordMapper.listPageByUserId(userId, status, offset, pageSize);
        int total = recordMapper.countByUserId(userId, status);
        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", total);
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        return result;
    }

    @Override
    public Map<String, Object> listPageAll(int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<PlantingRecord> records = recordMapper.listPageAll(offset, pageSize);
        int total = recordMapper.countAllRecords();
        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", total);
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        return result;
    }

    @Override
    public boolean addRecord(PlantingRecord record) {
        if (record.getStatus() == null || record.getStatus().isEmpty()) {
            record.setStatus("PLANNED");
        }
        return recordMapper.addRecord(record) > 0;
    }

    @Override
    public boolean updateRecord(PlantingRecord record) {
        return recordMapper.updateRecord(record) > 0;
    }

    @Override
    public boolean deleteRecord(Integer id) {
        return recordMapper.deleteRecord(id) > 0;
    }

    @Override
    public PlantingRecord getById(Integer id) {
        return recordMapper.getById(id);
    }

    @Override
    public List<Map<String, Object>> countByStatus() {
        return recordMapper.countByStatus();
    }
}
