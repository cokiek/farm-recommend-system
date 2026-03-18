<template>
  <div class="advanced-analysis-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2><i class="el-icon-data-analysis"></i> 高级数据分析</h2>
      <p>多维度交叉分析，支持耕地 - 作物、时间趋势、相关性、用户行为等多种分析场景</p>
    </div>

    <!-- 分析类型选择器 -->
    <el-card class="filter-card" shadow="hover">
      <div slot="header" class="card-header">
        <i class="el-icon-s-operation"></i> 分析配置
      </div>
      
      <el-form :inline="true" :model="analysisForm" size="small">
        <el-form-item label="分析类型">
          <el-select v-model="analysisType" @change="handleAnalysisTypeChange" style="width: 200px;">
            <el-option label="耕地 - 作物交叉分析" value="farmland-crop" />
            <el-option label="时间趋势分析" value="trend" />
            <el-option label="相关性分析" value="correlation" />
            <el-option label="用户行为分析" value="user-behavior" />
          </el-select>
        </el-form-item>
        
        <!-- 耕地 - 作物分析维度 -->
        <el-form-item v-if="analysisType === 'farmland-crop'" label="分析维度">
          <el-select v-model="farmlandCropDimension" style="width: 180px;">
            <el-option label="按聚类 + 作物分组" value="1" />
            <el-option label="按土壤质地 + 作物分组" value="2" />
            <el-option label="按聚类统计产量和评分" value="3" />
          </el-select>
        </el-form-item>
        
        <!-- 时间趋势分析选项 -->
        <template v-if="analysisType === 'trend'">
          <el-form-item label="趋势类型">
            <el-select v-model="trendType" style="width: 150px;">
              <el-option label="种植趋势" value="planting" />
              <el-option label="产量趋势" value="yield" />
              <el-option label="作物增长" value="crop" />
              <el-option label="反馈趋势" value="feedback" />
            </el-select>
          </el-form-item>
          <el-form-item label="开始日期">
            <el-date-picker 
              v-model="dateRange.start" 
              type="date" 
              format="yyyy-MM-dd"
              value-format="yyyy-MM-dd"
              placeholder="选择开始日期"
              style="width: 160px;"
            />
          </el-form-item>
          <el-form-item label="结束日期">
            <el-date-picker 
              v-model="dateRange.end" 
              type="date" 
              format="yyyy-MM-dd"
              value-format="yyyy-MM-dd"
              placeholder="选择结束日期"
              style="width: 160px;"
            />
          </el-form-item>
        </template>
        
        <!-- 相关性分析选项 -->
        <template v-if="analysisType === 'correlation'">
          <el-form-item label="因子 1">
            <el-select v-model="correlationFactor1" style="width: 120px;">
              <el-option label="土壤肥力" value="fertility" />
              <el-option label="降水量" value="rainfall" />
              <el-option label="日照时长" value="sunshine" />
              <el-option label="土壤 pH 值" value="ph" />
            </el-select>
          </el-form-item>
          <el-form-item label="因子 2">
            <el-select v-model="correlationFactor2" style="width: 120px;">
              <el-option label="实际产量" value="yield" />
              <el-option label="作物评分" value="rating" />
              <el-option label="经济效益" value="benefit" />
            </el-select>
          </el-form-item>
        </template>
        
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" :loading="loading" @click="runAnalysis">
            {{ loading ? '分析中...' : '开始分析' }}
          </el-button>
          <el-button icon="el-icon-refresh" @click="resetAnalysis">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计卡片区域 -->
    <el-row :gutter="20" class="stat-cards" v-if="analysisResult && analysisResult.summary">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card card-blue">
          <div class="stat-info">
            <div class="stat-value">{{ analysisResult.summary.totalRecords || 0 }}</div>
            <div class="stat-label">数据记录数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6" v-if="analysisResult.summary.avgYield">
        <el-card shadow="hover" class="stat-card card-green">
          <div class="stat-info">
            <div class="stat-value">{{ analysisResult.summary.avgYield }}</div>
            <div class="stat-label">平均产量 (kg/亩)</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6" v-if="analysisResult.summary.avgRating">
        <el-card shadow="hover" class="stat-card card-orange">
          <div class="stat-info">
            <div class="stat-value">{{ analysisResult.summary.avgRating }}</div>
            <div class="stat-label">平均评分</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6" v-if="analysisResult.growthRate !== undefined">
        <el-card shadow="hover" class="stat-card card-purple">
          <div class="stat-info">
            <div class="stat-value" :class="{ 'text-up': analysisResult.growthRate > 0, 'text-down': analysisResult.growthRate < 0 }">
              {{ analysisResult.growthRate > 0 ? '+' : '' }}{{ analysisResult.growthRate.toFixed(2) }}%
            </div>
            <div class="stat-label">增长率</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表展示区域 -->
    <el-row :gutter="20" v-if="chartData.length > 0">
      <el-col :xs="24" :md="12">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="chart-header">
            <span><i class="el-icon-data-line"></i> {{ chartTitle }}</span>
          </div>
          <div ref="mainChart" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12" v-if="showSecondChart">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="chart-header">
            <span><i class="el-icon-pie-chart"></i> {{ secondChartTitle }}</span>
          </div>
          <div ref="secondaryChart" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 相关性分析特殊展示 -->
    <el-row :gutter="20" v-if="analysisType === 'correlation' && correlationInfo">
      <el-col :span="24">
        <el-card shadow="hover" class="info-card">
          <div class="correlation-info">
            <h4><i class="el-icon-info"></i> 相关性分析结果</h4>
            <div class="info-content">
              <span class="info-item"><strong>相关系数:</strong> {{ correlationInfo.correlation }}</span>
              <span class="info-item"><strong>相关性:</strong> {{ correlationInfo.strength }}</span>
              <span class="info-item" v-if="correlationInfo.regression">
                <strong>回归方程:</strong> y = {{ correlationInfo.regression.slope }}x + {{ correlationInfo.regression.intercept }}
              </span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 数据表格 -->
    <el-card shadow="hover" class="table-card" v-if="tableData.length > 0">
      <div slot="header" class="card-header">
        <i class="el-icon-s-grid"></i> 详细数据
        <el-button size="mini" type="success" icon="el-icon-download" @click="exportTableData" style="float: right;">
          导出数据
        </el-button>
      </div>
      
      <el-table 
        :data="tableData" 
        stripe 
        border 
        max-height="500"
        :default-sort="{prop: 'count', order: 'descending'}"
      >
        <el-table-column 
          v-for="column in tableColumns" 
          :key="column.prop"
          :prop="column.prop"
          :label="column.label"
          :sortable="column.sortable"
          :align="column.align || 'center'"
        />
      </el-table>
    </el-card>

    <!-- 空状态提示 -->
    <el-empty 
      v-if="!loading && (!analysisResult || analysisResult.empty)" 
      :description="emptyDescription"
      :image-size="200"
    >
      <el-button type="primary" @click="runAnalysis">开始分析</el-button>
    </el-empty>
  </div>
