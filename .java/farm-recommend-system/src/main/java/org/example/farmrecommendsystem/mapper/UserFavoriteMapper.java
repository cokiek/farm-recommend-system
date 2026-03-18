package org.example.farmrecommendsystem.mapper;

import org.apache.ibatis.annotations.*;
import org.example.farmrecommendsystem.entity.UserFavorite;
import java.util.List;

@Mapper
public interface UserFavoriteMapper {

    // 查询用户所有收藏（关联作物名称）
    @Select("SELECT uf.*, c.crop_name as cropName FROM user_favorite uf " +
            "LEFT JOIN crop c ON uf.crop_id = c.id " +
            "WHERE uf.user_id = #{userId} ORDER BY uf.create_time DESC")
    List<UserFavorite> listByUserId(@Param("userId") Long userId);

    // 分页查询用户收藏
    @Select("SELECT uf.*, c.crop_name as cropName FROM user_favorite uf " +
            "LEFT JOIN crop c ON uf.crop_id = c.id " +
            "WHERE uf.user_id = #{userId} ORDER BY uf.create_time DESC LIMIT #{offset}, #{size}")
    List<UserFavorite> listPageByUserId(@Param("userId") Long userId, @Param("offset") int offset, @Param("size") int size);

    // 统计用户收藏数
    @Select("SELECT COUNT(*) FROM user_favorite WHERE user_id = #{userId}")
    int countByUserId(@Param("userId") Long userId);

    // 添加收藏
    @Insert("INSERT INTO user_favorite (user_id, farm_land_code, crop_id, note, create_time) " +
            "VALUES (#{userId}, #{farmLandCode}, #{cropId}, #{note}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int addFavorite(UserFavorite favorite);

    // 删除收藏
    @Delete("DELETE FROM user_favorite WHERE id = #{id}")
    int deleteFavorite(@Param("id") Integer id);

    // 按ID查询
    @Select("SELECT * FROM user_favorite WHERE id = #{id}")
    UserFavorite getById(@Param("id") Integer id);

    // 检查是否已收藏
    @Select("SELECT * FROM user_favorite WHERE user_id = #{userId} AND farm_land_code = #{farmLandCode} AND crop_id = #{cropId}")
    UserFavorite getByUserAndLandAndCrop(@Param("userId") Long userId, @Param("farmLandCode") String farmLandCode, @Param("cropId") Integer cropId);
}
