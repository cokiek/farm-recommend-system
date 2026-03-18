<template>
  <div class="user-manage-container">
    <el-card shadow="hover" class="search-card">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-input v-model="keyword" placeholder="搜索用户名/昵称" clearable prefix-icon="el-icon-search"
            @keyup.enter.native="loadData"></el-input>
        </el-col>
        <el-col :span="6">
          <div class="button-group">
            <el-button type="primary" icon="el-icon-search" @click="loadData">查询</el-button>
            <el-button icon="el-icon-refresh" @click="keyword = ''; loadData()">重置</el-button>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-card shadow="hover" class="table-card" style="margin-top: 20px;">
      <div slot="header" class="card-header">
        <span class="card-title"><i class="el-icon-s-custom"></i> 用户管理</span>
        <span class="card-info">共 {{ total }} 个用户</span>
      </div>
      <el-table :data="tableData" border stripe v-loading="loading"
        :header-cell-style="{ background: '#f5f7fa', color: '#606266', fontWeight: 'bold' }">
        <el-table-column prop="id" label="ID" align="center" width="60" />
        <el-table-column prop="username" label="用户名" align="center" width="120" />
        <el-table-column prop="nickname" label="昵称" align="center" width="120" />
        <el-table-column prop="phone" label="手机号" align="center" width="130" />
        <el-table-column prop="email" label="邮箱" align="center" width="180" />
        <el-table-column prop="role" label="角色" align="center" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.role === 'ADMIN' ? 'danger' : 'success'" size="small">
              {{ scope.row.role === 'ADMIN' ? '管理员' : '农户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" align="center" width="80">
          <template slot-scope="scope">
            <el-switch
              :value="scope.row.status === 1"
              active-color="#13ce66"
              inactive-color="#ff4949"
              @change="handleStatusChange(scope.row)"
            ></el-switch>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" align="center" width="170" />
        <el-table-column label="操作" align="center" width="120" fixed="right">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" icon="el-icon-edit" @click="openEdit(scope.row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="margin-top: 16px; text-align: right;">
        <el-pagination
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
          :current-page="pageNum"
          :page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
        ></el-pagination>
      </div>
    </el-card>

    <!-- 编辑用户对话框 -->
    <el-dialog title="编辑用户" :visible.sync="editDialogVisible" width="450px" :close-on-click-modal="false">
      <el-form ref="editFormRef" :model="editForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input :value="editForm.username" disabled></el-input>
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname"></el-input>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone"></el-input>
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="editForm.email"></el-input>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="editForm.role" style="width: 100%;">
            <el-option label="管理员" value="ADMIN"></el-option>
            <el-option label="农户" value="FARMER"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="editLoading" @click="handleEditSubmit">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "UserManage",
  data() {
    return {
      loading: false,
      editLoading: false,
      tableData: [],
      total: 0,
      pageNum: 1,
      pageSize: 10,
      keyword: "",
      editDialogVisible: false,
      editForm: {}
    };
  },
  mounted() {
    this.loadData();
  },
  methods: {
    async loadData() {
      this.loading = true;
      try {
        const res = await this.$axios.get("/user/list", {
          params: { pageNum: this.pageNum, pageSize: this.pageSize, keyword: this.keyword }
        });
        if (res.data.code === 200) {
          this.tableData = res.data.data.records || [];
          this.total = res.data.data.total || 0;
        }
      } catch (e) {
        this.$message.error("加载用户列表失败");
      } finally {
        this.loading = false;
      }
    },
    openEdit(row) {
      this.editForm = { ...row };
      this.editDialogVisible = true;
    },
    async handleEditSubmit() {
      this.editLoading = true;
      try {
        const res = await this.$axios.put("/user/update", this.editForm);
        if (res.data.code === 200) {
          this.$message.success("更新成功");
          this.editDialogVisible = false;
          this.loadData();
        } else {
          this.$message.error(res.data.msg || "更新失败");
        }
      } catch (e) {
        this.$message.error("更新失败");
      } finally {
        this.editLoading = false;
      }
    },
    async handleStatusChange(row) {
      const newStatus = row.status === 1 ? 0 : 1;
      try {
        const res = await this.$axios.put("/user/status", null, {
          params: { userId: row.id, status: newStatus }
        });
        if (res.data.code === 200) {
          this.$message.success(newStatus === 1 ? "已启用" : "已禁用");
          this.loadData();
        } else {
          this.$message.error(res.data.msg || "操作失败");
        }
      } catch (e) {
        this.$message.error("操作失败");
      }
    },
    handlePageChange(val) { this.pageNum = val; this.loadData(); },
    handleSizeChange(val) { this.pageSize = val; this.pageNum = 1; this.loadData(); }
  }
};
</script>

<style scoped>
.search-card, .table-card { border-radius: 12px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.card-title { font-weight: bold; font-size: 16px; color: #303133; }
.card-title i { margin-right: 8px; color: #409EFF; }
.card-info { color: #909399; font-size: 14px; }
.button-group {
  display: flex;
  gap: 10px;
}
</style>
