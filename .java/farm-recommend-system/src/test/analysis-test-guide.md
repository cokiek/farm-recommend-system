### 高级数据分析功能测试指南

## 一、后端接口测试

### 1. 耕地 - 作物交叉分析接口

**请求：**
```http
GET http://localhost:8080/analysis/farmland-crop?dimension=1
```

**预期响应：**
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "chartType": "grouped-bar",
    "title": "耕地 - 作物交叉分析（按聚类）",
    "data": [
      {
        "cluster_label": 0,
        "crop_name": "作物 A",
        "farmland_count": 5,
        "avg_yield": 450.5,
        "avg_benefit": 3200.0,
        "avg_rating": 4.2
      }
    ],
    "summary": {
      "totalRecords": 24,
      "avgYield": 425.5,
      "avgRating": 4.1
    }
  }
}
```

### 2. 时间趋势分析接口

**请求：**
```http
GET http://localhost:8080/analysis/trend?type=planting&startDate=2025-01-01&endDate=2026-03-09
```

**预期响应：**
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "chartType": "line-bar",
    "title": "种植趋势分析",
    "data": [
      {
        "period": "2025-01",
        "count": 15,
        "harvested_count": 10,
        "avg_yield": 420.5
      }
    ],
    "growthRate": 12.5,
    "trend": "UP"
  }
}
```

### 3. 相关性分析接口

**请求：**
```http
GET http://localhost:8080/analysis/correlation?factor1=fertility&factor2=yield
```

**预期响应：**
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "chartType": "scatter",
    "title": "土壤肥力与实际产量相关性分析",
    "data": [
      {
        "x_value": 18.5,
        "y_value": 450.2,
        "land_code": "FL001",
        "crop_name": "水稻"
      }
    ],
    "correlation": 0.75,
    "correlationStrength": "强相关",
    "regression": {
      "slope": 12.5,
      "intercept": 200.3
    }
  }
}
```

### 4. 用户行为分析接口

**请求：**
```http
GET http://localhost:8080/analysis/user-behavior
```

**预期响应：**
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "preference": [...],
    "activity": [...],
    "rating": [...],
    "comprehensive": [...],
    "userSegments": [
      {"level": "高活跃度", "count": 10},
      {"level": "中活跃度", "count": 15},
      {"level": "低活跃度", "count": 5}
    ],
    "totalUsers": 30,
    "avgPlantingCount": 8.5,
    "avgFeedbackCount": 3.2
  }
}
```

### 5. 管理员驾驶舱接口

**请求：**
```http
GET http://localhost:8080/analysis/admin/dashboard
```

