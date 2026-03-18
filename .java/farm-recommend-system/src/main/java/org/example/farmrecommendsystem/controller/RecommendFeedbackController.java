package org.example.farmrecommendsystem.controller;

import javax.validation.Valid;
import org.example.farmrecommendsystem.common.Result;
import org.example.farmrecommendsystem.common.UserContext;
import org.example.farmrecommendsystem.entity.RecommendFeedback;
import org.example.farmrecommendsystem.service.RecommendFeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/feedback")
public class RecommendFeedbackController {

    @Autowired
    private RecommendFeedbackService feedbackService;

    /**
     * 查询我的反馈
     */
    @GetMapping("/my")
    public Result<?> listMyFeedback() {
        Long userId = UserContext.getCurrentUserId();
        return Result.success("查询成功", feedbackService.listByUserId(userId));
    }

    /**
     * 管理员：分页查询所有反馈
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> listAll(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success("查询成功", feedbackService.listPage(pageNum, pageSize));
    }

    /**
     * 提交反馈
     */
    @PostMapping("/add")
    public Result<String> addFeedback(@Valid @RequestBody RecommendFeedback feedback) {
        feedback.setUserId(UserContext.getCurrentUserId());
        boolean success = feedbackService.addFeedback(feedback);
        return success ? Result.success("反馈提交成功") : Result.error("提交失败");
    }

    /**
     * 修改反馈
     */
    @PutMapping("/update")
    public Result<String> updateFeedback(@Valid @RequestBody RecommendFeedback feedback) {
        boolean success = feedbackService.updateFeedback(feedback);
        return success ? Result.success("修改成功") : Result.error("修改失败");
    }

    /**
     * 删除反馈
     */
    @DeleteMapping("/delete/{id}")
    public Result<String> deleteFeedback(@PathVariable Integer id) {
        boolean success = feedbackService.deleteFeedback(id);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }

    /**
     * 反馈统计（管理员）
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getFeedbackStats() {
        return Result.success("查询成功", feedbackService.getFeedbackStats());
    }

    /**
     * 获取某作物的平均评分
     */
    @GetMapping("/avgRating/{cropId}")
    public Result<Double> avgRatingByCrop(@PathVariable Integer cropId) {
        return Result.success("查询成功", feedbackService.avgRatingByCrop(cropId));
    }

    /**
     * 各作物评分排行
     */
    @GetMapping("/cropRatingRank")
    public Result<?> getCropRatingRank() {
        return Result.success("查询成功", feedbackService.getCropRatingRank());
    }
}
