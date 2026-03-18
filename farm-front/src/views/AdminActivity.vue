<template>
  <div class="activity-monitor">
    <!-- 用户概览 -->
    <el-card shadow="hover" style="margin-bottom: 20px;">
      <div slot="header" class="card-header">
        <span class="card-title"><i class="el-icon-s-custom"></i> 用户活动概览</span>
        <el-button type="primary" size="small" icon="el-icon-refresh" @click="loadAll">刷新数据</el-button>
      </div>
      <el-table :data="userList" border stripe v-loading="userLoading" size="small"
        :header-cell-style="{ background: '#f5f7fa', fontWeight: 'bold' }">
        <el-table-column prop="id" label="ID" width="60" align="center" />
        <el-table-column prop="username" label="用户名" width="110" align="center" />
        <el-table-column prop="nickname" label="昵称" width="100" align="center" />
        <el-table-column prop="role" label="角色" width="90" align="center">
          <template slot-scope="scope">
            <el-tag :type="scope.row.role === 'ADMIN' ? 'danger' : 'success'" size="mini">
              {{ scope.row.role === 'ADMIN' ? '管理员' : '农户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template slot-scope="scope">
            <el-badge is-dot :type="scope.row.status === 1 ? 'success' : 'danger'" style="margin-right: 8px;"></el-badge>
            {{ scope.row.status === 1 ? '正常' : '禁用' }}
          </template>
        </el-table-column>
        <el-table-column label="种植记录" width="100" align="center">
          <template slot-scope="scope">
            <span style="font-weight: bold; color: #409EFF;">{{ getUserPlantingCount(scope.row.id) }}</span> 条
          </template>
        </el-table-column>
        <el-table-column label="反馈记录" width="100" align="center">
          <template slot-scope="scope">
            <span style="font-weight: bold; color: #67c23a;">{{ getUserFeedbackCount(scope.row.id) }}</span> 条
          </template>
        </el-table-column>
        <el-table-column label="收藏数" width="80" align="center">
          <template slot-scope="scope">
            <span style="font-weight: bold; color: #e6a23c;">{{ getUserFavoriteCount(scope.row.id) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="160" align="center" />
        <el-table-column label="操作" width="100" align="center" fixed="right">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" icon="el-icon-view" @click="viewUserDetail(scope.row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="margin-top: 12px; text-align: right;">
        <el-pagination @current-change="handlePageChange" :current-page="pageNum"
          :page-size="pageSize" :total="userTotal" layout="total, prev, pager, next"></el-pagination>
      </div>
    </el-card>

    <!-- 所有种植记录 -->
    <el-card shadow="hover" style="margin-bottom: 20px;">
      <div slot="header" class="card-header">
        <span class="card-title"><i class="el-icon-notebook-2"></i> 全部种植记录</span>
        <span class="card-info">共 {{ plantingTotal }} 条</span>
      </div>
      <el-table :data="plantingList" border stripe v-loading="plantingLoading" size="small"
        :header-cell-style="{ background: '#f0f9eb', color: '#67c23a', fontWeight: 'bold' }">
        <el-table-column prop="nickname" label="用户" width="90" align="center">
          <template slot-scope="scope">
            <span style="font-weight: bold;">{{ scope.row.nickname || ('用户' + scope.row.userId) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="farmLandCode" label="耕地" width="90" align="center" />
        <el-table-column prop="cropName" label="作物" width="90" align="center" />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="mini">{{ getStatusName(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="plantingDate" label="播种日期" width="110" align="center" />
        <el-table-column prop="harvestDate" label="收获日期" width="110" align="center">
          <template slot-scope="scope">{{ scope.row.harvestDate || '-' }}</template>
        </el-table-column>
        <el-table-column prop="actualYield" label="产量(kg/亩)" width="110" align="center">
          <template slot-scope="scope">
            <span v-if="scope.row.actualYield" style="font-weight: bold; color: #f56c6c;">{{ scope.row.actualYield }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="note" label="备注" show-overflow-tooltip />
        <el-table-column prop="createTime" label="记录时间" width="160" align="center" />
      </el-table>
      <div style="margin-top: 12px; text-align: right;">
        <el-pagination @current-change="handlePlantingPage" :current-page="plantingPageNum"
          :page-size="10" :total="plantingTotal" layout="total, prev, pager, next"></el-pagination>
      </div>
    </el-card>

    <!-- 所有反馈记录 -->
    <el-card shadow="hover">
      <div slot="header" class="card-header">
        <span class="card-title"><i class="el-icon-chat-dot-round"></i> 全部反馈记录</span>
        <span class="card-info">共 {{ feedbackTotal }} 条</span>
      </div>
      <el-table :data="feedbackList" border stripe v-loading="feedbackLoading" size="small"
        :header-cell-style="{ background: '#fdf6ec', color: '#e6a23c', fontWeight: 'bold' }">
        <el-table-column prop="nickname" label="用户" width="90" align="center">
          <template slot-scope="scope">
            <span style="font-weight: bold;">{{ scope.row.nickname || ('用户' + scope.row.userId) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="farmLandCode" label="耕地" width="90" align="center" />
        <el-table-column prop="cropName" label="作物" width="90" align="center" />
        <el-table-column prop="rating" label="评分" width="170" align="center">
          <template slot-scope="scope">
            <el-rate :value="scope.row.rating" disabled :colors="['#99A9BF', '#F7BA2A', '#FF9900']"
              style="display: inline-block;"></el-rate>
          </template>
        </el-table-column>
        <el-table-column prop="comment" label="评价内容" show-overflow-tooltip />
        <el-table-column prop="actualYield" label="实际产量" width="100" align="center">
          <template slot-scope="scope">{{ scope.row.actualYield || '-' }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="反馈时间" width="160" align="center" />
      </el-table>
      <div style="margin-top: 12px; text-align: right;">
        <el-pagination @current-change="handleFeedbackPage" :current-page="feedbackPageNum"
          :page-size="10" :total="feedbackTotal" layout="total, prev, pager, next"></el-pagination>
      </div>
    </el-card>

    <!-- 用户详情对话框 -->
    <el-dialog :title="'用户详情 - ' + (selectedUser.nickname || selectedUser.username)" :visible.sync="detailVisible" width="700px">
      <el-descriptions :column="2" border size="small" style="margin-bottom: 16px;">
        <el-descriptions-item label="用户名">{{ selectedUser.username }}</el-descriptions-item>
        <el-descriptions-item label="昵称">{{ selectedUser.nickname || '-' }}</el-descriptions-item>
        <el-descriptions-item label="角色">
          <el-tag :type="selectedUser.role === 'ADMIN' ? 'danger' : 'success'" size="mini">
            {{ selectedUser.role === 'ADMIN' ? '管理员' : '农户' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">{{ selectedUser.status === 1 ? '正常' : '禁用' }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ selectedUser.phone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="注册时间">{{ selectedUser.createTime }}</el-descriptions-item>
      </el-descriptions>

      <el-tabs>
        <el-tab-pane label="种植记录">
          <el-table :data="userPlantingRecords" border stripe size="mini" max-height="300">
            <el-table-column prop="farmLandCode" label="耕地" width="80" align="center" />
            <el-table-column prop="cropName" label="作物" width="80" align="center" />
            <el-table-column prop="status" label="状态" width="80" align="center">
              <template slot-scope="scope">
                <el-tag :type="getStatusType(scope.row.status)" size="mini">{{ getStatusName(scope.row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="plantingDate" label="播种日期" width="100" align="center" />
            <el-table-column prop="actualYield" label="产量" width="80" align="center">
              <template slot-scope="scope">{{ scope.row.actualYield || '-' }}</template>
            </el-table-column>
            <el-table-column prop="note" label="备注" show-overflow-tooltip />
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="反馈记录">
          <el-table :data="userFeedbackRecords" border stripe size="mini" max-height="300">
            <el-table-column prop="cropName" label="作物" width="80" align="center" />
            <el-table-column prop="rating" label="评分" width="150" align="center">
              <template slot-scope="scope">
                <el-rate :value="scope.row.rating" disabled show-score :colors="['#99A9BF', '#F7BA2A', '#FF9900']"
                  style="display: inline-block;"></el-rate>
              </template>
            </el-table-column>
            <el-table-column prop="comment" label="评价" show-overflow-tooltip />
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "AdminActivityMonitor",
  data() {
    return {
      userLoading: false, plantingLoading: false, feedbackLoading: false,
      userList: [], userTotal: 0, pageNum: 1, pageSize: 10,
      plantingList: [], plantingTotal: 0, plantingPageNum: 1,
      feedbackList: [], feedbackTotal: 0, feedbackPageNum: 1,
      userPlantingMap: {}, userFeedbackMap: {}, userFavoriteMap: {},
      detailVisible: false, selectedUser: {},
      userPlantingRecords: [], userFeedbackRecords: []
    };
  },
  mounted() { this.loadAll(); },
  methods: {
    loadAll() {
      this.loadUsers();
      this.loadPlanting();
      this.loadFeedback();
      this.loadUserStats();
    },
    async loadUsers() {
      this.userLoading = true;
      try {
        const res = await this.$axios.get("/user/list", { params: { pageNum: this.pageNum, pageSize: this.pageSize } });
        if (res.data.code === 200) {
          this.userList = res.data.data.records || [];
          this.userTotal = res.data.data.total || 0;
        }
      } catch (e) { console.error(e); } finally { this.userLoading = false; }
    },
    async loadPlanting() {
      this.plantingLoading = true;
      try {
        const res = await this.$axios.get("/planting/list", { params: { pageNum: this.plantingPageNum, pageSize: 10 } });
        if (res.data.code === 200) {
          this.plantingList = res.data.data.records || [];
          this.plantingTotal = res.data.data.total || 0;
        }
      } catch (e) { console.error(e); } finally { this.plantingLoading = false; }
    },
    async loadFeedback() {
      this.feedbackLoading = true;
      try {
        const res = await this.$axios.get("/feedback/list", { params: { pageNum: this.feedbackPageNum, pageSize: 10 } });
        if (res.data.code === 200) {
          this.feedbackList = res.data.data.records || [];
          this.feedbackTotal = res.data.data.total || 0;
        }
      } catch (e) { console.error(e); } finally { this.feedbackLoading = false; }
    },
    async loadUserStats() {
      try {
        // Load all planting and feedback to calculate per-user counts
        const [pRes, fRes] = await Promise.all([
          this.$axios.get("/planting/list", { params: { pageNum: 1, pageSize: 999 } }),
          this.$axios.get("/feedback/list", { params: { pageNum: 1, pageSize: 999 } })
        ]);
        const pMap = {}, fMap = {};
        if (pRes.data.code === 200) {
          (pRes.data.data.records || []).forEach(r => { pMap[r.userId] = (pMap[r.userId] || 0) + 1; });
        }
        if (fRes.data.code === 200) {
          (fRes.data.data.records || []).forEach(r => { fMap[r.userId] = (fMap[r.userId] || 0) + 1; });
        }
        this.userPlantingMap = pMap;
        this.userFeedbackMap = fMap;
      } catch (e) { console.error(e); }
    },
    getUserPlantingCount(userId) { return this.userPlantingMap[userId] || 0; },
    getUserFeedbackCount(userId) { return this.userFeedbackMap[userId] || 0; },
    getUserFavoriteCount(userId) { return this.userFavoriteMap[userId] || 0; },
    async viewUserDetail(user) {
      this.selectedUser = user;
      this.detailVisible = true;
      this.userPlantingRecords = [];
      this.userFeedbackRecords = [];
      try {
        const [pRes, fRes] = await Promise.all([
          this.$axios.get("/planting/list", { params: { pageNum: 1, pageSize: 999 } }),
          this.$axios.get("/feedback/list", { params: { pageNum: 1, pageSize: 999 } })
        ]);
        if (pRes.data.code === 200) {
          this.userPlantingRecords = (pRes.data.data.records || []).filter(r => r.userId === user.id);
        }
        if (fRes.data.code === 200) {
          this.userFeedbackRecords = (fRes.data.data.records || []).filter(r => r.userId === user.id);
        }
      } catch (e) { console.error(e); }
    },
    handlePageChange(val) { this.pageNum = val; this.loadUsers(); },
    handlePlantingPage(val) { this.plantingPageNum = val; this.loadPlanting(); },
    handleFeedbackPage(val) { this.feedbackPageNum = val; this.loadFeedback(); },
    getStatusName(s) { return { PLANNED: '计划中', GROWING: '生长中', HARVESTED: '已收获' }[s] || s; },
    getStatusType(s) { return { PLANNED: 'warning', GROWING: '', HARVESTED: 'success' }[s] || 'info'; }
  }
};
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
.card-title { font-weight: bold; font-size: 16px; color: #303133; }
.card-title i { margin-right: 8px; color: #409EFF; }
.card-info { color: #909399; font-size: 14px; }
</style>
