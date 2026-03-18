<template>
  <div class="admin-dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-card-blue">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-label">注册用户</div>
              <div class="stat-value">{{ stats.userCount || 0 }}</div>
            </div>
            <div class="stat-icon"><i class="el-icon-s-custom"></i></div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-card-green">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-label">耕地数据</div>
              <div class="stat-value">{{ stats.farmLandCount || 0 }}</div>
            </div>
            <div class="stat-icon"><i class="el-icon-place"></i></div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-card-orange">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-label">作物种类</div>
              <div class="stat-value">{{ stats.cropCount || 0 }}</div>
            </div>
            <div class="stat-icon"><i class="el-icon-cherry"></i></div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-card-red">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-label">种植记录</div>
              <div class="stat-value">{{ stats.plantingCount || 0 }}</div>
            </div>
            <div class="stat-icon"><i class="el-icon-notebook-2"></i></div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <!-- 最近用户活动 -->
      <el-col :span="14">
        <el-card shadow="hover" class="activity-card">
          <div slot="header" class="card-header">
            <span class="card-title"><i class="el-icon-view"></i> 最近用户活动</span>
            <el-button type="text" @click="$router.push('/admin/activity')">查看更多</el-button>
          </div>
          <el-timeline v-if="recentActivities.length > 0">
            <el-timeline-item
              v-for="(item, index) in recentActivities"
              :key="index"
              :type="item.type"
              :timestamp="item.time"
              placement="top"
            >
              <el-card shadow="never" class="timeline-card">
                <div class="activity-item">
                  <el-tag :type="item.tagType" size="mini" style="margin-right: 8px;">{{ item.action }}</el-tag>
                  <span class="activity-user">{{ item.nickname }}</span>
                  <span class="activity-desc">{{ item.desc }}</span>
                </div>
              </el-card>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="暂无活动记录" :image-size="80"></el-empty>
        </el-card>
      </el-col>

      <!-- 种植状态分布 -->
      <el-col :span="10">
        <el-card shadow="hover">
          <div slot="header" class="card-header">
            <span class="card-title"><i class="el-icon-data-analysis"></i> 种植状态分布</span>
          </div>
          <div v-if="plantingStatusList.length > 0">
            <div v-for="item in plantingStatusList" :key="item.status" class="status-item">
              <div class="status-label">
                <el-tag :type="getStatusType(item.status)" size="small">{{ getStatusName(item.status) }}</el-tag>
              </div>
              <el-progress
                :percentage="Math.round((item.count / totalPlanting) * 100)"
                :color="getStatusColor(item.status)"
                :stroke-width="16"
                :text-inside="true"
                style="flex: 1; margin: 0 12px;"
              ></el-progress>
              <span class="status-count">{{ item.count }}条</span>
            </div>
          </div>
          <el-empty v-else description="暂无数据" :image-size="60"></el-empty>
        </el-card>

        <!-- 反馈概览 -->
        <el-card shadow="hover" style="margin-top: 20px;">
          <div slot="header" class="card-header">
            <span class="card-title"><i class="el-icon-chat-dot-round"></i> 反馈概览</span>
          </div>
          <el-descriptions :column="1" border size="small">
            <el-descriptions-item label="总反馈数">
              <span style="font-weight: bold; color: #409EFF;">{{ feedbackStats.totalCount || 0 }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="平均评分">
              <el-rate :value="Number(feedbackStats.avgRating) || 0" disabled show-score
                :colors="['#99A9BF', '#F7BA2A', '#FF9900']"
                style="display: inline-block;"></el-rate>
            </el-descriptions-item>
          </el-descriptions>
          <!-- 作物评分排行 -->
          <div style="margin-top: 16px;">
            <div class="rank-title">作物评分排行</div>
            <div v-for="(item, idx) in cropRatingRank.slice(0, 5)" :key="idx" class="rank-item">
              <el-tag :type="idx === 0 ? 'danger' : idx === 1 ? 'warning' : 'info'" effect="dark" size="mini" style="margin-right: 8px;">
                {{ idx + 1 }}
              </el-tag>
              <span class="rank-name">{{ item.cropName }}</span>
              <el-rate :value="Number(item.avgRating) || 0" disabled :colors="['#99A9BF', '#F7BA2A', '#FF9900']"
                style="display: inline-block; margin-left: auto;"></el-rate>
              <span class="rank-count">({{ item.feedbackCount }}条)</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
export default {
  name: "AdminDashboard",
  data() {
    return {
      stats: {},
      recentActivities: [],
      plantingStatusList: [],
      totalPlanting: 0,
      feedbackStats: {},
      cropRatingRank: []
    };
  },
  mounted() {
    this.loadDashboard();
    this.loadRecentActivities();
    this.loadPlantingStatus();
    this.loadFeedbackStats();
  },
  methods: {
    async loadDashboard() {
      try {
        const [userRes, landRes, cropRes] = await Promise.all([
          this.$axios.get("/user/list", { params: { pageNum: 1, pageSize: 1 } }),
          this.$axios.get("/farmLand/list"),
          this.$axios.get("/crop/list")
        ]);
        this.stats = {
          userCount: userRes.data.code === 200 ? (userRes.data.data.total || 0) : 0,
          farmLandCount: landRes.data.code === 200 ? (landRes.data.data || []).length : 0,
          cropCount: cropRes.data.code === 200 ? (cropRes.data.data || []).length : 0,
          plantingCount: 0
        };
      } catch (e) { console.error(e); }
    },
    async loadRecentActivities() {
      try {
        const [plantingRes, feedbackRes] = await Promise.all([
          this.$axios.get("/planting/list", { params: { pageNum: 1, pageSize: 10 } }),
          this.$axios.get("/feedback/list", { params: { pageNum: 1, pageSize: 10 } })
        ]);
        const activities = [];
        if (plantingRes.data.code === 200) {
          const records = plantingRes.data.data.records || [];
          this.stats.plantingCount = plantingRes.data.data.total || records.length;
          records.forEach(r => {
            activities.push({
              type: r.status === 'HARVESTED' ? 'success' : r.status === 'GROWING' ? 'primary' : 'warning',
              tagType: r.status === 'HARVESTED' ? 'success' : r.status === 'GROWING' ? '' : 'warning',
              action: this.getStatusName(r.status),
              nickname: r.nickname || ('用户' + r.userId),
              desc: '在耕地 ' + r.farmLandCode + ' 种植 ' + (r.cropName || ''),
              time: r.createTime || ''
            });
          });
        }
        if (feedbackRes.data.code === 200) {
          const feedbacks = feedbackRes.data.data.records || [];
          feedbacks.forEach(f => {
            activities.push({
              type: 'info',
              tagType: 'info',
              action: '反馈评分',
              nickname: f.nickname || ('用户' + f.userId),
              desc: '对 ' + (f.cropName || '') + ' 评分 ' + f.rating + ' 星',
              time: f.createTime || ''
            });
          });
        }
        activities.sort((a, b) => (b.time || '').localeCompare(a.time || ''));
        this.recentActivities = activities.slice(0, 10);
      } catch (e) { console.error(e); }
    },
    async loadPlantingStatus() {
      try {
        const res = await this.$axios.get("/planting/countByStatus");
        if (res.data.code === 200) {
          this.plantingStatusList = res.data.data || [];
          this.totalPlanting = this.plantingStatusList.reduce((sum, i) => sum + (i.count || 0), 0);
        }
      } catch (e) { console.error(e); }
    },
    async loadFeedbackStats() {
      try {
        const [statsRes, rankRes] = await Promise.all([
          this.$axios.get("/feedback/stats"),
          this.$axios.get("/feedback/cropRatingRank")
        ]);
        if (statsRes.data.code === 200) this.feedbackStats = statsRes.data.data || {};
        if (rankRes.data.code === 200) this.cropRatingRank = rankRes.data.data || [];
      } catch (e) { console.error(e); }
    },
    getStatusName(s) {
      return { PLANNED: '计划中', GROWING: '生长中', HARVESTED: '已收获' }[s] || s;
    },
    getStatusType(s) {
      return { PLANNED: 'warning', GROWING: '', HARVESTED: 'success' }[s] || 'info';
    },
    getStatusColor(s) {
      return { PLANNED: '#e6a23c', GROWING: '#409EFF', HARVESTED: '#67c23a' }[s] || '#909399';
    }
  }
};
</script>

<style scoped>
.stat-row { margin-bottom: 0; }

.stat-card { border-radius: 12px; border: none; }
.stat-card-blue { background: linear-gradient(135deg, #667eea, #764ba2); }
.stat-card-green { background: linear-gradient(135deg, #43e97b, #38f9d7); }
.stat-card-orange { background: linear-gradient(135deg, #f093fb, #f5576c); }
.stat-card-red { background: linear-gradient(135deg, #fa709a, #fee140); }

.stat-content { display: flex; justify-content: space-between; align-items: center; }
.stat-info { color: #fff; }
.stat-label { font-size: 14px; opacity: 0.9; margin-bottom: 8px; }
.stat-value { font-size: 32px; font-weight: bold; }
.stat-icon { font-size: 48px; color: rgba(255,255,255,0.3); }

.card-header { display: flex; justify-content: space-between; align-items: center; }
.card-title { font-weight: bold; font-size: 16px; color: #303133; }
.card-title i { margin-right: 8px; color: #409EFF; }

.activity-card { min-height: 400px; }
.timeline-card { padding: 0; }
.timeline-card >>> .el-card__body { padding: 10px 15px; }
.activity-item { display: flex; align-items: center; font-size: 13px; }
.activity-user { font-weight: bold; color: #303133; margin-right: 8px; }
.activity-desc { color: #606266; }

.status-item { display: flex; align-items: center; margin-bottom: 16px; }
.status-label { width: 70px; }
.status-count { font-size: 13px; color: #909399; min-width: 50px; text-align: right; }

.rank-title { font-size: 14px; color: #606266; font-weight: bold; margin-bottom: 12px; }
.rank-item { display: flex; align-items: center; margin-bottom: 10px; font-size: 13px; }
.rank-name { color: #303133; min-width: 50px; }
.rank-count { color: #909399; font-size: 12px; margin-left: 8px; }
</style>
