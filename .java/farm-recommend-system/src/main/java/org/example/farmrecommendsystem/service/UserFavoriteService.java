package org.example.farmrecommendsystem.service;

import org.example.farmrecommendsystem.entity.UserFavorite;
import java.util.List;
import java.util.Map;

public interface UserFavoriteService {
    List<UserFavorite> listByUserId(Long userId);
    Map<String, Object> listPage(Long userId, int pageNum, int pageSize);
    boolean addFavorite(UserFavorite favorite);
    boolean deleteFavorite(Integer id);
    boolean isFavorited(Long userId, String farmLandCode, Integer cropId);
}