**预期响应：**
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "metrics": {
      "total_users": 30,
      "total_farmlands": 66,
      "total_crops": 24,
      "total_plantings": 300,
      "total_feedbacks": 200,
      "avg_rating": 4.2,
      "avg_yield": 425.5
    },
    "recentActivities": [...],
    "growthRate": {
      "userGrowthRate": 5.5,
      "plantingGrowthRate": 8.2,
      "feedbackGrowthRate": 3.1
    }
  }
}
```

---

## 二、前端功能测试步骤

### 1. 访问高级数据分析页面（普通用户）

1. 登录系统（普通用户账号）
2. 点击左侧菜单 **"高级数据分析"**
3. 验证页面正常加载，显示 4 种分析类型选项

### 2. 测试耕地 - 作物交叉分析

1. 选择分析类型：**耕地 - 作物交叉分析**
2. 选择分析维度：
   - 按聚类 + 作物分组
   - 按土壤质地 + 作物分组
   - 按聚类统计产量和评分
3. 点击 **"开始分析"**
4. 验证：
   - 统计卡片正确显示（数据记录数、平均产量、平均评分）
   - 图表正常渲染（分组柱状图/热力图）
   - 表格数据显示完整

### 3. 测试时间趋势分析

1. 选择分析类型：**时间趋势分析**
2. 选择趋势类型：
   - 种植趋势
   - 产量趋势
   - 作物增长
   - 反馈趋势
3. 选择日期范围（默认最近一年）
4. 点击 **"开始分析"**
5. 验证：
   - 折线图/柱状图正常显示
   - 增长率计算正确
   - 趋势方向标识（UP/DOWN/STABLE）

### 4. 测试相关性分析

1. 选择分析类型：**相关性分析**
2. 选择因子组合：
   - 土壤肥力 vs 实际产量
   - 降水量 vs 作物评分
   - 日照时长 vs 经济效益
3. 点击 **"开始分析"**
4. 验证：
   - 散点图正常渲染
   - 相关系数显示（-1 到 1 之间）
   - 相关性强弱描述正确
   - 回归方程显示

### 5. 测试用户行为分析

1. 选择分析类型：**用户行为分析**
2. 点击 **"开始分析"**
3. 验证：
   - 用户种植偏好数据展示
   - 活跃度分布图表
   - 用户评分统计
   - 用户分群结果

### 6. 测试数据导出功能

1. 在任意分析结果页面
2. 点击 **"导出数据"** 按钮
3. 验证：
   - CSV 文件下载成功
   - 文件内容格式正确
   - 包含所有列数据

---

## 三、管理员后台测试

### 1. 访问管理员数据分析后台

1. 使用管理员账号登录
2. 点击左侧菜单 **"数据分析后台"**
3. 验证页面加载

### 2. 测试关键指标卡片

验证以下指标显示：
- 注册用户数
- 耕地数据量
- 作物种类数
- 种植记录数
- 用户反馈数
- 平均评分
- 平均产量
- 环比增长率

### 3. 测试最近活动时间线

验证：
- 显示最近 20 条活动
- 种植活动和反馈活动区分显示
- 时间戳格式正确
- 用户昵称和内容显示

### 4. 测试高级筛选器

1. 选择数据类型
2. 选择时间范围
3. 选择聚类标签
4. 点击 **"查询"**
5. 验证筛选结果（功能开发中提示）

### 5. 测试数据透视表

1. 切换视图：
   - 产量分析
   - 评分分析
   - 效益分析
2. 验证：
   - 表格数据正确更新
   - 排序功能正常
   - 单元格合并正确

---

## 四、性能测试

### 1. 响应时间测试

- 简单查询（单维度）：< 500ms
- 复杂查询（多维度关联）：< 2s
- 大数据量趋势分析：< 3s

### 2. 并发测试

- 同时 5 个用户执行不同分析
- 验证无卡顿、无错误

### 3. 内存泄漏测试

- 反复切换分析类型 10 次
- 验证图表正确销毁和重建
- 浏览器内存无明显增长

---

## 五、兼容性测试

### 1. 浏览器兼容

- Chrome 最新版 ✓
- Firefox 最新版 ✓
- Edge 最新版 ✓
- Safari 最新版 ✓

### 2. 分辨率兼容

- 1920x1080 (桌面) ✓
- 1366x768 (笔记本) ✓
- 768x1024 (平板) ✓

---

## 六、常见问题排查

### 问题 1：后端接口返回 404

**原因：** Controller 未正确注册或路径错误

**解决：**
1. 检查 AnalysisController 是否添加@RestController 注解
2. 检查@RequestMapping 路径是否正确
3. 重启 Spring Boot 应用

### 问题 2：前端图表不显示

**原因：** 数据格式错误或图表尺寸为 0

**解决：**
1. 检查 API 返回数据结构
2. 验证$refs.mainChart 元素存在
3. 调用 echarts.init() 前确保 DOM 已渲染

### 问题 3：SQL 查询结果为空

**原因：** 数据库无关联数据

**解决：**
1. 检查 farm_land、planting_record、crop 等表的关联关系
2. 确保有种植记录和反馈数据
3. 验证 cluster_label 字段有值

### 问题 4：跨域请求失败

**原因：** CORS 配置问题

**解决：**
1. 检查 application.yml 中的跨域配置
2. 确认 allowed-origins 包含前端地址
3. 重启后端服务

---

## 七、验收标准

✅ **功能完整性**
- [ ] 4 个核心分析场景全部可用
- [ ] 每个场景至少有一种可视化图表
- [ ] 数据导出功能正常
- [ ] 管理员后台功能完整

✅ **数据准确性**
- [ ] 统计数据与数据库一致
- [ ] 相关系数计算正确
- [ ] 增长率计算准确

✅ **用户体验**
- [ ] 页面加载流畅（< 3 秒）
- [ ] 交互响应及时
- [ ] 错误提示清晰
- [ ] 响应式布局适配移动端

✅ **代码质量**
- [ ] 后端代码通过编译
- [ ] 前端代码无明显 bug
- [ ] SQL 查询有适当索引
- [ ] 关键代码有注释

---

## 八、后续优化建议

1. **缓存优化**：对常用分析结果添加 Redis 缓存
2. **异步处理**：对耗时分析任务使用异步队列
3. **报表导出**：集成 PDF 导出功能（iText/JasperReports）
4. **实时监控**：使用 WebSocket 推送实时数据更新
5. **机器学习**：引入预测模型进行产量预测
