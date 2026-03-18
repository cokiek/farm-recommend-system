package org.example.farmrecommendsystem.controller;

import javax.validation.Valid;
import org.example.farmrecommendsystem.common.Result;
import org.example.farmrecommendsystem.common.UserContext;
import org.example.farmrecommendsystem.entity.PlantingRecord;
import org.example.farmrecommendsystem.service.PlantingRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/planting")
public class PlantingRecordController {

    @Autowired
    private PlantingRecordService recordService;

    /**
     * 查询我的种植记录
     */
    @GetMapping("/my")
    public Result<?> listMyRecords() {
        Long userId = UserContext.getCurrentUserId();
        return Result.success("查询成功", recordService.listByUserId(userId));
    }

    /**
     * 分页查询我的种植记录（可按状态筛选）
     */
    @GetMapping("/page")
    public Result<Map<String, Object>> listPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status) {
        Long userId = UserContext.getCurrentUserId();
        return Result.success("查询成功", recordService.listPage(userId, status, pageNum, pageSize));
    }

    /**
     * 新增种植记录
     */
    @PostMapping("/add")
    public Result<String> addRecord(@Valid @RequestBody PlantingRecord record) {
        record.setUserId(UserContext.getCurrentUserId());
        boolean success = recordService.addRecord(record);
        return success ? Result.success("新增成功") : Result.error("新增失败");
    }

    /**
     * 更新种植记录
     */
    @PutMapping("/update")
    public Result<String> updateRecord(@Valid @RequestBody PlantingRecord record) {
        boolean success = recordService.updateRecord(record);
        return success ? Result.success("更新成功") : Result.error("更新失败");
    }

    /**
     * 删除种植记录
     */
    @DeleteMapping("/delete/{id}")
    public Result<String> deleteRecord(@PathVariable Integer id) {
        boolean success = recordService.deleteRecord(id);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }

    /**
     * 管理员：查询所有种植记录（分页）
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> listAll(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success("查询成功", recordService.listPageAll(pageNum, pageSize));
    }

    /**
     * 按状态统计种植记录数量
     */
    @GetMapping("/countByStatus")
    public Result<?> countByStatus() {
        return Result.success("查询成功", recordService.countByStatus());
    }
}
