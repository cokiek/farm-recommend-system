<template>
  <div class="cluster-container">
    <!-- 操作栏 -->
    <el-card shadow="hover" class="search-card">
      <el-row :gutter="20" type="flex" align="middle">
        <el-col :span="6">
          <span style="font-weight: bold; font-size: 16px;">
            <i class="el-icon-pie-chart" style="color: #409EFF;"></i> K-Means 聚类可视化
          </span>
        </el-col>
        <el-col :span="4">
          <el-input-number v-model="nClusters" :min="2" :max="10" label="聚类数" size="small"></el-input-number>
        </el-col>
        <el-col :span="6">
          <el-button type="primary" icon="el-icon-s-data" :loading="clusterLoading" @click="runCluster">
            执行聚类分析
          </el-button>
          <el-button icon="el-icon-refresh" @click="loadData">刷新数据</el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 图表区域 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="chart-header">
            <span><i class="el-icon-data-analysis"></i> 土壤特征聚类散点图</span>
          </div>
          <div ref="scatterChart" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="chart-header">
            <span><i class="el-icon-pie-chart"></i> 聚类分布饼图</span>
          </div>
          <div ref="pieChart" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="chart-header">
            <span><i class="el-icon-data-board"></i> 聚类中心雷达图</span>
          </div>
          <div ref="radarChart" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="chart-header">
            <span><i class="el-icon-s-grid"></i> 各聚类特征对比</span>
          </div>
          <div ref="barChart" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 聚类-作物绑定表 -->
    <el-card shadow="hover" style="margin-top: 20px; border-radius: 12px;">
      <div slot="header" class="chart-header">
        <span><i class="el-icon-connection"></i> 聚类与作物绑定关系</span>
      </div>
      <el-table :data="bindData" border stripe v-loading="bindLoading"
        :header-cell-style="{ background: '#f5f7fa', color: '#606266', fontWeight: 'bold' }">
        <el-table-column prop="clusterLabel" label="聚类标签" align="center" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.clusterLabel === 0 ? 'primary' : 'success'" effect="dark">
              类别 {{ scope.row.clusterLabel }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="farmLandCount" label="耕地数量" align="center" width="100" />
        <el-table-column prop="cropNames" label="适配作物" align="center">
          <template slot-scope="scope">
            <el-tag v-for="name in (scope.row.cropNames || '').split(',')" :key="name" size="small"
              style="margin: 2px;" type="success">{{ name }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="avgFertility" label="平均肥力" align="center" width="100" />
        <el-table-column prop="avgPh" label="平均pH" align="center" width="100" />
        <el-table-column prop="avgRainfall" label="平均降水(mm)" align="center" width="120" />
      </el-table>
    </el-card>
  </div>
</template>

<script>
import * as echarts from "echarts";

export default {
  name: "ClusterVisualization",
  data() {
    return {
      nClusters: 4,
      clusterLoading: false,
      bindLoading: false,
      farmLandList: [],
      bindData: [],
      charts: []
    };
  },
  mounted() {
    this.loadData();
    window.addEventListener("resize", this.handleResize);
  },
  beforeDestroy() {
    window.removeEventListener("resize", this.handleResize);
    this.charts.forEach(c => c.dispose());
  },
  methods: {
    async loadData() {
      try {
        const [farmRes, bindRes] = await Promise.all([
          this.$axios.get("/farmLand/list"),
          this.$axios.get("/farmLand/cluster/bindData").catch(() => ({ data: { data: [] } }))
        ]);
        if (farmRes.data.code === 200) {
          this.farmLandList = farmRes.data.data || [];
        }
        if (bindRes.data.code === 200) {
          this.bindData = bindRes.data.data || [];
        }
        this.$nextTick(() => this.renderCharts());
      } catch (e) {
        this.$message.error("数据加载失败");
      }
    },
    async runCluster() {
      this.clusterLoading = true;
      try {
        const res = await this.$axios.get("/farmLand/cluster", {
          params: { nClusters: this.nClusters }
        });
        if (res.data.code === 200) {
          this.$message.success("聚类分析完成");
          this.loadData();
        } else {
          this.$message.error(res.data.msg || "聚类失败");
        }
      } catch (e) {
        this.$message.error("聚类分析失败");
      } finally {
        this.clusterLoading = false;
      }
    },
    renderCharts() {
      this.charts.forEach(c => c.dispose());
      this.charts = [];
      this.renderScatter();
      this.renderPie();
      this.renderRadar();
      this.renderBar();
    },
    renderScatter() {
      if (!this.$refs.scatterChart) return;
      const chart = echarts.init(this.$refs.scatterChart);
      this.charts.push(chart);

      const clusterData = {};
      this.farmLandList.forEach(item => {
        const label = item.clusterLabel !== null ? item.clusterLabel : -1;
        if (!clusterData[label]) clusterData[label] = [];
        clusterData[label].push([item.soilFertility, item.soilPh, item.landCode]);
      });

      const colors = ["#5470c6", "#91cc75", "#fac858", "#ee6666", "#73c0de", "#3ba272", "#fc8452", "#9a60b4"];
      const series = Object.keys(clusterData).map((label, i) => ({
        name: label === "-1" ? "未分类" : "类别 " + label,
        type: "scatter",
        data: clusterData[label],
        symbolSize: 16,
        itemStyle: { color: colors[i % colors.length], shadowBlur: 8, shadowColor: "rgba(0,0,0,0.2)" }
      }));

      chart.setOption({
        tooltip: {
          trigger: "item",
          formatter: p => `<b>${p.data[2]}</b><br/>肥力: ${p.data[0]} g/kg<br/>pH: ${p.data[1]}`
        },
        legend: { top: 5 },
        grid: { left: "10%", right: "5%", bottom: "12%", top: "15%" },
        xAxis: { name: "土壤肥力 (g/kg)", nameLocation: "middle", nameGap: 30, splitLine: { lineStyle: { type: "dashed" } } },
        yAxis: { name: "土壤 pH", nameLocation: "middle", nameGap: 40, splitLine: { lineStyle: { type: "dashed" } } },
        series: series
      });
    },
    renderPie() {
      if (!this.$refs.pieChart) return;
      const chart = echarts.init(this.$refs.pieChart);
      this.charts.push(chart);

      const count = {};
      this.farmLandList.forEach(item => {
        const l = item.clusterLabel !== null ? item.clusterLabel : "未分类";
        count[l] = (count[l] || 0) + 1;
      });

      chart.setOption({
        tooltip: { trigger: "item", formatter: "{b}: {c} 块 ({d}%)" },
        legend: { orient: "vertical", right: 15, top: "center" },
        color: ["#5470c6", "#91cc75", "#fac858", "#ee6666", "#73c0de"],
        series: [{
          type: "pie", radius: ["40%", "70%"], center: ["40%", "50%"],
          itemStyle: { borderRadius: 8, borderColor: "#fff", borderWidth: 2 },
          label: { formatter: "{b}\n{c}块 ({d}%)" },
          data: Object.keys(count).map(k => ({ name: k === "未分类" ? "未分类" : "类别 " + k, value: count[k] }))
        }]
      });
    },
    renderRadar() {
      if (!this.$refs.radarChart) return;
      const chart = echarts.init(this.$refs.radarChart);
      this.charts.push(chart);

      const indicator = [
        { name: "平均肥力", max: 50 },
        { name: "平均pH", max: 9 },
        { name: "平均降水", max: 2000 },
        { name: "耕地数量", max: Math.max(...(this.bindData.map(d => Number(d.farmLandCount) || 0).concat([10])), 10) }
      ];

      const colors = ["#5470c6", "#91cc75", "#fac858", "#ee6666"];
      const seriesData = this.bindData.length === 0
        ? []
        : this.bindData.map((d, i) => ({
            name: "类别 " + d.clusterLabel,
            value: [
              Number(d.avgFertility) || 0,
              Number(d.avgPh) || 0,
              Number(d.avgRainfall) || 0,
              Number(d.farmLandCount) || 0
            ],
            lineStyle: { color: colors[i % colors.length] },
            itemStyle: { color: colors[i % colors.length] },
            areaStyle: { color: colors[i % colors.length], opacity: 0.15 }
          }));

      chart.setOption({
        tooltip: {},
        legend: { top: 5, data: seriesData.length ? seriesData.map(d => d.name) : [] },
        radar: { indicator: indicator, center: ["50%", "55%"], radius: "60%" },
        series: [{ type: "radar", data: seriesData }],
        graphic: seriesData.length ? undefined : [{
          type: "text",
          left: "center",
          top: "middle",
          style: { text: "暂无聚类绑定数据，请先执行聚类分析", fontSize: 14, fill: "#999" }
        }]
      });
    },
    renderBar() {
      if (!this.$refs.barChart) return;
      const chart = echarts.init(this.$refs.barChart);
      this.charts.push(chart);

      const labels = this.bindData.length === 0 ? [] : this.bindData.map(d => "类别 " + d.clusterLabel);
      const barData = this.bindData.length === 0
        ? { fert: [], ph: [], count: [] }
        : {
            fert: this.bindData.map(d => Number(d.avgFertility) || 0),
            ph: this.bindData.map(d => Number(d.avgPh) || 0),
            count: this.bindData.map(d => Number(d.farmLandCount) || 0)
          };

      chart.setOption({
        tooltip: { trigger: "axis", axisPointer: { type: "shadow" } },
        legend: { top: 5 },
        grid: { left: "8%", right: "5%", bottom: "10%", top: "18%" },
        xAxis: { type: "category", data: labels },
        yAxis: [{ type: "value", name: "值", position: "left" }],
        series: [
          { name: "平均肥力", type: "bar", data: barData.fert, itemStyle: { color: "#5470c6" } },
          { name: "平均pH", type: "bar", data: barData.ph, itemStyle: { color: "#91cc75" } },
          { name: "耕地数", type: "bar", data: barData.count, itemStyle: { color: "#fac858" } }
        ],
        graphic: this.bindData.length === 0 ? [{
          type: "text",
          left: "center",
          top: "middle",
          style: { text: "暂无聚类绑定数据，请先执行聚类分析", fontSize: 14, fill: "#999" }
        }] : undefined
      });
    },
    handleResize() {
      this.charts.forEach(c => c.resize());
    }
  }
};
</script>

<style scoped>
.search-card, .chart-card { border-radius: 12px; }
.chart { width: 100%; height: 320px; }
.chart-header { font-weight: 600; font-size: 15px; color: #303133; }
.chart-header i { margin-right: 8px; color: #409EFF; }
</style>
