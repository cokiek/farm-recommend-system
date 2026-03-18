package org.example.farmrecommendsystem.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.farmrecommendsystem.entity.CropSeason;
import java.util.List;

@Mapper
public interface CropSeasonMapper {
    List<CropSeason> selectAll();
    
    List<CropSeason> selectByCropId(@Param("cropId") Integer cropId);
    
    List<CropSeason> selectBySeason(@Param("season") String season);
    
    CropSeason selectByCropAndSeason(@Param("cropId") Integer cropId, @Param("season") String season);
    
    int insert(CropSeason cropSeason);
    
    int update(CropSeason cropSeason);
}
