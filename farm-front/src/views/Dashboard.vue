<template>
  <div class="dashboard-container">
    <!-- 离线数据提示 -->
    <el-alert
      v-if="usingMockData"
      title="当前使用离线样本数据展示（数据来源于真实数据集）"
      type="warning"
      description="后端服务未连接，显示的是来自耕地质量调查评价数据集的样本数据。请确保后端服务已启动。"
      show-icon
      closable
      style="margin-bottom: 20px;"
    ></el-alert>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card card-blue">
          <div class="stat-icon"><i class="el-icon-place"></i></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.farmLandCount }}</div>
            <div class="stat-label">耕地总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card card-green">
          <div class="stat-icon"><i class="el-icon-cherry"></i></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.cropCount }}</div>
            <div class="stat-label">作物种类</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card card-orange">
          <div class="stat-icon"><i class="el-icon-data-line"></i></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.avgFertility }}</div>
            <div class="stat-label">平均土壤肥力</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card card-purple">
          <div class="stat-icon"><i class="el-icon-s-data"></i></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.clusterCount }}</div>
            <div class="stat-label">聚类分组</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20">
      <el-col :xs="24" :md="12">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="chart-header">
            <span><i class="el-icon-data-analysis"></i> 土壤特征聚类散点图</span>
          </div>
          <div ref="scatterChart" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="chart-header">
            <span><i class="el-icon-pie-chart"></i> 耕地聚类分布</span>
          </div>
          <div ref="pieChart" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :xs="24" :md="12">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="chart-header">
            <span><i class="el-icon-histogram"></i> 土壤肥力分布</span>
          </div>
          <div ref="barChart" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="chart-header">
            <span><i class="el-icon-money"></i> 作物经济效益对比</span>
          </div>
          <div ref="cropBarChart" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 新增：降水量与日照时长关系图 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :xs="24" :md="12">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="chart-header">
            <span><i class="el-icon-heavy-rain"></i> 降水量分布</span>
          </div>
          <div ref="rainfallChart" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="chart-header">
            <span><i class="el-icon-sunny"></i> 日照时长分布</span>
          </div>
          <div ref="sunshineChart" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import * as echarts from "echarts";
import { mockFarmLandList, mockCropList, mockStatistics } from "@/utils/mockData";

