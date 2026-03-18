package org.example.farmrecommendsystem.mapper;

import org.apache.ibatis.annotations.*;
import org.example.farmrecommendsystem.entity.FarmLand;
import java.util.List;
import java.util.Map;

@Mapper
public interface FarmLandMapper {
    
    // 1. 查询所有耕地
    @Select("SELECT * FROM farm_land ORDER BY create_time DESC")
    List<FarmLand> listAll();

    // 2. 按编号查询耕地
    @Select("SELECT * FROM farm_land WHERE land_code = #{landCode}")
    FarmLand getByLandCode(@Param("landCode") String landCode);

    // 3. 新增耕地（含新字段）
    @Insert("INSERT INTO farm_land (land_code, soil_fertility, soil_ph, rainfall, sunshine, " +
            "nitrogen, phosphorus, potassium, soil_texture, avg_temperature, frost_free_period, create_time) " +
            "VALUES (#{landCode}, #{soilFertility}, #{soilPh}, #{rainfall}, #{sunshine}, " +
            "#{nitrogen}, #{phosphorus}, #{potassium}, #{soilTexture}, #{avgTemperature}, #{frostFreePeriod}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int addFarmLand(FarmLand farmLand);

    // 4. 修改耕地（含新字段）
    @Update("UPDATE farm_land SET soil_fertility=#{soilFertility}, soil_ph=#{soilPh}, " +
            "rainfall=#{rainfall}, sunshine=#{sunshine}, " +
            "nitrogen=#{nitrogen}, phosphorus=#{phosphorus}, potassium=#{potassium}, " +
            "soil_texture=#{soilTexture}, avg_temperature=#{avgTemperature}, frost_free_period=#{frostFreePeriod} " +
            "WHERE land_code=#{landCode}")
    int updateFarmLand(FarmLand farmLand);

    // 5. 删除耕地
    @Delete("DELETE FROM farm_land WHERE land_code = #{landCode}")
    int deleteFarmLand(@Param("landCode") String landCode);
    
    // 6. 更新聚类标签
    @Update("UPDATE farm_land SET cluster_label = #{clusterLabel} WHERE land_code = #{landCode}")
    int updateClusterLabel(@Param("landCode") String landCode, @Param("clusterLabel") Integer clusterLabel);
    
    // 7. 按聚类标签查询
    @Select("SELECT * FROM farm_land WHERE cluster_label = #{clusterLabel} ORDER BY create_time DESC")
    List<FarmLand> getByClusterLabel(@Param("clusterLabel") Integer clusterLabel);
    
    // 8. 统计耕地总数
    @Select("SELECT COUNT(*) FROM farm_land")
    int countAll();
    
    // 9. 计算平均土壤肥力
    @Select("SELECT IFNULL(AVG(soil_fertility), 0) FROM farm_land")
    Double avgSoilFertility();
    
    // 10. 计算平均土壤pH值
    @Select("SELECT IFNULL(AVG(soil_ph), 0) FROM farm_land")
    Double avgSoilPh();
    
    // 11. 获取聚类分布统计
    @Select("SELECT cluster_label as clusterLabel, COUNT(*) as count FROM farm_land " +
            "WHERE cluster_label IS NOT NULL GROUP BY cluster_label ORDER BY cluster_label")
    List<Map<String, Object>> getClusterDistribution();
    
    // 12. 获取聚类数量（不同的聚类标签数）
    @Select("SELECT COUNT(DISTINCT cluster_label) FROM farm_land WHERE cluster_label IS NOT NULL")
    int countClusters();
    
    // 13. 按肥力区间统计
    @Select("SELECT " +
            "SUM(CASE WHEN soil_fertility < 10 THEN 1 ELSE 0 END) as 'range_0_10', " +
            "SUM(CASE WHEN soil_fertility >= 10 AND soil_fertility < 20 THEN 1 ELSE 0 END) as 'range_10_20', " +
            "SUM(CASE WHEN soil_fertility >= 20 AND soil_fertility < 30 THEN 1 ELSE 0 END) as 'range_20_30', " +
            "SUM(CASE WHEN soil_fertility >= 30 AND soil_fertility < 40 THEN 1 ELSE 0 END) as 'range_30_40', " +
            "SUM(CASE WHEN soil_fertility >= 40 THEN 1 ELSE 0 END) as 'range_40_50' " +
            "FROM farm_land")
    Map<String, Object> getFertilityDistribution();

    // 14. 分页查询（模糊搜索耕地编号）
    @Select("<script>" +
            "SELECT * FROM farm_land " +
            "<where>" +
            "<if test='keyword != null and keyword != \"\"'> AND land_code LIKE CONCAT('%',#{keyword},'%') </if>" +
            "</where>" +
            "ORDER BY create_time DESC LIMIT #{offset}, #{size}" +
            "</script>")
    List<FarmLand> listPage(@Param("offset") int offset, @Param("size") int size, @Param("keyword") String keyword);

    // 15. 分页查询总数
    @Select("<script>" +
            "SELECT COUNT(*) FROM farm_land " +
            "<where>" +
            "<if test='keyword != null and keyword != \"\"'> AND land_code LIKE CONCAT('%',#{keyword},'%') </if>" +
            "</where>" +
            "</script>")
    int countPage(@Param("keyword") String keyword);

    // 16. 获取聚类与作物绑定数据（按聚类聚合：平均肥力/pH/降水、耕地数、适配作物名列表，供雷达图/柱状图/绑定表使用）
    @Select("SELECT f.cluster_label AS clusterLabel, " +
            "COUNT(*) AS farmLandCount, " +
            "AVG(f.soil_fertility) AS avgFertility, " +
            "AVG(f.soil_ph) AS avgPh, " +
            "AVG(f.rainfall) AS avgRainfall, " +
            "(SELECT GROUP_CONCAT(c.crop_name) FROM crop c WHERE c.adapt_cluster_label = f.cluster_label) AS cropNames " +
            "FROM farm_land f WHERE f.cluster_label IS NOT NULL " +
            "GROUP BY f.cluster_label ORDER BY f.cluster_label")
    List<Map<String, Object>> getClusterVisualizationData();
}
