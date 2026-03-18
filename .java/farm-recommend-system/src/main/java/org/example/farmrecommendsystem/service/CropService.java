package org.example.farmrecommendsystem.service;

import org.example.farmrecommendsystem.entity.Crop;
import java.util.List;
import java.util.Map;

public interface CropService {
    
    /** 查询所有作物 */
    List<Crop> listAll();
    
    /** 根据聚类标签查询适配作物 */
    List<Crop> getByClusterLabel(Integer clusterLabel);
    
    /** 根据作物名称查询 */
    Crop getByName(String cropName);

    /** 根据作物ID查询 */
    Crop getById(Integer id);
    
    /** 新增作物 */
    boolean addCrop(Crop crop);
    
    /** 修改作物 */
    boolean updateCrop(Crop crop);
    
    /** 删除作物 */
    boolean deleteCrop(String cropName);
    
    /** 获取作物统计信息 */
    Map<String, Object> getStatistics();
    
    /** 获取各聚类标签的作物数量统计 */
    List<Map<String, Object>> getCropCountByCluster();

    /** 分页查询作物 */
    Map<String, Object> listPage(int pageNum, int pageSize, String keyword);
}
