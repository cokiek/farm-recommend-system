package org.example.farmrecommendsystem.service.impl;

import org.example.farmrecommendsystem.entity.UserFavorite;
import org.example.farmrecommendsystem.mapper.UserFavoriteMapper;
import org.example.farmrecommendsystem.service.UserFavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserFavoriteServiceImpl implements UserFavoriteService {

    @Autowired
    private UserFavoriteMapper userFavoriteMapper;

    @Override
    public List<UserFavorite> listByUserId(Long userId) {
        return userFavoriteMapper.listByUserId(userId);
    }

    @Override
    public Map<String, Object> listPage(Long userId, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<UserFavorite> records = userFavoriteMapper.listPageByUserId(userId, offset, pageSize);
        int total = userFavoriteMapper.countByUserId(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", total);
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        return result;
    }

    @Override
    public boolean addFavorite(UserFavorite favorite) {
        // 检查是否已收藏
        if (userFavoriteMapper.getByUserAndLandAndCrop(favorite.getUserId(), favorite.getFarmLandCode(), favorite.getCropId()) != null) {
            return false;
        }
        return userFavoriteMapper.addFavorite(favorite) > 0;
    }

    @Override
    public boolean deleteFavorite(Integer id) {
        return userFavoriteMapper.deleteFavorite(id) > 0;
    }

    @Override
    public boolean isFavorited(Long userId, String farmLandCode, Integer cropId) {
        return userFavoriteMapper.getByUserAndLandAndCrop(userId, farmLandCode, cropId) != null;
    }
}
