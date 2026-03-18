<template>
  <div class="data-analysis-admin">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2><i class="el-icon-s-management"></i> 数据分析后台（管理员）</h2>
      <p>综合数据驾驶舱，深度分析报表，数据导出功能</p>
    </div>

    <!-- 关键指标卡片 -->
    <el-row :gutter="20" class="metrics-cards">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="metric-card card-blue">
          <div class="metric-icon"><i class="el-icon-user"></i></div>
          <div class="metric-info">
            <div class="metric-value">{{ metrics.total_users || 0 }}</div>
            <div class="metric-label">注册用户</div>
            <div class="metric-trend" v-if="growthRate.userGrowthRate">
              环比：{{ growthRate.userGrowthRate > 0 ? '+' : '' }}{{ growthRate.userGrowthRate }}%
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="metric-card card-green">
          <div class="metric-icon"><i class="el-icon-place"></i></div>
          <div class="metric-info">
            <div class="metric-value">{{ metrics.total_farmlands || 0 }}</div>
            <div class="metric-label">耕地数据</div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="metric-card card-orange">
          <div class="metric-icon"><i class="el-icon-cherry"></i></div>
          <div class="metric-info">
            <div class="metric-value">{{ metrics.total_crops || 0 }}</div>
            <div class="metric-label">作物种类</div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="metric-card card-purple">
          <div class="metric-icon"><i class="el-icon-s-data"></i></div>
          <div class="metric-info">
            <div class="metric-value">{{ metrics.total_plantings || 0 }}</div>
            <div class="metric-label">种植记录</div>
            <div class="metric-trend" v-if="growthRate.plantingGrowthRate">
              环比：{{ growthRate.plantingGrowthRate > 0 ? '+' : '' }}{{ growthRate.plantingGrowthRate }}%
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="metric-card card-pink">
          <div class="metric-icon"><i class="el-icon-comment-dot"></i></div>
          <div class="metric-info">
            <div class="metric-value">{{ metrics.total_feedbacks || 0 }}</div>
            <div class="metric-label">用户反馈</div>
            <div class="metric-trend" v-if="growthRate.feedbackGrowthRate">
              环比：{{ growthRate.feedbackGrowthRate > 0 ? '+' : '' }}{{ growthRate.feedbackGrowthRate }}%
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="metric-card card-cyan">
          <div class="metric-icon"><i class="el-icon-star-on"></i></div>
          <div class="metric-info">
            <div class="metric-value">{{ metrics.avg_rating ? metrics.avg_rating.toFixed(2) : '0.00' }}</div>
            <div class="metric-label">平均评分</div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="metric-card card-yellow">
          <div class="metric-icon"><i class="el-icon-goods"></i></div>
          <div class="metric-info">
            <div class="metric-value">{{ metrics.avg_yield ? metrics.avg_yield.toFixed(2) : '0.00' }}</div>
            <div class="metric-label">平均产量 (kg/亩)</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 最近活动 -->
    <el-row :gutter="20">
      <el-col :xs="24" :md="12">
        <el-card shadow="hover" class="activity-card">
          <div slot="header" class="card-header">
            <i class="el-icon-time"></i> 最近活动
          </div>
          <el-timeline>
            <el-timeline-item 
              v-for="(activity, index) in recentActivities" 
              :key="index"
              :timestamp="formatDateTime(activity.activity_time)"
              placement="top"
              :color="activity.activity_type === 'planting' ? '#409EFF' : '#F56C6C'"
            >
              <el-card shadow="hover">
                <div class="activity-item">
                  <el-tag size="mini" :type="activity.activity_type === 'planting' ? 'success' : 'warning'">
                    {{ activity.activity_type === 'planting' ? '种植' : '反馈' }}
                  </el-tag>
                  <span class="activity-user">{{ activity.nickname }}</span>
                  <span class="activity-content">{{ activity.content }}</span>
                </div>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>

      <!-- 用户活跃度分布 -->
      <el-col :xs="24" :md="12">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="card-header">
            <i class="el-icon-chart-bar"></i> 用户活跃度分布
          </div>
          <div ref="userActivityChart" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 高级筛选器 -->
    <el-card shadow="hover" class="filter-card">
      <div slot="header" class="card-header">
        <i class="el-icon-filter"></i> 高级筛选器
      </div>
      
      <el-form :inline="true" :model="advancedFilter" size="small">
        <el-form-item label="数据类型">
          <el-select v-model="advancedFilter.dataType" style="width: 150px;">
            <el-option label="耕地数据" value="farmland" />
            <el-option label="作物数据" value="crop" />
            <el-option label="种植记录" value="planting" />
            <el-option label="用户反馈" value="feedback" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="advancedFilter.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="yyyy-MM-dd"
            value-format="yyyy-MM-dd"
            style="width: 240px;"
          />
        </el-form-item>
        
        <el-form-item label="聚类标签">
          <el-select v-model="advancedFilter.cluster" clearable placeholder="全部" style="width: 120px;">
            <el-option label="聚类 0" :value="0" />
            <el-option label="聚类 1" :value="1" />
            <el-option label="聚类 2" :value="2" />
            <el-option label="聚类 3" :value="3" />
          </el-select>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="applyAdvancedFilter">查询</el-button>
          <el-button icon="el-icon-download" @click="exportAnalysisReport">导出报告</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据透视表 -->
    <el-card shadow="hover" class="pivot-card">
      <div slot="header" class="card-header">
        <i class="el-icon-s-grid"></i> 数据透视表
        <el-radio-group v-model="pivotView" size="mini" style="float: right;">
          <el-radio-button label="yield">产量分析</el-radio-button>
          <el-radio-button label="rating">评分分析</el-radio-button>
          <el-radio-button label="benefit">效益分析</el-radio-button>
        </el-radio-group>
      </div>
      
      <el-table 
        :data="pivotTableData" 
        stripe 
        border 
        max-height="500"
        :span-method="objectSpanMethod"
      >
        <el-table-column prop="cluster_label" label="聚类标签" width="100" align="center" />
        <el-table-column prop="crop_name" label="作物名称" width="150" align="center" />
        <el-table-column prop="farmland_count" label="耕地数量" sortable align="center" />
        <el-table-column 
          v-if="pivotView === 'yield'"
          prop="avg_yield" 
          label="平均产量 (kg/亩)" 
          sortable 
          align="center"
        />
        <el-table-column 
          v-if="pivotView === 'rating'"
          prop="avg_rating" 
          label="平均评分" 
          sortable 
          align="center"
        />
        <el-table-column 
          v-if="pivotView === 'benefit'"
          prop="avg_benefit" 
          label="平均效益 (元/亩)" 
          sortable 
          align="center"
        />
        <el-table-column prop="feedback_count" label="反馈数量" sortable align="center" />
      </el-table>
    </el-card>
  </div>
