package org.example.farmrecommendsystem.service;

import org.example.farmrecommendsystem.entity.PlantingRecord;
import java.util.List;
import java.util.Map;

public interface PlantingRecordService {
    List<PlantingRecord> listByUserId(Long userId);
    Map<String, Object> listPage(Long userId, String status, int pageNum, int pageSize);
    Map<String, Object> listPageAll(int pageNum, int pageSize);
    boolean addRecord(PlantingRecord record);
    boolean updateRecord(PlantingRecord record);
    boolean deleteRecord(Integer id);
    PlantingRecord getById(Integer id);
    List<Map<String, Object>> countByStatus();
}
