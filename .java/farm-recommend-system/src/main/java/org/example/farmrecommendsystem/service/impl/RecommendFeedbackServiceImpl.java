package org.example.farmrecommendsystem.service.impl;

import org.example.farmrecommendsystem.entity.RecommendFeedback;
import org.example.farmrecommendsystem.mapper.RecommendFeedbackMapper;
import org.example.farmrecommendsystem.service.RecommendFeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RecommendFeedbackServiceImpl implements RecommendFeedbackService {

    @Autowired
    private RecommendFeedbackMapper feedbackMapper;

    @Override
    public List<RecommendFeedback> listByUserId(Long userId) {
        return feedbackMapper.listByUserId(userId);
    }

    @Override
    public Map<String, Object> listPage(int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<RecommendFeedback> records = feedbackMapper.listPage(offset, pageSize);
        int total = feedbackMapper.countAll();
        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", total);
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        return result;
    }

    @Override
    public boolean addFeedback(RecommendFeedback feedback) {
        return feedbackMapper.addFeedback(feedback) > 0;
    }

    @Override
    public boolean updateFeedback(RecommendFeedback feedback) {
        return feedbackMapper.updateFeedback(feedback) > 0;
    }

    @Override
    public boolean deleteFeedback(Integer id) {
        return feedbackMapper.deleteFeedback(id) > 0;
    }

    @Override
    public RecommendFeedback getById(Integer id) {
        return feedbackMapper.getById(id);
    }

    @Override
    public Double avgRatingByCrop(Integer cropId) {
        return feedbackMapper.avgRatingByCrop(cropId);
    }

    @Override
    public Map<String, Object> getFeedbackStats() {
        return feedbackMapper.getFeedbackStats();
    }

    @Override
    public List<Map<String, Object>> getCropRatingRank() {
        return feedbackMapper.getCropRatingRank();
    }
}