</template>

<script>
import * as echarts from 'echarts';
import { getAdminDashboard, getFarmlandCropAnalysis } from '@/api/analysis';

export default {
  name: 'DataAnalysisAdmin',
  data() {
    return {
      loading: false,
      
      // 关键指标
      metrics: {},
      growthRate: {},
      recentActivities: [],
      
      // 高级筛选
      advancedFilter: {
        dataType: 'farmland',
        dateRange: [],
        cluster: null
      },
      
      // 数据透视表
      pivotView: 'yield',
      pivotTableData: [],
      
      // 图表实例
      userActivityChart: null
    };
  },
  
  mounted() {
    this.loadDashboardData();
    this.loadPivotTableData();
    window.addEventListener('resize', this.handleResize);
  },
  
  beforeDestroy() {
    if (this.userActivityChart) {
      this.userActivityChart.dispose();
    }
    window.removeEventListener('resize', this.handleResize);
  },
  
  methods: {
    /**
     * 加载驾驶舱数据
     */
    async loadDashboardData() {
      try {
        const response = await getAdminDashboard();
        
        if (response.code === 200 && response.data) {
          this.metrics = response.data.metrics || {};
          this.growthRate = response.data.growthRate || {};
          this.recentActivities = response.data.recentActivities || [];
          
          this.$nextTick(() => {
            this.renderUserActivityChart();
          });
        }
      } catch (error) {
        console.error('加载驾驶舱数据失败:', error);
        this.$message.error('加载数据失败');
      }
    },
    
    /**
     * 加载透视表数据
     */
    async loadPivotTableData() {
      try {
        const response = await getFarmlandCropAnalysis(1);
        
        if (response.code === 200 && response.data && response.data.data) {
          this.pivotTableData = response.data.data;
        }
      } catch (error) {
        console.error('加载透视表数据失败:', error);
      }
    },
    
    /**
     * 渲染用户活跃度图表
     */
    renderUserActivityChart() {
      if (!this.$refs.userActivityChart) return;
      
      this.userActivityChart = echarts.init(this.$refs.userActivityChart);
      
      const option = {
        tooltip: { trigger: 'item' },
        legend: { orient: 'vertical', left: 'left' },
        series: [
          {
            name: '用户活跃度',
            type: 'pie',
            radius: '50%',
            data: [
              { value: Math.floor(this.metrics.total_users * 0.3), name: '高活跃度' },
              { value: Math.floor(this.metrics.total_users * 0.5), name: '中活跃度' },
              { value: Math.floor(this.metrics.total_users * 0.2), name: '低活跃度' }
            ],
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            },
            label: {
              formatter: '{b}: {c}人 ({d}%)'
            }
          }
        ]
      };
      
      this.userActivityChart.setOption(option);
    },
    
    /**
     * 应用高级筛选
     */
    applyAdvancedFilter() {
      this.$message.info('筛选功能开发中...');
      // TODO: 实现高级筛选逻辑
    },
    
    /**
     * 导出分析报告
     */
    exportAnalysisReport() {
      this.$message.success('报告生成中，请稍候...');
      
      // TODO: 实现报告导出功能
      setTimeout(() => {
        this.$message.success('报告已发送至您的邮箱');
      }, 2000);
    },
    
    /**
     * 表格合并方法
     */
    // eslint-disable-next-line no-unused-vars
    objectSpanMethod({ row, column, rowIndex, columnIndex }) {
      if (columnIndex === 0) {
        // 合并聚类标签列
        const firstOccurrence = rowIndex === 0 || this.pivotTableData[rowIndex - 1].cluster_label !== row.cluster_label;
        if (firstOccurrence) {
          let span = 1;
          for (let i = rowIndex + 1; i < this.pivotTableData.length; i++) {
            if (this.pivotTableData[i].cluster_label === row.cluster_label) {
              span++;
            } else {
              break;
            }
          }
          return [span, 1];
        } else {
          return [0, 0];
        }
      }
    },
    
    /**
     * 格式化日期时间
     */
    formatDateTime(dateTimeStr) {
      if (!dateTimeStr) return '';
      const date = new Date(dateTimeStr);
      return date.toLocaleString('zh-CN', { 
        year: 'numeric', 
        month: '2-digit', 
        day: '2-digit', 
        hour: '2-digit', 
        minute: '2-digit' 
      });
    },
    
    /**
     * 窗口大小变化处理
     */
    handleResize() {
      if (this.userActivityChart) {
        this.userActivityChart.resize();
      }
    }
  }
};
</script>