export default {
  name: "DataDashboard",
  data() {
    return {
      usingMockData: false,
      stats: {
        farmLandCount: 0,
        cropCount: 0,
        avgFertility: 0,
        clusterCount: 4
      },
      farmLandList: [],
      cropList: [],
      charts: []
    };
  },
  mounted() {
    this.fetchData();
    window.addEventListener("resize", this.handleResize);
  },
  beforeDestroy() {
    window.removeEventListener("resize", this.handleResize);
    this.charts.forEach(chart => chart.dispose());
  },
  methods: {
    async fetchData() {
      try {
        const [farmRes, cropRes] = await Promise.all([
          this.$axios.get("/farmLand/list"),
          this.$axios.get("/crop/list")
        ]);

        if (farmRes.data.code === 200 && farmRes.data.data && farmRes.data.data.length > 0) {
          this.farmLandList = farmRes.data.data;
          this.stats.farmLandCount = this.farmLandList.length;
          
          // 计算平均肥力
          const totalFertility = this.farmLandList.reduce((sum, item) => sum + (item.soilFertility || 0), 0);
          this.stats.avgFertility = (totalFertility / this.farmLandList.length).toFixed(2);
          
          // 计算聚类数量
          const clusterLabels = new Set(this.farmLandList.map(item => item.clusterLabel).filter(label => label !== null));
          this.stats.clusterCount = clusterLabels.size || 2;
        } else {
          this.loadMockFarmData();
        }

        if (cropRes.data.code === 200 && cropRes.data.data && cropRes.data.data.length > 0) {
          this.cropList = cropRes.data.data;
          this.stats.cropCount = this.cropList.length;
        } else {
          this.loadMockCropData();
        }

        this.$nextTick(() => {
          this.initCharts();
        });
      } catch (error) {
        console.error("后端连接失败，使用模拟数据", error);
        this.loadMockData();
        this.$nextTick(() => {
          this.initCharts();
        });
      }
    },

    // 加载模拟耕地数据
    loadMockFarmData() {
      this.usingMockData = true;
      this.farmLandList = mockFarmLandList;
      this.stats.farmLandCount = mockStatistics.farmLandCount;
      this.stats.avgFertility = mockStatistics.avgFertility;
      this.stats.clusterCount = mockStatistics.clusterCount;
    },

    // 加载模拟作物数据
    loadMockCropData() {
      this.usingMockData = true;
      this.cropList = mockCropList;
      this.stats.cropCount = mockStatistics.cropCount;
    },

    // 加载全部模拟数据
    loadMockData() {
      this.usingMockData = true;
      this.farmLandList = mockFarmLandList;
      this.cropList = mockCropList;
      this.stats = {
        farmLandCount: mockStatistics.farmLandCount,
        cropCount: mockStatistics.cropCount,
        avgFertility: mockStatistics.avgFertility,
        clusterCount: mockStatistics.clusterCount
      };
    },

    initCharts() {
      this.initScatterChart();
      this.initPieChart();
      this.initBarChart();
      this.initCropBarChart();
      this.initRainfallChart();
      this.initSunshineChart();
    },

    initScatterChart() {
      const chart = echarts.init(this.$refs.scatterChart);
      this.charts.push(chart);

      // 按聚类标签分组数据
      const clusterData = {};
      this.farmLandList.forEach(item => {
        const label = item.clusterLabel !== null ? item.clusterLabel : 0;
        if (!clusterData[label]) {
          clusterData[label] = [];
        }
        clusterData[label].push([item.soilFertility, item.soilPh, item.landCode]);
      });

      const colors = ["#5470c6", "#91cc75", "#fac858", "#ee6666", "#73c0de"];
      const clusterNameMap = { 0: "中等肥力碱性型", 1: "高肥力高钾型", 2: "低肥力低氮型", 3: "良好肥力均衡型" };
      const series = Object.keys(clusterData).map((label, index) => ({
        name: clusterNameMap[label] || `聚类 ${label}`,
        type: "scatter",
        data: clusterData[label],
        symbolSize: 18,
        itemStyle: {
          color: colors[index % colors.length],
          shadowBlur: 10,
          shadowColor: 'rgba(0, 0, 0, 0.3)'
        }
      }));

      chart.setOption({
        tooltip: {
          trigger: "item",
          backgroundColor: 'rgba(50, 50, 50, 0.9)',
          borderColor: '#333',
          textStyle: { color: '#fff' },
          formatter: params => {
            return `<strong>耕地: ${params.data[2]}</strong><br/>土壤肥力: ${params.data[0]} g/kg<br/>pH值: ${params.data[1]}`;
          }
        },
        legend: {
          top: 10,
          textStyle: { fontSize: 12 }
        },
        grid: {
          left: '10%',
          right: '10%',
          bottom: '15%',
          top: '20%'
        },
        xAxis: {
          name: "土壤肥力 (g/kg)",
          nameLocation: "middle",
          nameGap: 35,
          nameTextStyle: { fontWeight: 'bold' },
          splitLine: { show: true, lineStyle: { type: 'dashed' } }
        },
        yAxis: {
          name: "土壤 pH 值",
          nameLocation: "middle",
          nameGap: 45,
          nameTextStyle: { fontWeight: 'bold' },
          splitLine: { show: true, lineStyle: { type: 'dashed' } }
        },
        series: series
      });
    },

    initPieChart() {
      const chart = echarts.init(this.$refs.pieChart);
      this.charts.push(chart);

      // 统计每个聚类的耕地数量
      const clusterCount = {};
      const clusterNameMap = { 0: '中等肥力碱性型', 1: '高肥力高钾型', 2: '低肥力低氮型', 3: '良好肥力均衡型' };
      this.farmLandList.forEach(item => {
        const label = item.clusterLabel !== null ? item.clusterLabel : 0;
        const name = clusterNameMap[label] || ('聚类' + label);
        clusterCount[name] = (clusterCount[name] || 0) + 1;
      });

      const data = Object.keys(clusterCount).map(name => ({
        name,
        value: clusterCount[name]
      }));

      chart.setOption({
        tooltip: {
          trigger: "item",
          formatter: "{b}: {c} 块 ({d}%)"
        },
        legend: {
          orient: "vertical",
          right: 20,
          top: "center"
        },
        color: ['#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de'],
        series: [
          {
            type: "pie",
            radius: ["45%", "75%"],
            center: ["40%", "50%"],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 10,
              borderColor: "#fff",
              borderWidth: 3
            },
            label: {
              show: true,
              formatter: "{b}\n{c}块 ({d}%)",
              fontSize: 12
            },
            emphasis: {
              label: {
                show: true,
                fontSize: 16,
                fontWeight: 'bold'
              },
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            },
            data: data
          }
        ]
      });
    },

    initBarChart() {
      const chart = echarts.init(this.$refs.barChart);
      this.charts.push(chart);

      // 按肥力区间统计（真实数据范围约12-23 g/kg）
      const ranges = ["12-14", "14-16", "16-18", "18-20", "20-23"];
      const counts = [0, 0, 0, 0, 0];

      this.farmLandList.forEach(item => {
        const fertility = item.soilFertility || 0;
        if (fertility < 14) counts[0]++;
        else if (fertility < 16) counts[1]++;
        else if (fertility < 18) counts[2]++;
        else if (fertility < 20) counts[3]++;
        else counts[4]++;
      });

      chart.setOption({
        tooltip: {
          trigger: "axis",
          axisPointer: { type: 'shadow' },
          formatter: "{b} g/kg: {c} 块耕地"
        },
        grid: {
          left: '10%',
          right: '10%',
          bottom: '15%',
          top: '15%'
        },
        xAxis: {
          type: "category",
          data: ranges,
          name: "肥力区间 (g/kg)",
          nameLocation: "middle",
          nameGap: 35,
          axisLabel: { fontWeight: 'bold' }
        },
        yAxis: {
          type: "value",
          name: "耕地数量",
          nameLocation: "middle",
          nameGap: 40
        },
        series: [
          {
            type: "bar",
            data: counts,
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: "#83bff6" },
                { offset: 0.5, color: "#188df0" },
                { offset: 1, color: "#0d5aa7" }
              ]),
              borderRadius: [6, 6, 0, 0]
            },
            barWidth: "50%",
            label: {
              show: true,
              position: 'top',
              formatter: '{c}',
              fontWeight: 'bold'
            }
          }
        ]
      });
    },

    initCropBarChart() {
      const chart = echarts.init(this.$refs.cropBarChart);
      this.charts.push(chart);

      const names = this.cropList.map(item => item.cropName);
      const benefits = this.cropList.map(item => item.economicBenefit);

      chart.setOption({
        tooltip: {
          trigger: "axis",
          axisPointer: { type: 'shadow' },
          formatter: "{b}: {c} 元/亩"
        },
        grid: {
          left: '10%',
          right: '5%',
          bottom: '20%',
          top: '10%'
        },
        xAxis: {
          type: "category",
          data: names,
          axisLabel: {
            rotate: 30,
            fontWeight: 'bold'
          }
        },
        yAxis: {
          type: "value",
          name: "经济效益 (元/亩)",
          nameLocation: "middle",
          nameGap: 50
        },
        series: [
          {
            type: "bar",
            data: benefits,
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: "#91cc75" },
                { offset: 1, color: "#3ba272" }
              ]),
              borderRadius: [6, 6, 0, 0]
            },
            barWidth: "50%",
            label: {
              show: true,
              position: 'top',
              formatter: '{c}',
              fontSize: 10
            }
          }
        ]
      });
    },

    initRainfallChart() {
      const chart = echarts.init(this.$refs.rainfallChart);
      this.charts.push(chart);

      const landCodes = this.farmLandList.map(item => item.landCode);
      const rainfalls = this.farmLandList.map(item => item.rainfall);

      chart.setOption({
        tooltip: {
          trigger: "axis",
          axisPointer: { type: 'shadow' },
          formatter: "{b}: {c} mm"
        },
        grid: {
          left: '10%',
          right: '5%',
          bottom: '20%',
          top: '10%'
        },
        xAxis: {
          type: "category",
          data: landCodes,
          axisLabel: {
            rotate: 30,
            fontWeight: 'bold'
          }
        },
        yAxis: {
          type: "value",
          name: "年降水量 (mm)",
          nameLocation: "middle",
          nameGap: 50
        },
        series: [
          {
            type: "bar",
            data: rainfalls,
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: "#73c0de" },
                { offset: 1, color: "#5470c6" }
              ]),
              borderRadius: [6, 6, 0, 0]
            },
            barWidth: "50%",
            label: {
              show: true,
              position: 'top',
              formatter: '{c}',
              fontSize: 10
            }
          }
        ]
      });
    },

    initSunshineChart() {
      const chart = echarts.init(this.$refs.sunshineChart);
      this.charts.push(chart);

      const landCodes = this.farmLandList.map(item => item.landCode);
      const sunshines = this.farmLandList.map(item => item.sunshine);

      chart.setOption({
        tooltip: {
          trigger: "axis",
          axisPointer: { type: 'shadow' },
          formatter: "{b}: {c} h"
        },
        grid: {
          left: '10%',
          right: '5%',
          bottom: '20%',
          top: '10%'
        },
        xAxis: {
          type: "category",
          data: landCodes,
          axisLabel: {
            rotate: 30,
            fontWeight: 'bold'
          }
        },
        yAxis: {
          type: "value",
          name: "年日照时长 (h)",
          nameLocation: "middle",
          nameGap: 50
        },
        series: [
          {
            type: "line",
            data: sunshines,
            smooth: true,
            symbol: 'circle',
            symbolSize: 10,
            itemStyle: {
              color: "#fac858"
            },
            lineStyle: {
              width: 3,
              color: "#fac858"
            },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: "rgba(250, 200, 88, 0.5)" },
                { offset: 1, color: "rgba(250, 200, 88, 0.1)" }
              ])
            },
            label: {
              show: true,
              position: 'top',
              formatter: '{c}',
              fontSize: 10
            }
          }
        ]
      });
    },

    handleResize() {
      this.charts.forEach(chart => chart.resize());
    }
  }
};
</script>

<style scoped>
.dashboard-container {
  padding: 0;
}

/* 统计卡片 */
.stat-cards {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 0;
  border-radius: 12px;
  color: #fff;
  margin-bottom: 15px;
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

.stat-icon {
  font-size: 48px;
  margin-right: 20px;
  opacity: 0.8;
}

.stat-info {
  flex: 1;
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

/* 图表卡片 */
.chart-card {
  border-radius: 12px;
  margin-bottom: 15px;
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
  height: 320px;
}

/* 覆盖 Element UI 卡片样式使统计卡片内容正确显示 */
.stat-card >>> .el-card__body {
  display: flex;
  align-items: center;
  padding: 25px;
  width: 100%;
}
</style>
