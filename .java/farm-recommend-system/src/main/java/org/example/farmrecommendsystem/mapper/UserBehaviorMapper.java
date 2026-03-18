package org.example.farmrecommendsystem.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.farmrecommendsystem.entity.UserBehavior;
import java.util.List;

@Mapper
public interface UserBehaviorMapper {
    List<UserBehavior> selectAll();
    
    List<UserBehavior> selectByUserId(@Param("userId") Long userId);
    
    List<UserBehavior> selectByCropId(@Param("cropId") Integer cropId);
    
    int insert(UserBehavior userBehavior);
    
    int deleteById(@Param("id") Integer id);
    
    int deleteOldBehaviors(@Param("days") Integer days);
}