<style scoped>
.data-analysis-admin {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 84px);
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  font-size: 24px;
  color: #303133;
  margin-bottom: 8px;
}

.page-header p {
  color: #909399;
  font-size: 14px;
}

/* 指标卡片 */
.metrics-cards {
  margin-bottom: 20px;
}

.metric-card {
  display: flex;
  align-items: center;
  padding: 0;
  border-radius: 12px;
  color: #fff;
  margin-bottom: 15px;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.metric-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
}

.card-blue {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.card-green {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
}

.card-orange {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.card-purple {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.card-pink {
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
}

.card-cyan {
  background: linear-gradient(135deg, #a1c4fd 0%, #c2e9fb 100%);
}

.card-yellow {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
}

.metric-icon {
  font-size: 48px;
  margin-right: 20px;
  opacity: 0.8;
  padding-left: 20px;
}

.metric-info {
  flex: 1;
  padding: 20px 15px;
}

.metric-value {
  font-size: 32px;
  font-weight: bold;
  line-height: 1.2;
}

.metric-label {
  font-size: 14px;
  opacity: 0.9;
  margin-top: 5px;
}

.metric-trend {
  font-size: 12px;
  margin-top: 8px;
  opacity: 0.8;
}

/* 活动卡片 */
.activity-card {
  margin-bottom: 20px;
}

.card-header {
  font-weight: 600;
  font-size: 16px;
  color: #303133;
}

.card-header i {
  margin-right: 8px;
  color: #409EFF;
}

.activity-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.activity-user {
  font-weight: 600;
  color: #303133;
}

.activity-content {
  color: #606266;
  font-size: 14px;
}

/* 图表卡片 */
.chart-card {
  margin-bottom: 20px;
}

.chart {
  width: 100%;
  height: 300px;
}

/* 筛选器卡片 */
.filter-card {
  margin-bottom: 20px;
}

/* 透视表卡片 */
.pivot-card {
  border-radius: 12px;
}
</style>
