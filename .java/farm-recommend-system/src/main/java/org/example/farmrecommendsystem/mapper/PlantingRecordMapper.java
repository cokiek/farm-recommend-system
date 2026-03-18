package org.example.farmrecommendsystem.mapper;

import org.apache.ibatis.annotations.*;
import org.example.farmrecommendsystem.entity.PlantingRecord;
import java.util.List;
import java.util.Map;

@Mapper
public interface PlantingRecordMapper {

    // 查询用户种植记录（关联作物名称）
    @Select("SELECT pr.*, c.crop_name as cropName FROM planting_record pr " +
            "LEFT JOIN crop c ON pr.crop_id = c.id " +
            "WHERE pr.user_id = #{userId} ORDER BY pr.create_time DESC")
    List<PlantingRecord> listByUserId(@Param("userId") Long userId);

    // 分页查询用户种植记录（可按状态筛选）
    @Select("<script>" +
            "SELECT pr.*, c.crop_name as cropName FROM planting_record pr " +
            "LEFT JOIN crop c ON pr.crop_id = c.id " +
            "WHERE pr.user_id = #{userId} " +
            "<if test='status != null and status != \"\"'> AND pr.status = #{status} </if>" +
            "ORDER BY pr.create_time DESC LIMIT #{offset}, #{size}" +
            "</script>")
    List<PlantingRecord> listPageByUserId(@Param("userId") Long userId, @Param("status") String status,
                                           @Param("offset") int offset, @Param("size") int size);

    // 统计用户记录数
    @Select("<script>" +
            "SELECT COUNT(*) FROM planting_record WHERE user_id = #{userId} " +
            "<if test='status != null and status != \"\"'> AND status = #{status} </if>" +
            "</script>")
    int countByUserId(@Param("userId") Long userId, @Param("status") String status);

    // 查询所有种植记录（管理员）
    @Select("SELECT pr.*, c.crop_name as cropName, su.nickname as nickname FROM planting_record pr " +
            "LEFT JOIN crop c ON pr.crop_id = c.id " +
            "LEFT JOIN sys_user su ON pr.user_id = su.id " +
            "ORDER BY pr.create_time DESC")
    List<PlantingRecord> listAll();

    // 分页查询所有（管理员）
    @Select("SELECT pr.*, c.crop_name as cropName, su.nickname as nickname FROM planting_record pr " +
            "LEFT JOIN crop c ON pr.crop_id = c.id " +
            "LEFT JOIN sys_user su ON pr.user_id = su.id " +
            "ORDER BY pr.create_time DESC LIMIT #{offset}, #{size}")
    List<PlantingRecord> listPageAll(@Param("offset") int offset, @Param("size") int size);

    // 统计所有记录总数
    @Select("SELECT COUNT(*) FROM planting_record")
    int countAllRecords();

    // 新增种植记录
    @Insert("INSERT INTO planting_record (user_id, farm_land_code, crop_id, planting_date, harvest_date, " +
            "actual_yield, status, note, create_time) VALUES (#{userId}, #{farmLandCode}, #{cropId}, " +
            "#{plantingDate}, #{harvestDate}, #{actualYield}, #{status}, #{note}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int addRecord(PlantingRecord record);

    // 修改种植记录
    @Update("UPDATE planting_record SET planting_date=#{plantingDate}, harvest_date=#{harvestDate}, " +
            "actual_yield=#{actualYield}, status=#{status}, note=#{note} WHERE id=#{id}")
    int updateRecord(PlantingRecord record);

    // 删除种植记录
    @Delete("DELETE FROM planting_record WHERE id = #{id}")
    int deleteRecord(@Param("id") Integer id);

    // 按ID查询
    @Select("SELECT * FROM planting_record WHERE id = #{id}")
    PlantingRecord getById(@Param("id") Integer id);

    // 按状态统计数量
    @Select("SELECT status, COUNT(*) as count FROM planting_record GROUP BY status")
    List<Map<String, Object>> countByStatus();
}
