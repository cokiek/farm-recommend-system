package org.example.farmrecommendsystem.controller;

import javax.validation.Valid;
import org.example.farmrecommendsystem.common.Result;
import org.example.farmrecommendsystem.common.UserContext;
import org.example.farmrecommendsystem.entity.UserFavorite;
import org.example.farmrecommendsystem.service.UserFavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/favorite")
public class UserFavoriteController {

    @Autowired
    private UserFavoriteService favoriteService;

    /**
     * 查询我的收藏列表
     */
    @GetMapping("/list")
    public Result<?> listMyFavorites() {
        Long userId = UserContext.getCurrentUserId();
        return Result.success("查询成功", favoriteService.listByUserId(userId));
    }

    /**
     * 分页查询我的收藏
     */
    @GetMapping("/page")
    public Result<Map<String, Object>> listPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Long userId = UserContext.getCurrentUserId();
        return Result.success("查询成功", favoriteService.listPage(userId, pageNum, pageSize));
    }

    /**
     * 添加收藏
     */
    @PostMapping("/add")
    public Result<String> addFavorite(@RequestBody UserFavorite favorite) {
        favorite.setUserId(UserContext.getCurrentUserId());
        boolean success = favoriteService.addFavorite(favorite);
        return success ? Result.success("收藏成功") : Result.error("该方案已收藏");
    }

    /**
     * 取消收藏
     */
    @DeleteMapping("/delete/{id}")
    public Result<String> deleteFavorite(@PathVariable Integer id) {
        boolean success = favoriteService.deleteFavorite(id);
        return success ? Result.success("取消收藏成功") : Result.error("操作失败");
    }

    /**
     * 检查是否已收藏
     */
    @GetMapping("/check")
    public Result<Boolean> checkFavorite(
            @RequestParam String farmLandCode,
            @RequestParam Integer cropId) {
        Long userId = UserContext.getCurrentUserId();
        boolean favorited = favoriteService.isFavorited(userId, farmLandCode, cropId);
        return Result.success("查询成功", favorited);
    }
}
