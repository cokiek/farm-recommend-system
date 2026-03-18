<template>
  <div class="favorite-container">
    <el-card shadow="hover" class="table-card">
      <div slot="header" class="card-header">
        <span class="card-title"><i class="el-icon-star-on"></i> 我的收藏</span>
        <span class="card-info">共 {{ total }} 条收藏</span>
      </div>
      <el-table :data="tableData" border stripe v-loading="loading" empty-text="暂无收藏"
        :header-cell-style="{ background: '#f5f7fa', color: '#606266', fontWeight: 'bold' }">
        <el-table-column prop="farmLandCode" label="耕地编号" align="center" width="120" />
        <el-table-column prop="cropName" label="作物名称" align="center" width="120">
          <template slot-scope="scope">
            <span style="font-weight: bold; color: #67c23a;">
              <i class="el-icon-cherry"></i> {{ scope.row.cropName || '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="note" label="备注" show-overflow-tooltip />
        <el-table-column prop="createTime" label="收藏时间" align="center" width="170" />
        <el-table-column label="操作" align="center" width="120">
          <template slot-scope="scope">
            <el-button size="mini" type="danger" icon="el-icon-delete" @click="handleDelete(scope.row)">取消</el-button>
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
  </div>
</template>

<script>
export default {
  name: "MyFavorite",
  data() {
    return {
      loading: false,
      tableData: [],
      total: 0,
      pageNum: 1,
      pageSize: 10
    };
  },
  mounted() {
    this.loadData();
  },
  methods: {
    async loadData() {
      this.loading = true;
      try {
        const res = await this.$axios.get("/favorite/page", {
          params: { pageNum: this.pageNum, pageSize: this.pageSize }
        });
        if (res.data.code === 200) {
          this.tableData = res.data.data.records || [];
          this.total = res.data.data.total || 0;
        }
      } catch (e) {
        this.$message.error("加载收藏列表失败");
      } finally {
        this.loading = false;
      }
    },
    async handleDelete(row) {
      try {
        await this.$confirm("确定取消收藏吗？", "提示", { type: "warning" });
        const res = await this.$axios.delete("/favorite/delete/" + row.id);
        if (res.data.code === 200) {
          this.$message.success("已取消收藏");
          this.loadData();
        } else {
          this.$message.error(res.data.msg || "操作失败");
        }
      } catch (e) {
        if (e !== "cancel") this.$message.error("操作失败");
      }
    },
    handlePageChange(val) {
      this.pageNum = val;
      this.loadData();
    },
    handleSizeChange(val) {
      this.pageSize = val;
      this.pageNum = 1;
      this.loadData();
    }
  }
};
</script>

<style scoped>
.table-card { border-radius: 12px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.card-title { font-weight: bold; font-size: 16px; color: #303133; }
.card-title i { margin-right: 8px; color: #E6A23C; }
.card-info { color: #909399; font-size: 14px; }
</style>
