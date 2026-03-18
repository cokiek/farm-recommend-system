package org.example.farmrecommendsystem.service;

import org.example.farmrecommendsystem.entity.RecommendFeedback;
import java.util.List;
import java.util.Map;

public interface RecommendFeedbackService {
    List<RecommendFeedback> listByUserId(Long userId);
    Map<String, Object> listPage(int pageNum, int pageSize);
    boolean addFeedback(RecommendFeedback feedback);
    boolean updateFeedback(RecommendFeedback feedback);
    boolean deleteFeedback(Integer id);
    RecommendFeedback getById(Integer id);
    Double avgRatingByCrop(Integer cropId);
    Map<String, Object> getFeedbackStats();
    List<Map<String, Object>> getCropRatingRank();
}
