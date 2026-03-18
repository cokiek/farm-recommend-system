<template>
  <div class="home-container">
    <!-- 顶部装饰背景 -->
    <div class="header-decoration">
      <div class="decoration-circle circle-1"></div>
      <div class="decoration-circle circle-2"></div>
      <div class="decoration-circle circle-3"></div>
    </div>

    <!-- 离线数据提示 -->
    <el-alert
      v-if="usingMockData"
      title="当前使用离线样本数据展示（数据来源于真实数据集）"
      type="warning"
      description="后端服务未连接，显示的是来自耕地质量调查评价数据集的样本数据。请确保后端服务已启动。"
      show-icon
      closable
      style="margin-bottom: 20px; position: relative; z-index: 10;"
    ></el-alert>

    <!-- 欢迎横幅区域 -->
    <div class="welcome-banner">
      <div class="banner-content">
        <div class="banner-text">
          <h1 class="banner-title">
            <i class="el-icon-crop"></i>
            耕地特征分析与作物智能推荐系统
          </h1>
          <p class="banner-desc">基于K-means聚类算法，智能分析耕地土壤特征，为您推荐最适宜种植的作物</p>
          <div class="banner-stats">
            <div class="stat-item">
              <div class="stat-icon-wrapper">
                <i class="el-icon-place"></i>
              </div>
              <div class="stat-detail">
                <span class="stat-number">{{ farmLandList.length }}</span>
                <span class="stat-label">块耕地</span>
              </div>
            </div>
            <div class="stat-item">
              <div class="stat-icon-wrapper">
                <i class="el-icon-cherry"></i>
              </div>
              <div class="stat-detail">
                <span class="stat-number">{{ cropCount }}</span>
                <span class="stat-label">种作物</span>
              </div>
            </div>
            <div class="stat-item">
              <div class="stat-icon-wrapper">
                <i class="el-icon-data-analysis"></i>
              </div>
              <div class="stat-detail">
                <span class="stat-number">4</span>
                <span class="stat-label">个分组</span>
              </div>
            </div>
          </div>
        </div>
        <div class="banner-illustration">
          <div class="illustration-card">
            <i class="el-icon-sunny"></i>
          </div>
        </div>
      </div>
    </div>

    <!-- 快捷操作区域 -->
    <el-row :gutter="20" class="quick-actions">
      <el-col :xs="24" :sm="8">
        <div class="action-card" @click="scrollToFarmland">
          <div class="action-icon green">
            <i class="el-icon-place"></i>
          </div>
          <div class="action-info">
            <h4>查看耕地</h4>
            <p>浏览所有耕地数据</p>
          </div>
          <i class="el-icon-arrow-right arrow"></i>
        </div>
      </el-col>
      <el-col :xs="24" :sm="8">
        <div class="action-card" @click="goToRecommend">
          <div class="action-icon blue">
            <i class="el-icon-magic-stick"></i>
          </div>
          <div class="action-info">
            <h4>智能推荐</h4>
            <p>获取个性化推荐方案</p>
          </div>
          <i class="el-icon-arrow-right arrow"></i>
        </div>
      </el-col>
      <el-col :xs="24" :sm="8">
        <div class="action-card" @click="goToAnalysis">
          <div class="action-icon orange">
            <i class="el-icon-data-analysis"></i>
          </div>
          <div class="action-info">
            <h4>数据分析</h4>
            <p>查看详细分析报告</p>
          </div>
          <i class="el-icon-arrow-right arrow"></i>
        </div>
      </el-col>
    </el-row>

    <!-- 主要内容区域 -->
    <el-row :gutter="20">
      <!-- 左侧：耕地列表 -->
      <el-col :xs="24" :lg="14">
        <el-card shadow="hover" class="data-card">
          <div slot="header" class="card-header">
            <span class="card-title">
              <i class="el-icon-place"></i> 耕地数据列表
            </span>
            <span class="card-tip">点击任意行查看作物推荐</span>
          </div>
          <el-skeleton :loading="loading" animated :rows="5">
            <el-table
              :data="paginatedData"
              border
              stripe
              style="width: 100%;"
              @row-click="getRecommend"
              highlight-current-row
              :row-class-name="tableRowClassName"
              :header-cell-style="{ background: '#f5f7fa', color: '#606266', fontWeight: 'bold' }"
            >
              <el-table-column prop="landCode" label="耕地编号" align="center" width="120" />
              <el-table-column prop="soilFertility" label="土壤肥力(g/kg)" align="center" width="160">
                <template slot-scope="scope">
                  <el-progress
                    :percentage="Math.min((scope.row.soilFertility / 50) * 100, 100)"
                    :color="getFertilityColor(scope.row.soilFertility)"
                    :format="() => scope.row.soilFertility + ' g/kg'"
                  ></el-progress>
                </template>
              </el-table-column>
              <el-table-column prop="soilPh" label="土壤pH值" align="center" width="120">
                <template slot-scope="scope">
                  <el-tag :type="getPhType(scope.row.soilPh)" size="medium" effect="dark">
                    pH {{ scope.row.soilPh }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="rainfall" label="年降水量(mm)" align="center" width="140">
                <template slot-scope="scope">
                  <span><i class="el-icon-heavy-rain" style="color: #409EFF;"></i> {{ scope.row.rainfall }} mm</span>
                </template>
              </el-table-column>
              <el-table-column prop="clusterLabel" label="聚类分组" align="center" width="140">
                <template slot-scope="scope">
                  <el-tag
                    :type="['primary', 'success', 'warning', 'danger'][scope.row.clusterLabel] || 'info'"
                    size="small"
                  >
                    {{ {0:'中等肥力碱性型',1:'高肥力高钾型',2:'低肥力低氮型',3:'良好肥力均衡型'}[scope.row.clusterLabel] || ('聚类'+scope.row.clusterLabel) }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
            <!-- 分页组件 -->
            <div class="pagination-wrapper">
              <el-pagination
                @size-change="handleSizeChange"
                @current-change="handleCurrentChange"
                :current-page="pagination.currentPage"
                :page-sizes="[10, 20, 50, 100]"
                :page-size="pagination.pageSize"
                layout="total, sizes, prev, pager, next, jumper"
                :total="farmLandList.length"
                background
              >
              </el-pagination>
            </div>
          </el-skeleton>
        </el-card>
      </el-col>

      <!-- 右侧：推荐结果或提示 -->
      <el-col :xs="24" :lg="10">
        <!-- 推荐结果 -->
        <el-card shadow="hover" class="result-card" v-if="showResult">
          <div slot="header" class="card-header result-header">
            <span class="card-title">
              <i class="el-icon-magic-stick"></i> 智能推荐结果
            </span>
          </div>
          <el-skeleton :loading="resultLoading" animated :rows="3">
            <!-- 耕地信息卡片 -->
            <div class="land-info-card">
              <div class="land-info-header">
                <el-tag type="primary" effect="dark" size="medium">
                  <i class="el-icon-place"></i> {{ currentLand.landCode }}
                </el-tag>
                <el-tag type="success" effect="plain" size="medium">
                  {{ {0:'中等肥力碱性型',1:'高肥力高钾型',2:'低肥力低氮型',3:'良好肥力均衡型'}[currentLand.clusterLabel] || ('聚类'+currentLand.clusterLabel) }}
                </el-tag>
              </div>
              <el-descriptions :column="2" border size="small" class="land-details">
                <el-descriptions-item label="土壤肥力">
                  <span class="highlight-green">{{ currentLand.soilFertility }} g/kg</span>
                </el-descriptions-item>
                <el-descriptions-item label="土壤pH值">
                  <span class="highlight-blue">{{ currentLand.soilPh }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="年降水量">
                  {{ currentLand.rainfall }} mm
                </el-descriptions-item>
                <el-descriptions-item label="年日照时长">
                  {{ currentLand.sunshine }} h
                </el-descriptions-item>
              </el-descriptions>
            </div>

            <!-- 推荐分析理由 -->
            <el-alert
              v-if="recommendReason"
              :title="recommendReason"
              type="success"
              :closable="false"
              show-icon
              style="margin: 15px 0;"
            ></el-alert>

            <!-- 推荐作物列表 -->
            <div class="recommend-section">
              <h4 class="section-title">
                <i class="el-icon-check"></i> 推荐种植以下作物：
              </h4>
              <div class="crop-list">
                <div
                  v-for="(crop, index) in cropList"
                  :key="index"
                  class="crop-item"
                  :class="{ 'top-crop': index < 3 }"
                >
                  <div class="crop-rank">
                    <span v-if="index === 0" class="rank-badge gold">🥇</span>
                    <span v-else-if="index === 1" class="rank-badge silver">🥈</span>
                    <span v-else-if="index === 2" class="rank-badge bronze">🥉</span>
                    <span v-else class="rank-num">{{ index + 1 }}</span>
                  </div>
                  <div class="crop-info">
                    <div class="crop-name">
                      <i class="el-icon-cherry"></i> {{ crop.cropName }}
                    </div>
                    <div class="crop-benefit">
                      预期效益: <span class="benefit-amount">{{ (crop.economicBenefit || 0).toLocaleString() }}</span> 元/亩
                    </div>
                  </div>
                  <div class="crop-action">
                    <el-button type="text" icon="el-icon-star-off" @click="addToFavorite(crop)">收藏</el-button>
                  </div>
                </div>
              </div>
            </div>
          </el-skeleton>
        </el-card>

        <!-- 空状态提示 -->
        <el-card shadow="hover" class="empty-card" v-else-if="!loading">
          <div class="empty-content">
            <div class="empty-icon">
              <i class="el-icon-crop"></i>
            </div>
            <h3>智能作物推荐</h3>
            <p>请点击左侧耕地表格的任意行，获取基于土壤特征的智能作物推荐</p>
            <div class="empty-hint">
              <span><i class="el-icon-top"></i> 点击耕地获取推荐</span>
            </div>
          </div>
        </el-card>

        <!-- 加载中 -->
        <el-card shadow="hover" class="loading-card" v-else>
          <el-skeleton :rows="3" animated></el-skeleton>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { mockFarmLandList, mockCropList, getMockRecommendation } from "@/utils/mockData";

export default {
  name: "SystemHome",
  data() {
    return {
      loading: true,
      resultLoading: false,
      usingMockData: false,
      farmLandList: [],
      showResult: false,
      currentLand: {},
      cropList: [],
      cropCount: 0,
      matchDegree: null,
      recommendReason: "",
      // 分页配置
      pagination: {
        currentPage: 1,
        pageSize: 10
      }
    };
  },
  computed: {
    // 计算当前页的数据
    paginatedData() {
      const start = (this.pagination.currentPage - 1) * this.pagination.pageSize;
      const end = start + this.pagination.pageSize;
      return this.farmLandList.slice(start, end);
    }
  },
  mounted() {
    this.getFarmLandList();
    this.getCropCount();
  },
  methods: {
    // 获取作物数量
    getCropCount() {
      this.$axios.get("/crop/list")
        .then(res => {
          if (res.data.code === 200 && res.data.data) {
            this.cropCount = res.data.data.length;
          } else {
            this.cropCount = mockCropList.length;
          }
        })
        .catch(() => {
          this.cropCount = mockCropList.length;
        });
    },

    // 获取所有耕地数据
    getFarmLandList() {
      this.loading = true;
      console.log('开始获取耕地数据');
      this.$axios
        .get("/farmLand/list")
        .then(res => {
          console.log('获取耕地数据成功', res);
          this.loading = false;
          if (res.data.code === 200 && res.data.data && res.data.data.length > 0) {
            console.log('耕地数据', res.data.data);
            this.farmLandList = res.data.data;
            this.usingMockData = false;
          } else {
            this.loadMockData();
          }
        })
        .catch(err => {
          console.error('获取耕地数据失败，使用模拟数据', err);
          this.loading = false;
          this.loadMockData();
        });
    },

    // 加载模拟数据
    loadMockData() {
      this.usingMockData = true;
      this.farmLandList = mockFarmLandList;
      this.cropCount = mockCropList.length;
    },

    // 点击耕地行，获取作物推荐
    getRecommend(row) {
      this.showResult = false;
      this.resultLoading = true;
      this.currentLand = { ...row };
      this.matchDegree = null;
      this.recommendReason = "";

      if (this.usingMockData) {
        // 使用模拟数据
        setTimeout(() => {
          const result = getMockRecommendation(row.landCode);
          this.resultLoading = false;
          if (result) {
            this.showResult = true;
            this.currentLand.clusterLabel = result.clusterLabel;
            this.cropList = result.adaptCrops;
            this.$message.success("推荐成功（模拟数据）");
          } else {
            this.$message.error("未找到该耕地的推荐数据");
          }
        }, 500);
        return;
      }

      this.$axios
        .get(`/farmLand/recommendCrop?landCode=${row.landCode}`)
        .then(res => {
          this.resultLoading = false;
          if (res.data.code === 200) {
            this.showResult = true;
            const data = res.data.data;
            this.currentLand.clusterLabel = data.clusterLabel;
            this.cropList = data.adaptCrops || [];
            this.matchDegree = data.matchDegree || null;
            this.recommendReason = data.recommendReason || "";
            this.$message.success("推荐成功");
          } else {
            this.$message.error("推荐失败：" + res.data.msg);
          }
        })
        .catch(err => {
          this.resultLoading = false;
          // 后端失败时使用模拟数据
          const result = getMockRecommendation(row.landCode);
          if (result) {
            this.showResult = true;
            this.currentLand.clusterLabel = result.clusterLabel;
            this.cropList = result.adaptCrops;
            this.usingMockData = true;
            this.$message.warning("后端连接失败，使用模拟数据");
          } else {
            this.$message.error("推荐接口调用失败");
          }
          console.error(err);
        });
    },

    // 表格行样式
    tableRowClassName({ rowIndex }) {
      return rowIndex % 2 === 0 ? "" : "stripe-row";
    },

    // 土壤肥力进度条颜色
    getFertilityColor(value) {
      if (value < 15) return "#f56c6c";
      if (value < 25) return "#e6a23c";
      return "#67c23a";
    },

    // pH值标签类型
    getPhType(value) {
      if (value < 5.5 || value > 8) return "danger";
      if (value < 6 || value > 7.5) return "warning";
      return "success";
    },

    // 滚动到耕地列表
    scrollToFarmland() {
      const farmlandCard = document.querySelector('.data-card');
      if (farmlandCard) {
        farmlandCard.scrollIntoView({ behavior: 'smooth' });
      }
    },

    // 跳转到智能推荐页面
    goToRecommend() {
      this.$router.push('/recommend');
    },

    // 跳转到数据分析页面
    goToAnalysis() {
      this.$router.push('/dashboard');
    },

    // 添加到收藏
    addToFavorite(crop) {
      this.$message.success(`已将 ${crop.cropName} 添加到收藏`);
    },

    // 每页数量改变
    handleSizeChange(val) {
      this.pagination.pageSize = val;
      this.pagination.currentPage = 1;
    },

    // 当前页改变
    handleCurrentChange(val) {
      this.pagination.currentPage = val;
    }
  }
};
</script>

<style scoped>
.home-container {
  padding: 0;
  position: relative;
  overflow: hidden;
}

/* 顶部装饰背景 */
.header-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 280px;
  pointer-events: none;
  z-index: 0;
}

.decoration-circle {
  position: absolute;
  border-radius: 50%;
  opacity: 0.15;
}

.circle-1 {
  width: 300px;
  height: 300px;
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
  top: -100px;
  right: -50px;
}

.circle-2 {
  width: 200px;
  height: 200px;
  background: linear-gradient(135deg, #409EFF 0%, #66b1ff 100%);
  top: -50px;
  left: 10%;
}

.circle-3 {
  width: 150px;
  height: 150px;
  background: linear-gradient(135deg, #e6a23c 0%, #ebb563 100%);
  top: 50px;
  right: 20%;
}

/* 欢迎横幅区域 */
.welcome-banner {
  position: relative;
  background: linear-gradient(135deg, #1a9336 0%, #2ea857 50%, #3ebd5f 100%);
  border-radius: 16px;
  padding: 35px 40px;
  margin-bottom: 25px;
  overflow: hidden;
  box-shadow: 0 8px 25px rgba(26, 147, 54, 0.35);
  z-index: 1;
}

.welcome-banner::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: url("data:image/svg+xml,%3Csvg width='60' height='60' viewBox='0 0 60 60' xmlns='http://www.w3.org/2000/svg'%3E%3Cpath d='M30 5 L35 25 L55 30 L35 35 L30 55 L25 35 L5 30 L25 25 Z' fill='%23ffffff' fill-opacity='0.05'/%3E%3C/svg%3E");
  pointer-events: none;
}

.banner-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: relative;
  z-index: 2;
}

.banner-text {
  flex: 1;
}

.banner-title {
  color: #fff;
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.banner-title i {
  font-size: 36px;
}

.banner-desc {
  color: rgba(255, 255, 255, 0.9);
  font-size: 15px;
  margin-bottom: 25px;
  line-height: 1.6;
}

.banner-stats {
  display: flex;
  gap: 35px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 12px;
  background: rgba(255, 255, 255, 0.15);
  padding: 12px 20px;
  border-radius: 12px;
  backdrop-filter: blur(5px);
}

.stat-icon-wrapper {
  width: 42px;
  height: 42px;
  background: rgba(255, 255, 255, 0.25);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-icon-wrapper i {
  font-size: 22px;
  color: #fff;
}

.stat-detail {
  display: flex;
  flex-direction: column;
}

.stat-number {
  color: #fff;
  font-size: 24px;
  font-weight: 700;
  line-height: 1.2;
}

.stat-label {
  color: rgba(255, 255, 255, 0.85);
  font-size: 13px;
}

.banner-illustration {
  position: relative;
}

.illustration-card {
  width: 120px;
  height: 120px;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  animation: float 3s ease-in-out infinite;
}

.illustration-card i {
  font-size: 60px;
  color: rgba(255, 255, 255, 0.6);
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

/* 快捷操作区域 */
.quick-actions {
  margin-bottom: 25px;
  position: relative;
  z-index: 1;
}

.action-card {
  display: flex;
  align-items: center;
  background: #fff;
  padding: 18px 20px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  border: 1px solid #ebeef5;
}

.action-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.12);
}

.action-icon {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
}

.action-icon.green {
  background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%);
}

.action-icon.green i {
  color: #67c23a;
}

.action-icon.blue {
  background: linear-gradient(135deg, #e3f2fd 0%, #bbdefb 100%);
}

.action-icon.blue i {
  color: #409EFF;
}

.action-icon.orange {
  background: linear-gradient(135deg, #fff3e0 0%, #ffe0b2 100%);
}

.action-icon.orange i {
  color: #e6a23c;
}

.action-icon i {
  font-size: 24px;
}

.action-info {
  flex: 1;
}

.action-info h4 {
  margin: 0 0 4px 0;
  font-size: 15px;
  color: #303133;
}

.action-info p {
  margin: 0;
  font-size: 12px;
  color: #909399;
}

.action-card .arrow {
  color: #c0c4cc;
  font-size: 18px;
}

/* 卡片通用样式 */
.data-card,
.result-card {
  margin-bottom: 20px;
  border-radius: 12px;
  position: relative;
  z-index: 1;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.result-header {
  border-bottom: 1px solid #f0f0f0;
  padding-bottom: 15px;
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

.card-tip {
  color: #909399;
  font-size: 12px;
}

/* 耕地信息卡片 */
.land-info-card {
  background: linear-gradient(135deg, #f5f7fa 0%, #ffffff 100%);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 15px;
  border: 1px solid #ebeef5;
}

.land-info-header {
  display: flex;
  gap: 10px;
  margin-bottom: 15px;
}

.land-details {
  margin: 0;
}

.land-details >>> .el-descriptions-item__label {
  background: #fafafa;
}

.highlight-green {
  color: #67c23a;
  font-weight: 600;
}

.highlight-blue {
  color: #409EFF;
  font-weight: 600;
}

/* 推荐区域 */
.recommend-section {
  margin-top: 10px;
}

.section-title {
  color: #303133;
  font-size: 15px;
  margin-bottom: 15px;
  display: flex;
  align-items: center;
}

.section-title i {
  color: #67c23a;
  margin-right: 8px;
}

.crop-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.crop-item {
  display: flex;
  align-items: center;
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 10px;
  padding: 15px;
  transition: all 0.3s ease;
}

.crop-item:hover {
  border-color: #67c23a;
  box-shadow: 0 4px 12px rgba(103, 194, 58, 0.15);
}

.crop-item.top-crop {
  background: linear-gradient(135deg, #f5f7fa 0%, #ffffff 100%);
  border-left: 4px solid #67c23a;
}

.crop-rank {
  margin-right: 15px;
  min-width: 35px;
}

.rank-badge {
  font-size: 20px;
}

.rank-num {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  background: #f0f2f5;
  border-radius: 50%;
  font-size: 13px;
  color: #606266;
  font-weight: 600;
}

.crop-info {
  flex: 1;
}

.crop-name {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 5px;
  display: flex;
  align-items: center;
}

.crop-name i {
  color: #67c23a;
  margin-right: 6px;
}

.crop-benefit {
  font-size: 13px;
  color: #909399;
}

.benefit-amount {
  color: #f56c6c;
  font-weight: 600;
}

.crop-action {
  margin-left: 10px;
}

/* 空状态卡片 */
.empty-card {
  border-radius: 12px;
  min-height: 400px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.empty-content {
  text-align: center;
  padding: 40px 20px;
}

.empty-icon {
  width: 100px;
  height: 100px;
  background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 25px;
}

.empty-icon i {
  font-size: 48px;
  color: #67c23a;
}

.empty-content h3 {
  color: #303133;
  font-size: 18px;
  margin-bottom: 10px;
}

.empty-content p {
  color: #909399;
  font-size: 14px;
  margin-bottom: 20px;
}

.empty-hint {
  color: #409EFF;
  font-size: 13px;
}

.empty-hint i {
  animation: bounce 1s infinite;
}

/* 加载卡片 */
.loading-card {
  border-radius: 12px;
  min-height: 400px;
}

/* 动画 */
@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-5px); }
}

/* 表格悬浮效果 */
.el-table >>> .el-table__row {
  cursor: pointer;
  transition: background-color 0.2s;
}

.el-table >>> .el-table__row:hover {
  background-color: #f5f7fa !important;
}

/* 分页样式 */
.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.pagination-wrapper >>> .el-pagination {
  font-weight: normal;
}

.pagination-wrapper >>> .el-pagination.is-background .el-pager li:not(.disabled).active {
  background-color: #67c23a;
}

.pagination-wrapper >>> .el-pagination.is-background .el-pager li:not(.disabled):hover {
  color: #67c23a;
}

.suggestion-text {
  cursor: pointer;
  color: #606266;
}

.suggestion-text:hover {
  color: #409EFF;
}
</style>
