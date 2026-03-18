package org.example.farmrecommendsystem.mapper;

import org.apache.ibatis.annotations.*;
import org.example.farmrecommendsystem.entity.RecommendFeedback;
import java.util.List;
import java.util.Map;

@Mapper
public interface RecommendFeedbackMapper {

    // 查询用户的反馈（关联作物名称）
    @Select("SELECT rf.*, c.crop_name as cropName FROM recommend_feedback rf " +
            "LEFT JOIN crop c ON rf.crop_id = c.id " +
            "WHERE rf.user_id = #{userId} ORDER BY rf.create_time DESC")
    List<RecommendFeedback> listByUserId(@Param("userId") Long userId);

    // 查询所有反馈（管理员用，关联用户昵称和作物名称）
    @Select("SELECT rf.*, c.crop_name as cropName, su.nickname as nickname FROM recommend_feedback rf " +
            "LEFT JOIN crop c ON rf.crop_id = c.id " +
            "LEFT JOIN sys_user su ON rf.user_id = su.id " +
            "ORDER BY rf.create_time DESC")
    List<RecommendFeedback> listAll();

    // 分页查询所有反馈
    @Select("SELECT rf.*, c.crop_name as cropName, su.nickname as nickname FROM recommend_feedback rf " +
            "LEFT JOIN crop c ON rf.crop_id = c.id " +
            "LEFT JOIN sys_user su ON rf.user_id = su.id " +
            "ORDER BY rf.create_time DESC LIMIT #{offset}, #{size}")
    List<RecommendFeedback> listPage(@Param("offset") int offset, @Param("size") int size);

    // 统计总数
    @Select("SELECT COUNT(*) FROM recommend_feedback")
    int countAll();

    // 添加反馈
    @Insert("INSERT INTO recommend_feedback (user_id, farm_land_code, crop_id, rating, comment, actual_yield, create_time) " +
            "VALUES (#{userId}, #{farmLandCode}, #{cropId}, #{rating}, #{comment}, #{actualYield}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int addFeedback(RecommendFeedback feedback);

    // 修改反馈
    @Update("UPDATE recommend_feedback SET rating=#{rating}, comment=#{comment}, actual_yield=#{actualYield} WHERE id=#{id}")
    int updateFeedback(RecommendFeedback feedback);

    // 删除反馈
    @Delete("DELETE FROM recommend_feedback WHERE id = #{id}")
    int deleteFeedback(@Param("id") Integer id);

    // 按ID查询
    @Select("SELECT * FROM recommend_feedback WHERE id = #{id}")
    RecommendFeedback getById(@Param("id") Integer id);

    // 获取某作物的平均评分
    @Select("SELECT IFNULL(AVG(rating), 0) FROM recommend_feedback WHERE crop_id = #{cropId}")
    Double avgRatingByCrop(@Param("cropId") Integer cropId);

    // 反馈统计概览
    @Select("SELECT COUNT(*) as totalCount, IFNULL(AVG(rating), 0) as avgRating FROM recommend_feedback")
    Map<String, Object> getFeedbackStats();

    // 各作物平均评分排行
    @Select("SELECT c.crop_name as cropName, IFNULL(AVG(rf.rating), 0) as avgRating, COUNT(rf.id) as feedbackCount " +
            "FROM recommend_feedback rf LEFT JOIN crop c ON rf.crop_id = c.id " +
            "GROUP BY rf.crop_id, c.crop_name ORDER BY avgRating DESC")
    List<Map<String, Object>> getCropRatingRank();
}
