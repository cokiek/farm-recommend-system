<template>
  <div class="crop-container">
    <!-- 离线数据提示 -->
    <el-alert
      v-if="usingMockData"
      title="当前使用离线样本数据展示（数据来源于真实数据集）"
      type="warning"
      description="后端服务未连接，显示的是来自真实数据集的样本数据。数据操作将不会被保存。"
      show-icon
      closable
      style="margin-bottom: 20px;"
    ></el-alert>

    <!-- 统计卡片区域 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card card-green">
          <div class="stat-icon"><i class="el-icon-cherry"></i></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalCrops }}</div>
            <div class="stat-label">作物种类</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card card-blue">
          <div class="stat-icon"><i class="el-icon-s-data"></i></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.clusterCount }}</div>
            <div class="stat-label">适配分组</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card card-orange">
          <div class="stat-icon"><i class="el-icon-money"></i></div>
          <div class="stat-info">
            <div class="stat-value">{{ formatMoney(stats.avgBenefit) }}</div>
            <div class="stat-label">平均效益(元/亩)</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card card-purple">
          <div class="stat-icon"><i class="el-icon-trophy"></i></div>
          <div class="stat-info">
            <div class="stat-value">{{ formatMoney(stats.maxBenefit) }}</div>
            <div class="stat-label">最高效益(元/亩)</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表展示区域 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :md="12">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="chart-header">
            <span><i class="el-icon-pie-chart"></i> 各分组作物数量分布</span>
          </div>
          <div ref="pieChart" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="chart-header">
            <span><i class="el-icon-histogram"></i> 作物经济效益排名</span>
          </div>
          <div ref="barChart" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索和操作栏 -->
    <el-card shadow="hover" class="search-card">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-input
            v-model="searchForm.cropName"
            placeholder="请输入作物名称"
            clearable
            prefix-icon="el-icon-search"
          ></el-input>
        </el-col>
        <el-col :span="6">
          <el-select v-model="searchForm.clusterLabel" placeholder="选择适配分组" clearable style="width: 100%;">
            <el-option label="全部分组" value=""></el-option>
            <el-option label="中等肥力碱性型 (0)" :value="0"></el-option>
            <el-option label="高肥力高钾型 (1)" :value="1"></el-option>
            <el-option label="低肥力低氮型 (2)" :value="2"></el-option>
            <el-option label="良好肥力均衡型 (3)" :value="3"></el-option>
          </el-select>
        </el-col>
        <el-col :span="8">
          <div class="button-group">
            <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
            <el-button type="info" icon="el-icon-refresh" @click="handleReset">重置</el-button>
            <el-button type="success" icon="el-icon-plus" @click="handleAdd">新增作物</el-button>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 数据表格 -->
    <el-card shadow="hover" class="table-card">
      <div slot="header" class="card-header">
        <span class="card-title">
          <i class="el-icon-cherry"></i> 作物数据管理
        </span>
        <span class="card-info">共 {{ tableData.length }} 种作物</span>
      </div>
      <el-table
        :data="tableData"
        border
        stripe
        v-loading="loading"
        style="width: 100%;"
        :header-cell-style="{ background: '#f5f7fa', color: '#606266', fontWeight: 'bold' }"
      >
        <el-table-column type="index" label="序号" align="center" width="60" />
        <el-table-column prop="cropName" label="作物名称" align="center" width="120" sortable>
          <template slot-scope="scope">
            <span style="font-weight: bold; color: #67c23a;">
              <i class="el-icon-cherry"></i> {{ scope.row.cropName }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="adaptClusterLabel" label="适配分组" align="center" width="150">
          <template slot-scope="scope">
            <el-tag 
              :type="['primary', 'success', 'warning', 'danger'][scope.row.adaptClusterLabel] || 'info'"
              effect="plain"
            >
              {{ {0:'中等肥力碱性型',1:'高肥力高钾型',2:'低肥力低氮型',3:'良好肥力均衡型'}[scope.row.adaptClusterLabel] || ('聚类'+scope.row.adaptClusterLabel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="economicBenefit" label="经济效益(元/亩)" align="center" width="160" sortable>
          <template slot-scope="scope">
            <span style="color: #f56c6c; font-weight: bold; font-size: 15px;">
              {{ formatMoney(scope.row.economicBenefit) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="plantingSuggestion" label="种植建议" align="left" show-overflow-tooltip>
          <template slot-scope="scope">
            <el-popover
              placement="top-start"
              width="300"
              trigger="hover"
              :content="scope.row.plantingSuggestion">
              <span slot="reference" class="suggestion-text">
                <i class="el-icon-info"></i> {{ scope.row.plantingSuggestion }}
              </span>
            </el-popover>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" fixed="right" width="200">
          <template slot-scope="scope">
            <el-button type="primary" size="mini" icon="el-icon-edit" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" size="mini" icon="el-icon-delete" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="550px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="作物名称" prop="cropName">
          <el-input v-model="form.cropName" placeholder="请输入作物名称" :disabled="isEdit"></el-input>
        </el-form-item>
        <el-form-item label="适配分组" prop="adaptClusterLabel">
          <el-select v-model="form.adaptClusterLabel" placeholder="选择适配的聚类分组" style="width: 100%;">
            <el-option label="中等肥力碱性型 (0)" :value="0"></el-option>
            <el-option label="高肥力高钾型 (1)" :value="1"></el-option>
            <el-option label="低肥力低氮型 (2)" :value="2"></el-option>
            <el-option label="良好肥力均衡型 (3)" :value="3"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="经济效益" prop="economicBenefit">
          <el-input-number
            v-model="form.economicBenefit"
            :min="0"
            :max="100000"
            :precision="0"
            :step="100"
            placeholder="元/亩"
            style="width: 100%;"
          ></el-input-number>
          <span class="form-tip">预期每亩年收益（元）</span>
        </el-form-item>
        <el-form-item label="种植建议" prop="plantingSuggestion">
          <el-input
            type="textarea"
            v-model="form.plantingSuggestion"
            :rows="4"
            placeholder="请输入种植建议，包括适宜的土壤条件、气候要求、种植技巧等"
          ></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import * as echarts from "echarts";
import { mockCropList } from "@/utils/mockData";

export default {
  name: "CropManage",
  data() {
    return {
      loading: false,
      submitLoading: false,
      usingMockData: false,
      tableData: [],
      allData: [],
      charts: [],
      stats: {
        totalCrops: 0,
        clusterCount: 4,
        avgBenefit: 0,
        maxBenefit: 0
      },
      searchForm: {
        cropName: "",
        clusterLabel: ""
      },
      dialogVisible: false,
      dialogTitle: "新增作物",
      isEdit: false,
      form: {
        cropName: "",
        adaptClusterLabel: 0,
        economicBenefit: 1000,
        plantingSuggestion: ""
      },
      rules: {
        cropName: [
          { required: true, message: "请输入作物名称", trigger: "blur" },
          { min: 1, max: 20, message: "长度在 1 到 20 个字符", trigger: "blur" }
        ],
        adaptClusterLabel: [{ required: true, message: "请选择适配聚类分组", trigger: "change" }],
        economicBenefit: [{ required: true, message: "请输入经济效益", trigger: "blur" }]
      }
    };
  },
  mounted() {
    this.fetchData();
    window.addEventListener("resize", this.handleResize);
  },
  beforeDestroy() {
    window.removeEventListener("resize", this.handleResize);
    this.charts.forEach(chart => chart && chart.dispose());
  },
  methods: {
    async fetchData() {
      this.loading = true;
      try {
        const res = await this.$axios.get("/crop/list");
        if (res.data.code === 200 && res.data.data && res.data.data.length > 0) {
          this.allData = res.data.data;
          this.tableData = [...this.allData];
          this.usingMockData = false;
          this.$nextTick(() => {
            this.updateStats();
            this.initCharts();
          });
        } else {
          this.loadMockData();
        }
      } catch (error) {
        console.error("后端连接失败，使用模拟数据", error);
        this.loadMockData();
      } finally {
        this.loading = false;
      }
    },

    loadMockData() {
      this.usingMockData = true;
      this.allData = JSON.parse(JSON.stringify(mockCropList));
      this.tableData = [...this.allData];
      this.$nextTick(() => {
        this.updateStats();
        this.initCharts();
      });
    },

    updateStats() {
      this.stats.totalCrops = this.allData.length;
      const clusterSet = new Set(this.allData.map(item => item.adaptClusterLabel).filter(label => label !== null));
      this.stats.clusterCount = clusterSet.size || 4;

      if (this.allData.length > 0) {
        const benefits = this.allData.map(item => item.economicBenefit || 0);
        this.stats.avgBenefit = Math.round(benefits.reduce((a, b) => a + b, 0) / benefits.length);
        this.stats.maxBenefit = Math.max(...benefits);
      }
    },

    initCharts() {
      this.$nextTick(() => {
        this.disposeCharts();
        this.initPieChart();
        this.initBarChart();
      });
    },

    disposeCharts() {
      this.charts.forEach(chart => chart && chart.dispose());
      this.charts = [];
    },

    initPieChart() {
      if (!this.$refs.pieChart) return;

      const chart = echarts.init(this.$refs.pieChart);
      this.charts.push(chart);

      const clusterNameMap = { 0: '中等肥力碱性型', 1: '高肥力高钾型', 2: '低肥力低氮型', 3: '良好肥力均衡型' };
      const clusterCount = {};

      this.tableData.forEach(item => {
        const label = item.adaptClusterLabel !== null ? item.adaptClusterLabel : 0;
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
          formatter: "{b}: {c} 种 ({d}%)"
        },
        legend: {
          orient: "vertical",
          right: 20,
          top: "center"
        },
        color: ['#5470c6', '#91cc75', '#fac858', '#ee6666'],
        series: [
          {
            type: "pie",
            radius: ["45%", "75%"],
            center: ["40%", "50%"],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 8,
              borderColor: "#fff",
              borderWidth: 2
            },
            label: {
              show: true,
              formatter: "{b}\n{c}种",
              fontSize: 12
            },
            emphasis: {
              label: {
                show: true,
                fontSize: 14,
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
      if (!this.$refs.barChart) return;

      const chart = echarts.init(this.$refs.barChart);
      this.charts.push(chart);

      const sortedData = [...this.tableData].sort((a, b) => (b.economicBenefit || 0) - (a.economicBenefit || 0));
      const topData = sortedData.slice(0, 8);
      const names = topData.map(item => item.cropName);
      const benefits = topData.map(item => item.economicBenefit || 0);

      chart.setOption({
        tooltip: {
          trigger: "axis",
          axisPointer: { type: 'shadow' },
          formatter: "{b}: {c} 元/亩"
        },
        grid: {
          left: '3%',
          right: '8%',
          bottom: '15%',
          top: '10%',
          containLabel: true
        },
        xAxis: {
          type: "category",
          data: names,
          axisLabel: {
            rotate: 25,
            fontWeight: 'bold',
            fontSize: 11
          }
        },
        yAxis: {
          type: "value",
          name: "经济效益 (元/亩)",
          nameLocation: "middle",
          nameGap: 45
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
              borderRadius: [4, 4, 0, 0]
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

    handleResize() {
      this.charts.forEach(chart => chart && chart.resize());
    },

    handleSearch() {
      const keyword = this.searchForm.cropName.trim().toLowerCase();
      const cluster = this.searchForm.clusterLabel;

      this.tableData = this.allData.filter(item => {
        const matchName = !keyword || item.cropName.toLowerCase().includes(keyword);
        const matchCluster = cluster === "" || item.adaptClusterLabel === cluster;
        return matchName && matchCluster;
      });

      this.$nextTick(() => {
        this.initPieChart();
        this.initBarChart();
      });
    },

    handleReset() {
      this.searchForm = { cropName: "", clusterLabel: "" };
      this.tableData = [...this.allData];
      this.$nextTick(() => {
        this.initPieChart();
        this.initBarChart();
      });
    },

    handleAdd() {
      this.dialogTitle = "新增作物";
      this.isEdit = false;
      this.form = {
        cropName: "",
        adaptClusterLabel: 0,
        economicBenefit: 1000,
        plantingSuggestion: ""
      };
      this.dialogVisible = true;
      this.$nextTick(() => {
        this.$refs.formRef && this.$refs.formRef.clearValidate();
      });
    },

    handleEdit(row) {
      this.dialogTitle = "编辑作物";
      this.isEdit = true;
      this.form = { ...row };
      this.dialogVisible = true;
      this.$nextTick(() => {
        this.$refs.formRef && this.$refs.formRef.clearValidate();
      });
    },

    async handleSubmit() {
      this.$refs.formRef.validate(async valid => {
        if (!valid) return;

        this.submitLoading = true;

        // 模拟数据模式
        if (this.usingMockData) {
          setTimeout(() => {
            if (this.isEdit) {
              const index = this.allData.findIndex(item => item.cropName === this.form.cropName);
              if (index !== -1) {
                this.allData.splice(index, 1, { ...this.form });
              }
            } else {
              // 检查名称是否存在
              if (this.allData.some(item => item.cropName === this.form.cropName)) {
                this.$message.error("作物名称已存在");
                this.submitLoading = false;
                return;
              }
              this.allData.unshift({ 
                ...this.form, 
                id: Date.now(), 
                createTime: new Date().toISOString()
              });
            }
            this.tableData = [...this.allData];
            this.submitLoading = false;
            this.dialogVisible = false;
            this.$message.success(this.isEdit ? "修改成功（模拟）" : "新增成功（模拟）");
            this.updateStats();
            this.$nextTick(() => {
              this.initCharts();
            });
          }, 500);
          return;
        }

        try {
          let res;
          if (this.isEdit) {
            res = await this.$axios.put("/crop/update", this.form);
          } else {
            res = await this.$axios.post("/crop/add", this.form);
          }

          if (res.data.code === 200) {
            this.$message.success(this.isEdit ? "修改成功" : "新增成功");
            this.dialogVisible = false;
            this.fetchData();
          } else {
            this.$message.error(res.data.msg || "操作失败");
          }
        } catch (error) {
          this.$message.error("网络错误");
          console.error(error);
        } finally {
          this.submitLoading = false;
        }
      });
    },

    handleDelete(row) {
      this.$confirm(`确定要删除作物 "${row.cropName}" 吗？`, "警告", {
        type: "warning",
        confirmButtonText: "确定删除",
        cancelButtonText: "取消"
      })
        .then(async () => {
          // 模拟数据模式
          if (this.usingMockData) {
            const index = this.allData.findIndex(item => item.cropName === row.cropName);
            if (index !== -1) {
              this.allData.splice(index, 1);
              this.tableData = [...this.allData];
              this.$message.success("删除成功（模拟）");
              this.updateStats();
              this.$nextTick(() => {
                this.initCharts();
              });
            }
            return;
          }

          try {
            const res = await this.$axios.delete(`/crop/delete/${row.cropName}`);
            if (res.data.code === 200) {
              this.$message.success("删除成功");
              this.fetchData();
            } else {
              this.$message.error(res.data.msg || "删除失败");
            }
          } catch (error) {
            this.$message.error("网络错误");
            console.error(error);
          }
        })
        .catch(() => {});
    },

    formatMoney(value) {
      return value ? value.toLocaleString() : "0";
    }
  }
};
</script>

<style scoped>
.crop-container {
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
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
}

.card-green {
  background: #67c23a;
}

.card-blue {
  background: #409EFF;
}

.card-orange {
  background: #e6a23c;
}

.card-purple {
  background: #9b59b6;
}

.stat-icon {
  font-size: 42px;
  margin-right: 15px;
  opacity: 0.9;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 26px;
  font-weight: bold;
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  opacity: 0.9;
  margin-top: 5px;
}

/* 覆盖 Element UI 卡片样式 */
.stat-card >>> .el-card__body {
  display: flex;
  align-items: center;
  padding: 20px;
  width: 100%;
}

/* 图表区域 */
.chart-row {
  margin-bottom: 20px;
}

.chart-card {
  border-radius: 12px;
  margin-bottom: 15px;
}

.chart-header {
  font-weight: 600;
  font-size: 15px;
  color: #303133;
}

.chart-header i {
  margin-right: 8px;
  color: #409EFF;
}

.chart {
  width: 100%;
  height: 280px;
}

.search-card {
  margin-bottom: 20px;
  border-radius: 12px;
}

.table-card {
  border-radius: 12px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-weight: bold;
  font-size: 16px;
  color: #303133;
}

.card-title i {
  margin-right: 8px;
  color: #67c23a;
}

.card-info {
  color: #909399;
  font-size: 14px;
}

.el-table {
  border-radius: 8px;
}

.suggestion-text {
  cursor: pointer;
  color: #606266;
}

.suggestion-text:hover {
  color: #409EFF;
}

.form-tip {
  color: #909399;
  font-size: 12px;
  margin-left: 10px;
}

.button-group {
  display: flex;
  gap: 10px;
}
</style>