</template>

<script>
import * as echarts from 'echarts';
import { 
  getFarmlandCropAnalysis, 
  getTrendAnalysis, 
  getCorrelationAnalysis,
  getUserBehaviorAnalysis 
} from '@/api/analysis';

export default {
  name: 'AdvancedAnalysis',
  data() {
    return {
      loading: false,
      analysisForm: {},
      analysisType: 'farmland-crop',
      
      // 耕地 - 作物分析配置
      farmlandCropDimension: '1',
      
      // 时间趋势分析配置
      trendType: 'planting',
      dateRange: {
        start: new Date(new Date().setFullYear(new Date().getFullYear() - 1)).toISOString().split('T')[0],
        end: new Date().toISOString().split('T')[0]
      },
      
      // 相关性分析配置
      correlationFactor1: 'fertility',
      correlationFactor2: 'yield',
      
      // 分析结果
      analysisResult: null,
      chartData: [],
      tableData: [],
      tableColumns: [],
      
      // 图表实例
      mainChart: null,
      secondaryChart: null,
      
      // 相关性信息
      correlationInfo: null
    };
  },
  
  computed: {
    emptyDescription() {
      if (this.analysisResult?.error) {
        return this.analysisResult.error;
      }
      return '暂无数据，请尝试其他分析类型';
    },
    
    chartTitle() {
      if (!this.analysisResult) return '分析图表';
      return this.analysisResult.title || '分析图表';
    },
    
    showSecondChart() {
      return this.analysisType === 'farmland-crop' && this.farmlandCropDimension === '3';
    },
    
    secondChartTitle() {
      return '评分对比';
    }
  },
  
  mounted() {
    // 页面加载时自动执行一次分析，显示加载状态
    this.$nextTick(() => {
      this.runAnalysis();
    });
    window.addEventListener('resize', this.handleResize);
  },
  
  beforeDestroy() {
    this.disposeCharts();
    window.removeEventListener('resize', this.handleResize);
  },
  
  methods: {
    /**
     * 处理分析类型切换
     */
    handleAnalysisTypeChange() {
      this.analysisResult = null;
      this.chartData = [];
      this.tableData = [];
      this.correlationInfo = null;
    },
    
    /**
     * 执行分析
     */
    async runAnalysis() {
      this.loading = true;
      this.analysisResult = null;
      this.chartData = [];
      this.tableData = [];
      
      try {
        let response;
        
        switch (this.analysisType) {
          case 'farmland-crop':
            response = await getFarmlandCropAnalysis(parseInt(this.farmlandCropDimension));
            break;
          case 'trend':
            response = await getTrendAnalysis(
              this.trendType, 
              this.dateRange.start, 
              this.dateRange.end
            );
            break;
          case 'correlation':
            response = await getCorrelationAnalysis(
              this.correlationFactor1, 
              this.correlationFactor2
            );
            break;
          case 'user-behavior':
            response = await getUserBehaviorAnalysis();
            break;
          default:
            response = await getFarmlandCropAnalysis(1);
        }
        
        // 打印响应以便调试
        console.log('分析响应:', response);

        // axios 响应的结构是 response.data 才是后端的 Result 对象
        const result = response.data;
        
        if (result.code === 200 && result.data) {
          // 检查是否返回了错误信息
          if (result.data.error) {
            this.$message.warning(result.data.error);
            this.analysisResult = { empty: true, error: result.data.error };
            return;
          }
          
          // 如果数据为空
          if (!result.data.data || result.data.data.length === 0) {
            this.$message.info('暂无数据，请尝试其他分析条件');
            this.analysisResult = { empty: true, error: '暂无数据' };
            return;
          }
          
          this.analysisResult = result.data;
          this.processAnalysisResult(result.data);
        } else {
          // 如果返回码不是200，显示错误信息
          const errorMsg = result.msg || '分析失败';
          this.$message.error(errorMsg);
          this.analysisResult = { empty: true, error: errorMsg };
        }
      } catch (error) {
        console.error('分析错误:', error);
        // 如果是网络错误，给出更友好的提示
        if (error.code === 'ECONNABORTED' || error.message.includes('timeout')) {
          this.$message.error('请求超时，请稍后重试');
        } else if (error.response) {
          this.$message.error('服务器错误: ' + (error.response.data?.message || error.response.statusText));
        } else {
          this.$message.error('分析请求失败，请检查网络连接或稍后重试');
        }
        this.analysisResult = { empty: true, error: '请求失败' };
      } finally {
        this.loading = false;
      }
    },
    
    /**
     * 处理分析结果
     */
    processAnalysisResult(data) {
      // 如果是用户行为分析，特殊处理
      if (this.analysisType === 'user-behavior') {
        this.processUserBehaviorData(data);
        return;
      }
      
      const chartType = data.chartType;
      const rawData = data.data;
      
      // 准备图表数据
      this.prepareChartData(chartType, rawData);
      
      // 准备表格数据
      this.prepareTableData(rawData);
      
      // 如果是相关性分析，提取相关信息
      if (this.analysisType === 'correlation') {
        this.correlationInfo = {
          correlation: data.correlation,
          strength: data.correlationStrength,
          regression: data.regression
        };
      }
      
      // 延迟渲染图表
      this.$nextTick(() => {
        this.renderCharts();
      });
    },
    
    /**
     * 处理用户行为分析数据
     */
    processUserBehaviorData(data) {
      // 使用用户活跃度分布作为图表数据
      const activityData = data.activity || [];
      const preferenceData = data.preference || [];
      
      // 设置图表数据
      this.chartData = activityData.map(item => ({
        nickname: item.nickname,
        plantingCount: item.planting_count || 0,
        feedbackCount: item.feedback_count || 0,
        favoriteCount: item.favorite_count || 0
      }));
      
      // 设置表格数据
      this.tableData = preferenceData;
      
      // 设置表格列
      this.tableColumns = [
        { prop: 'user_id', label: '用户ID', sortable: true, align: 'center' },
        { prop: 'nickname', label: '昵称', sortable: true, align: 'center' },
        { prop: 'crop_name', label: '作物名称', sortable: true, align: 'center' },
        { prop: 'plant_count', label: '种植次数', sortable: true, align: 'center' }
      ];
      
      // 延迟渲染图表
      this.$nextTick(() => {
        this.renderCharts();
      });
    },
    
    /**
     * 准备图表数据
     */
    prepareChartData(chartType, rawData) {
      this.chartData = [];
      
      switch (chartType) {
        case 'grouped-bar':
          this.prepareGroupedBarData(rawData);
          break;
        case 'heatmap':
          this.prepareHeatmapData(rawData);
          break;
        case 'line':
        case 'line-bar':
          this.prepareLineData(rawData);
          break;
        case 'scatter':
          this.prepareScatterData(rawData);
          break;
        default:
          this.chartData = rawData;
      }
    },
    
    /**
     * 准备分组柱状图数据
     */
    prepareGroupedBarData(data) {
      // 按聚类分组
      const clusterMap = {};
      data.forEach(item => {
        const cluster = item.cluster_label || 0;
        if (!clusterMap[cluster]) {
          clusterMap[cluster] = [];
        }
        clusterMap[cluster].push({
          cropName: item.crop_name,
          avgYield: item.avg_yield,
          avgBenefit: item.avg_benefit,
          avgRating: item.avg_rating
        });
      });
      
      this.chartData = Object.entries(clusterMap).map(([cluster, items]) => ({
        cluster,
        items
      }));
    },
    
    /**
     * 准备折线图数据
     */
    prepareLineData(data) {
      this.chartData = data.map(item => ({
        period: item.period,
        count: item.count,
        avgYield: item.avg_yield,
        avgRating: item.avg_rating
      }));
    },
    
    /**
     * 准备散点图数据
     */
    prepareScatterData(data) {
      this.chartData = data.map(item => ({
        xValue: item.x_value,
        yValue: item.y_value,
        landCode: item.land_code,
        cropName: item.crop_name
      }));
    },
    
    /**
     * 准备热力图数据
     */
    prepareHeatmapData(data) {
      this.chartData = data;
    },
    
    /**
     * 准备表格数据
     */
    prepareTableData(rawData) {
      if (!rawData || rawData.length === 0) {
        this.tableData = [];
        this.tableColumns = [];
        return;
      }
      
      this.tableData = rawData;
      
      // 根据数据类型生成列配置
      const firstItem = rawData[0];
      this.tableColumns = [];
      
      if (firstItem.cluster_label !== undefined) {
        this.tableColumns.push({ prop: 'cluster_label', label: '聚类标签', sortable: true });
      }
      if (firstItem.crop_name) {
        this.tableColumns.push({ prop: 'crop_name', label: '作物名称', sortable: true });
      }
      if (firstItem.farmland_count !== undefined) {
        this.tableColumns.push({ prop: 'farmland_count', label: '耕地数量', sortable: true });
      }
      if (firstItem.avg_yield !== undefined) {
        this.tableColumns.push({ prop: 'avg_yield', label: '平均产量', sortable: true });
      }
      if (firstItem.avg_benefit !== undefined) {
        this.tableColumns.push({ prop: 'avg_benefit', label: '平均效益', sortable: true });
      }
      if (firstItem.avg_rating !== undefined) {
        this.tableColumns.push({ prop: 'avg_rating', label: '平均评分', sortable: true });
      }
      if (firstItem.period) {
        this.tableColumns.push({ prop: 'period', label: '时期', sortable: true });
      }
      if (firstItem.count !== undefined) {
        this.tableColumns.push({ prop: 'count', label: '数量', sortable: true });
      }
      if (firstItem.x_value !== undefined) {
        this.tableColumns.push({ prop: 'x_value', label: 'X 值', sortable: true });
      }
      if (firstItem.y_value !== undefined) {
        this.tableColumns.push({ prop: 'y_value', label: 'Y 值', sortable: true });
      }
    },
    
    /**
     * 渲染图表
     */
    renderCharts() {
      this.disposeCharts();
      
      // 主图表
      if (this.$refs.mainChart) {
        this.mainChart = echarts.init(this.$refs.mainChart);
        this.renderMainChart();
      }
      
      // 第二个图表（如果需要）
      if (this.showSecondChart && this.$refs.secondaryChart) {
        this.secondaryChart = echarts.init(this.$refs.secondaryChart);
        this.renderSecondaryChart();
      }
    },
    
    /**
     * 渲染主图表
     */
    renderMainChart() {
      // 如果是用户行为分析，使用特殊渲染
      if (this.analysisType === 'user-behavior') {
        this.renderUserBehaviorChart();
        return;
      }
      
      if (!this.mainChart || this.chartData.length === 0) return;
      
      let option;
      
      switch (this.analysisResult.chartType) {
        case 'grouped-bar':
          option = this.getGroupedBarOption();
          break;
        case 'line':
        case 'line-bar':
          option = this.getLineOption();
          break;
        case 'scatter':
          option = this.getScatterOption();
          break;
        case 'heatmap':
          option = this.getHeatmapOption();
          break;
        default:
          option = this.getDefaultOption();
      }
      
      if (option) {
        this.mainChart.setOption(option);
      }
    },
    
    /**
     * 渲染用户行为分析图表
     */
    renderUserBehaviorChart() {
      if (!this.mainChart || this.chartData.length === 0) return;
      
      const option = {
        title: { text: '用户活跃度分布', left: 'center' },
        tooltip: { trigger: 'axis' },
        legend: { data: ['种植次数', '反馈次数', '收藏次数'], top: 30 },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: {
          type: 'category',
          data: this.chartData.map(d => d.nickname),
          axisLabel: { fontWeight: 'bold', rotate: 45 }
        },
        yAxis: {
          type: 'value',
          name: '次数',
          axisLabel: { fontWeight: 'bold' }
        },
        series: [
          {
            name: '种植次数',
            type: 'bar',
            data: this.chartData.map(d => d.plantingCount),
            itemStyle: { color: '#5470c6' }
          },
          {
            name: '反馈次数',
            type: 'bar',
            data: this.chartData.map(d => d.feedbackCount),
            itemStyle: { color: '#91cc75' }
          },
          {
            name: '收藏次数',
            type: 'bar',
            data: this.chartData.map(d => d.favoriteCount),
            itemStyle: { color: '#fac858' }
          }
        ]
      };
      
      this.mainChart.setOption(option);
    },
    
    /**
     * 渲染第二个图表
     */
    renderSecondaryChart() {
      if (!this.secondaryChart || this.chartData.length === 0) return;
      
      const option = {
        title: { text: '各聚类平均评分对比', left: 'center' },
        tooltip: { trigger: 'axis' },
        xAxis: {
          type: 'category',
          data: this.chartData.map(d => `聚类${d.cluster}`)
        },
        yAxis: {
          type: 'value',
          name: '平均评分',
          min: 0,
          max: 5
        },
        series: [{
          type: 'bar',
          data: this.chartData.map(d => d.items.reduce((sum, i) => sum + (i.avgRating || 0), 0) / d.items.length),
          itemStyle: {
            color: '#ee6666'
          }
        }]
      };
      
      this.secondaryChart.setOption(option);
    },
    
    /**
     * 分组柱状图配置
     */
    getGroupedBarOption() {
      const clusters = this.chartData.map(d => `聚类${d.cluster}`);
      const crops = [...new Set(this.chartData.flatMap(d => d.items.map(i => i.cropName)))];
      
      const series = crops.map(crop => ({
        name: crop,
        type: 'bar',
        data: this.chartData.map(d => {
          const item = d.items.find(i => i.cropName === crop);
          return item ? (item.avgYield || 0) : 0;
        })
      }));
      
      return {
        title: { text: this.chartTitle, left: 'center' },
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        legend: { data: crops, top: 30 },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: {
          type: 'category',
          data: clusters,
          axisLabel: { fontWeight: 'bold' }
        },
        yAxis: {
          type: 'value',
          name: '平均产量 (kg/亩)',
          axisLabel: { fontWeight: 'bold' }
        },
        series: series
      };
    },
    
    /**
     * 折线图配置
     */
    getLineOption() {
      return {
        title: { text: this.chartTitle, left: 'center' },
        tooltip: { trigger: 'axis' },
        legend: { data: ['数量', '平均值'], top: 30 },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: {
          type: 'category',
          data: this.chartData.map(d => d.period),
          boundaryGap: false,
          axisLabel: { fontWeight: 'bold' }
        },
        yAxis: [
          {
            type: 'value',
            name: '数量',
            position: 'left',
            axisLabel: { fontWeight: 'bold' }
          },
          {
            type: 'value',
            name: '平均值',
            position: 'right',
            axisLabel: { fontWeight: 'bold' }
          }
        ],
        series: [
          {
            name: '数量',
            type: 'bar',
            data: this.chartData.map(d => d.count),
            itemStyle: { color: '#5470c6' }
          },
          {
            name: '平均值',
            type: 'line',
            yAxisIndex: 1,
            data: this.chartData.map(d => d.avgYield || d.avgRating || 0),
            itemStyle: { color: '#91cc75' },
            smooth: true
          }
        ]
      };
    },
    
    /**
     * 散点图配置
     */
    getScatterOption() {
      const factor1Name = this.getFactorName(this.correlationFactor1);
      const factor2Name = this.getFactorName(this.correlationFactor2);
      
      return {
        title: { 
          text: this.chartTitle, 
          left: 'center',
          subtitle: `相关系数：${this.correlationInfo?.correlation || 0} (${this.correlationInfo?.strength || ''})`
        },
        tooltip: {
          formatter: params => {
            return `${factor1Name}: ${params.data.xValue}<br/>
                    ${factor2Name}: ${params.data.yValue}<br/>
                    ${params.data.cropName || ''}`;
          }
        },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: {
          name: factor1Name,
          nameLocation: 'middle',
          nameGap: 30,
          splitLine: { show: true, lineStyle: { type: 'dashed' } }
        },
        yAxis: {
          name: factor2Name,
          nameLocation: 'middle',
          nameGap: 40,
          splitLine: { show: true, lineStyle: { type: 'dashed' } }
        },
        series: [{
          type: 'scatter',
          data: this.chartData,
          symbolSize: 12,
          itemStyle: {
            color: '#5470c6',
            shadowBlur: 10,
            shadowColor: 'rgba(0,0,0,0.3)'
          }
        }]
      };
    },
    
    /**
     * 热力图配置
     */
    getHeatmapOption() {
      // 从原始数据中提取土壤质地和作物的矩阵
      const soilCrops = {};
      const crops = new Set();
      const soils = new Set();
      
      this.chartData.forEach(item => {
        if (item.soil_texture && item.crop_name) {
          soils.add(item.soil_texture);
          crops.add(item.crop_name);
          if (!soilCrops[item.soil_texture]) {
            soilCrops[item.soil_texture] = {};
          }
          soilCrops[item.soil_texture][item.crop_name] = item.avg_yield || 0;
        }
      });
      
      const soilList = Array.from(soils);
      const cropList = Array.from(crops);
      
      const data = [];
      soilList.forEach((soil, i) => {
        cropList.forEach((crop, j) => {
          data.push([j, i, soilCrops[soil]?.[crop] || 0]);
        });
      });
      
      return {
        title: { text: this.chartTitle, left: 'center' },
        tooltip: { 
          position: 'top',
          formatter: params => {
            return `${soilList[params.data[1]]} - ${cropList[params.data[0]]}<br/>平均产量: ${params.data[2]} kg/亩`;
          }
        },
        grid: { left: '15%', right: '10%', bottom: '15%', containLabel: true },
        xAxis: {
          type: 'category',
          data: cropList,
          splitArea: { show: true },
          axisLabel: { rotate: 45 }
        },
        yAxis: {
          type: 'category',
          data: soilList,
          splitArea: { show: true }
        },
        visualMap: {
          min: 0,
          max: Math.max(...data.map(d => d[2]), 1000),
          calculable: true,
          orient: 'horizontal',
          left: 'center',
          bottom: '0%',
          inRange: {
            color: ['#f0f9ff', '#a6d9ef', '#5cadad', '#2e5eac']
          }
        },
        series: [{
          type: 'heatmap',
          data: data,
          label: { show: true },
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          }
        }]
      };
    },
    
    /**
     * 默认图表配置
     */
    getDefaultOption() {
      return {
        title: { text: this.chartTitle, left: 'center' },
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category' },
        yAxis: { type: 'value' },
        series: [{ type: 'bar' }]
      };
    },
    
    /**
     * 获取因子中文名称
     */
    getFactorName(factor) {
      const names = {
        fertility: '土壤肥力',
        rainfall: '降水量',
        sunshine: '日照时长',
        ph: '土壤 pH 值',
        yield: '实际产量',
        rating: '作物评分',
        benefit: '经济效益'
      };
      return names[factor] || factor;
    },
    
    /**
     * 重置分析
     */
    resetAnalysis() {
      this.analysisType = 'farmland-crop';
      this.farmlandCropDimension = '1';
      this.trendType = 'planting';
      this.correlationFactor1 = 'fertility';
      this.correlationFactor2 = 'yield';
      this.analysisResult = null;
      this.chartData = [];
      this.tableData = [];
      this.correlationInfo = null;
    },
    
    /**
     * 导出表格数据
     */
    exportTableData() {
      if (this.tableData.length === 0) {
        this.$message.warning('暂无数据可导出');
        return;
      }
      
      // 简单实现 CSV 导出
      const headers = this.tableColumns.map(col => col.label).join(',');
      const rows = this.tableData.map(row => 
        this.tableColumns.map(col => row[col.prop] || '').join(',')
      ).join('\n');
      
      const csvContent = '\uFEFF' + headers + '\n' + rows;
      const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
      const link = document.createElement('a');
      link.href = URL.createObjectURL(blob);
      link.download = `analysis_${this.analysisType}_${new Date().getTime()}.csv`;
      link.click();
      
      this.$message.success('导出成功');
    },
    
    /**
     * 窗口大小变化时重新渲染图表
     */
    handleResize() {
      this.disposeCharts();
      this.$nextTick(() => {
        this.renderCharts();
      });
    },
    
    /**
     * 销毁图表实例
     */
    disposeCharts() {
      if (this.mainChart) {
        this.mainChart.dispose();
        this.mainChart = null;
      }
      if (this.secondaryChart) {
        this.secondaryChart.dispose();
        this.secondaryChart = null;
      }
    }
  }
};
</script>

