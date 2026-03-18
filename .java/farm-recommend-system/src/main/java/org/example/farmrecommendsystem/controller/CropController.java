package org.example.farmrecommendsystem.controller;

import javax.validation.Valid;
import org.example.farmrecommendsystem.common.Result;
import org.example.farmrecommendsystem.entity.Crop;
import org.example.farmrecommendsystem.service.CropService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/crop")
public class CropController {

    @Autowired
    private CropService cropService;

    /**
     * 查询所有作物
     */
    @GetMapping("/list")
    public Result<List<Crop>> listAll() {
        List<Crop> list = cropService.listAll();
        return Result.success("查询成功", list);
    }

    /**
     * 分页查询作物
     */
    @GetMapping("/page")
    public Result<Map<String, Object>> listPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        return Result.success("查询成功", cropService.listPage(pageNum, pageSize, keyword));
    }

    /**
     * 按聚类标签查询作物
     */
    @GetMapping("/getByCluster/{clusterLabel}")
    public Result<List<Crop>> getByClusterLabel(@PathVariable Integer clusterLabel) {
        List<Crop> list = cropService.getByClusterLabel(clusterLabel);
        return Result.success("查询成功", list);
    }

    /**
     * 按作物名称查询
     */
    @GetMapping("/get/{cropName}")
    public Result<Crop> getByName(@PathVariable String cropName) {
        Crop crop = cropService.getByName(cropName);
        if (crop == null) {
            return Result.error(404, "未找到该作物");
        }
        return Result.success("查询成功", crop);
    }

    /**
     * 新增作物
     */
    @PostMapping("/add")
    public Result<String> addCrop(@Valid @RequestBody Crop crop) {
        if (cropService.getByName(crop.getCropName()) != null) {
            return Result.error(400, "作物名称已存在");
        }
        boolean success = cropService.addCrop(crop);
        return success ? Result.success("新增成功", crop.getCropName()) : Result.error("新增失败");
    }

    /**
     * 修改作物
     */
    @PutMapping("/update")
    public Result<String> updateCrop(@Valid @RequestBody Crop crop) {
        if (cropService.getByName(crop.getCropName()) == null) {
            return Result.error(404, "作物不存在");
        }
        boolean success = cropService.updateCrop(crop);
        return success ? Result.success("修改成功", crop.getCropName()) : Result.error("修改失败");
    }

    /**
     * 删除作物
     */
    @DeleteMapping("/delete/{cropName}")
    public Result<String> deleteCrop(@PathVariable String cropName) {
        if (cropService.getByName(cropName) == null) {
            return Result.error(404, "作物不存在");
        }
        boolean success = cropService.deleteCrop(cropName);
        return success ? Result.success("删除成功", cropName) : Result.error("删除失败");
    }
}
