package org.example.farmrecommendsystem.controller;

import org.example.farmrecommendsystem.common.Result;
import org.example.farmrecommendsystem.common.UserContext;
import org.example.farmrecommendsystem.service.AppLogService;
import org.example.farmrecommendsystem.service.AnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 数据分析控制器 - 提供高级数据分析接口
 * 需要管理员或工厂农场权限
 */
@RestController
@RequestMapping("/analysis")
public class AnalysisController {

    @Autowired
    private AnalysisService analysisService;

    @Autowired
    private AppLogService appLogService;

    /**
     * 检查高级功能权限
     */
    private boolean checkAdvancedAccess() {
        return UserContext.hasAdvancedAccess();
    }

    private Result<Map<String, Object>> checkAccess() {
        if (!checkAdvancedAccess()) {
            return Result.<Map<String, Object>>error(403, "权限不足，需要管理员或工厂农场账号才能访问高级数据分析功能");
        }
        return null;
    }

    /**
     * 耕地 - 作物交叉分析
     * @param dimension 分析维度：1=按聚类 + 作物，2=按土壤质地 + 作物，3=按聚类统计产量和评分
     */
    @GetMapping("/farmland-crop")
    public Result<Map<String, Object>> getFarmlandCropAnalysis(
            @RequestParam(defaultValue = "1") Integer dimension) {
        Result<Map<String, Object>> accessCheck = checkAccess();
        if (accessCheck != null) return accessCheck;

        Map<String, Object> result = analysisService.getFarmlandCropAnalysis(dimension);
        return Result.success("查询成功", result);
    }

    /**
     * 时间趋势分析
     * @param type 分析类型：planting=种植趋势，yield=产量趋势，crop=作物增长，feedback=反馈趋势
     * @param startDate 开始日期 (yyyy-MM-dd)
     * @param endDate 结束日期 (yyyy-MM-dd)
     */
    @GetMapping("/trend")
    public Result<Map<String, Object>> getTrendAnalysis(
            @RequestParam String type,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") String startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") String endDate) {
        Result<Map<String, Object>> accessCheck = checkAccess();
        if (accessCheck != null) return accessCheck;

        Map<String, Object> result = analysisService.getTrendAnalysis(type, startDate, endDate);
        return Result.success("查询成功", result);
    }

    /**
     * 相关性分析
     * @param factor1 因子 1：fertility=肥力，rainfall=降水，sunshine=日照，ph=pH 值
     * @param factor2 因子 2：yield=产量，rating=评分，benefit=效益
     */
    @GetMapping("/correlation")
    public Result<Map<String, Object>> getCorrelationAnalysis(
            @RequestParam String factor1,
            @RequestParam String factor2) {
        Result<Map<String, Object>> accessCheck = checkAccess();
        if (accessCheck != null) return accessCheck;

        Map<String, Object> result = analysisService.getCorrelationAnalysis(factor1, factor2);
        return Result.success("查询成功", result);
    }

    /**
     * 用户行为分析
     */
    @GetMapping("/user-behavior")
    public Result<Map<String, Object>> getUserBehaviorAnalysis() {
        Result<Map<String, Object>> accessCheck = checkAccess();
        if (accessCheck != null) return accessCheck;

        Map<String, Object> result = analysisService.getUserBehaviorAnalysis();
        return Result.success("查询成功", result);
    }
    
    /**
     * 管理员驾驶舱数据（仅管理员可访问）
     * 注意：实际项目中应添加@PreAuthorize("hasRole('ADMIN')") 权限注解
     */
    @GetMapping("/admin/dashboard")
    public Result<Map<String, Object>> getAdminDashboard() {
        Map<String, Object> result = analysisService.getAdminDashboard();
        return Result.success("查询成功", result);
    }

    /**
     * 管理员日志列表（仅管理员可访问，用于排查 Bug、查看 AI 输出等）
     */
    @GetMapping("/admin/logs")
    public Result<Map<String, Object>> getAdminLogs(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String module) {
        if (!UserContext.isAdmin()) {
            return Result.error(403, "仅管理员可查看日志");
        }
        Map<String, Object> result = appLogService.getLogs(page, pageSize, level, module);
        return Result.success("查询成功", result);
    }
}
