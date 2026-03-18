package org.example.farmrecommendsystem.service;

import org.example.farmrecommendsystem.entity.FarmLand;
import java.util.List;
import java.util.Map;

public interface FarmLandService {
    
    /** 查询所有耕地 */
    List<FarmLand> listAll();
    
    /** 根据耕地编号查询 */
    FarmLand getByLandCode(String landCode);
    
    /** 新增耕地 */
    boolean addFarmLand(FarmLand farmLand);
    
    /** 修改耕地 */
    boolean updateFarmLand(FarmLand farmLand);
    
    /** 删除耕地 */
    boolean deleteFarmLand(String landCode);
    
    /** 执行聚类分析并持久化结果 */
    String doCluster(Integer nClusters);
    
    /** 获取耕地统计信息 */
    Map<String, Object> getStatistics();
    
    /** 根据聚类标签获取耕地列表 */
    List<FarmLand> getByClusterLabel(Integer clusterLabel);
    
    /** 获取聚类分布统计 */
    List<Map<String, Object>> getClusterDistribution();

    /** 分页查询耕地 */
    Map<String, Object> listPage(int pageNum, int pageSize, String keyword);

    /** 获取聚类可视化数据 */
    List<Map<String, Object>> getClusterVisualizationData();
}
