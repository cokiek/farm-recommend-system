package org.example.farmrecommendsystem.mapper;

import org.apache.ibatis.annotations.*;
import org.example.farmrecommendsystem.entity.Crop;
import java.util.List;
import java.util.Map;

@Mapper
public interface CropMapper {
    
    // 1. 查询所有作物
    @Select("SELECT * FROM crop ORDER BY create_time DESC")
    List<Crop> listAll();

    // 2. 按聚类标签查询适配作物
    @Select("SELECT * FROM crop WHERE adapt_cluster_label = #{clusterLabel}")
    List<Crop> getCropByClusterLabel(@Param("clusterLabel") Integer clusterLabel);

    // 3. 新增作物
    @Insert("INSERT INTO crop (crop_name, adapt_cluster_label, economic_benefit, planting_suggestion, create_time) " +
            "VALUES (#{cropName}, #{adaptClusterLabel}, #{economicBenefit}, #{plantingSuggestion}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int addCrop(Crop crop);

    // 4. 修改作物
    @Update("UPDATE crop SET adapt_cluster_label=#{adaptClusterLabel}, economic_benefit=#{economicBenefit}, " +
            "planting_suggestion=#{plantingSuggestion} WHERE crop_name=#{cropName}")
    int updateCrop(Crop crop);

    // 5. 删除作物
    @Delete("DELETE FROM crop WHERE crop_name = #{cropName}")
    int deleteCrop(@Param("cropName") String cropName);
    
    // 6. 按作物名称查询
    @Select("SELECT * FROM crop WHERE crop_name = #{cropName}")
    Crop getByName(@Param("cropName") String cropName);

    // 7. 按作物ID查询
    @Select("SELECT * FROM crop WHERE id = #{id}")
    Crop selectById(@Param("id") Integer id);
    
    // 8. 统计作物总数
    @Select("SELECT COUNT(*) FROM crop")
    int countAll();
    
    // 9. 计算平均经济效益
    @Select("SELECT IFNULL(AVG(economic_benefit), 0) FROM crop")
    Double avgEconomicBenefit();
    
    // 10. 获取最高经济效益作物
    @Select("SELECT * FROM crop ORDER BY economic_benefit DESC LIMIT 1")
    Crop getTopEconomicCrop();
    
    // 11. 按聚类标签统计作物数量
    @Select("SELECT adapt_cluster_label as clusterLabel, COUNT(*) as count FROM crop " +
            "GROUP BY adapt_cluster_label ORDER BY adapt_cluster_label")
    List<Map<String, Object>> getCropCountByCluster();

    // 12. 分页查询
    @Select("<script>" +
            "SELECT * FROM crop " +
            "<where>" +
            "<if test='keyword != null and keyword != \"\"'> AND crop_name LIKE CONCAT('%',#{keyword},'%') </if>" +
            "</where>" +
            "ORDER BY create_time DESC LIMIT #{offset}, #{size}" +
            "</script>")
    List<Crop> listPage(@Param("offset") int offset, @Param("size") int size, @Param("keyword") String keyword);

    // 13. 分页查询总数
    @Select("<script>" +
            "SELECT COUNT(*) FROM crop " +
            "<where>" +
            "<if test='keyword != null and keyword != \"\"'> AND crop_name LIKE CONCAT('%',#{keyword},'%') </if>" +
            "</where>" +
            "</script>")
    int countPage(@Param("keyword") String keyword);
}
