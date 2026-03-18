package org.example.farmrecommendsystem.service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 数据分析服务接口
 */
public interface AnalysisService {
    
    /**
     * 耕地 - 作物交叉分析
     * @param dimension 分析维度：1=按聚类 + 作物，2=按土壤质地 + 作物，3=按聚类统计产量和评分
     * @return 分析结果
     */
    Map<String, Object> getFarmlandCropAnalysis(Integer dimension);
    
    /**
     * 时间趋势分析
     * @param type 分析类型：planting=种植趋势，yield=产量趋势，crop=作物增长，feedback=反馈趋势
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 趋势数据
     */
    Map<String, Object> getTrendAnalysis(String type, String startDate, String endDate);
    
    /**
     * 相关性分析
     * @param factor1 因子 1：fertility=肥力，rainfall=降水，sunshine=日照，ph=pH 值
     * @param factor2 因子 2：yield=产量，rating=评分，benefit=效益
     * @return 相关性分析结果
     */
    Map<String, Object> getCorrelationAnalysis(String factor1, String factor2);
    
    /**
     * 用户行为分析
     * @return 用户行为统计数据
     */
    Map<String, Object> getUserBehaviorAnalysis();
    
    /**
     * 管理员驾驶舱数据
     * @return 综合管理数据
     */
    Map<String, Object> getAdminDashboard();
}