<style scoped>
.advanced-analysis-container {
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

.filter-card {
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

/* 统计卡片 */
.stat-cards {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 12px;
  color: #fff;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.stat-card:hover {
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

.stat-info {
  padding: 20px;
  text-align: center;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  line-height: 1.2;
}

.stat-label {
  font-size: 14px;
  opacity: 0.9;
  margin-top: 5px;
}

.text-up {
  color: #67c23a;
}

.text-down {
  color: #f56c6c;
}

/* 图表卡片 */
.chart-card {
  border-radius: 12px;
  margin-bottom: 20px;
}

.chart-header {
  font-weight: 600;
  font-size: 16px;
  color: #303133;
}

.chart-header i {
  margin-right: 8px;
  color: #409EFF;
}

.chart {
  width: 100%;
  height: 350px;
}

/* 信息卡片 */
.info-card {
  margin-bottom: 20px;
}

.correlation-info {
  padding: 10px;
}

.correlation-info h4 {
  margin-bottom: 15px;
  color: #303133;
}

.correlation-info h4 i {
  margin-right: 8px;
  color: #E6A23C;
}

.info-content {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

.info-item {
  padding: 10px 15px;
  background-color: #f5f7fa;
  border-radius: 6px;
  font-size: 14px;
}

.info-item strong {
  color: #409EFF;
  margin-right: 5px;
}

/* 表格卡片 */
.table-card {
  border-radius: 12px;
}
</style>
