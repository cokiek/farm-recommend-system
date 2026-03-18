<template>
  <div class="admin-logs">
    <div class="page-header">
      <h2><i class="el-icon-document"></i> 系统日志</h2>
      <p>仅管理员可见，用于排查网站 Bug、查看 AI 助手请求与输出等</p>
    </div>

    <el-card shadow="hover">
      <div class="toolbar">
        <el-form :inline="true" size="small">
          <el-form-item label="级别">
            <el-select v-model="filters.level" placeholder="全部" clearable style="width: 100px">
              <el-option label="INFO" value="INFO" />
              <el-option label="WARN" value="WARN" />
              <el-option label="ERROR" value="ERROR" />
              <el-option label="DEBUG" value="DEBUG" />
            </el-select>
          </el-form-item>
          <el-form-item label="模块">
            <el-select v-model="filters.module" placeholder="全部" clearable style="width: 120px">
              <el-option label="AI" value="AI" />
              <el-option label="AUTH" value="AUTH" />
              <el-option label="ANALYSIS" value="ANALYSIS" />
              <el-option label="SYS" value="SYS" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="el-icon-search" @click="loadLogs">查询</el-button>
            <el-button icon="el-icon-refresh" @click="resetAndLoad">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table
        v-loading="loading"
        :data="logs"
        border
        stripe
        style="width: 100%"
        :default-expand-all="false"
      >
        <el-table-column type="expand">
          <template slot-scope="props">
            <div class="log-detail">{{ props.row.detail || '—' }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="time" label="时间" width="175">
          <template slot-scope="scope">
            {{ formatTime(scope.row.time) }}
          </template>
        </el-table-column>
        <el-table-column prop="level" label="级别" width="80">
          <template slot-scope="scope">
            <el-tag :type="levelTagType(scope.row.level)" size="small">{{ scope.row.level }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="module" label="模块" width="90" />
        <el-table-column prop="message" label="描述" min-width="200" show-overflow-tooltip />
      </el-table>

      <el-pagination
        class="pagination"
        :current-page="page"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="pageSize"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </el-card>
  </div>
</template>

<script>
import { getAdminLogs } from '@/api/analysis'

export default {
  name: 'AdminLogs',
  data() {
    return {
      loading: false,
      logs: [],
      total: 0,
      page: 1,
      pageSize: 20,
      filters: {
        level: '',
        module: ''
      }
    }
  },
  created() {
    this.loadLogs()
  },
  methods: {
    loadLogs() {
      this.loading = true
      getAdminLogs({
        page: this.page,
        pageSize: this.pageSize,
        level: this.filters.level || undefined,
        module: this.filters.module || undefined
      })
        .then(res => {
          if (res.data && res.data.code === 200 && res.data.data) {
            this.logs = res.data.data.list || []
            this.total = res.data.data.total || 0
          } else {
            this.$message.error(res.data?.msg || '获取日志失败')
          }
        })
        .catch(err => {
          this.$message.error(err.response?.data?.msg || err.message || '获取日志失败')
          this.logs = []
          this.total = 0
        })
        .finally(() => {
          this.loading = false
        })
    },
    resetAndLoad() {
      this.filters.level = ''
      this.filters.module = ''
      this.page = 1
      this.loadLogs()
    },
    handleSizeChange(val) {
      this.pageSize = val
      this.page = 1
      this.loadLogs()
    },
    handlePageChange(val) {
      this.page = val
      this.loadLogs()
    },
    formatTime(t) {
      if (!t) return '—'
      if (typeof t === 'string') return t
      const d = new Date(t)
      return isNaN(d.getTime()) ? String(t) : d.toLocaleString('zh-CN')
    },
    levelTagType(level) {
      const map = { INFO: 'primary', WARN: 'warning', ERROR: 'danger', DEBUG: 'info' }
      return map[level] || 'info'
    }
  }
}
</script>

<style scoped>
.admin-logs {
  padding: 0;
}
.page-header {
  margin-bottom: 20px;
}
.page-header h2 {
  margin: 0 0 8px 0;
  font-size: 20px;
  color: #303133;
}
.page-header p {
  margin: 0;
  font-size: 13px;
  color: #909399;
}
.toolbar {
  margin-bottom: 16px;
}
.log-detail {
  padding: 12px;
  background: #f5f7fa;
  border-radius: 4px;
  font-size: 12px;
  color: #606266;
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 300px;
  overflow-y: auto;
}
.pagination {
  margin-top: 16px;
  text-align: right;
}
</style>
