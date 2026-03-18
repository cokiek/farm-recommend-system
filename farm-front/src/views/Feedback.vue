<template>
  <div class="feedback-container">
    <el-card shadow="hover" class="search-card">
      <el-row :gutter="20">
        <el-col :span="16">
          <span style="font-weight: bold; font-size: 16px;"><i class="el-icon-chat-dot-round" style="color: #409EFF;"></i> 推荐反馈</span>
        </el-col>
        <el-col :span="8" style="text-align: right;">
          <el-button type="primary" icon="el-icon-plus" @click="openDialog">提交反馈</el-button>
        </el-col>
      </el-row>
    </el-card>

    <el-card shadow="hover" class="table-card" style="margin-top: 20px;">
      <el-table :data="tableData" border stripe v-loading="loading"
        :header-cell-style="{ background: '#f5f7fa', color: '#606266', fontWeight: 'bold' }">
        <el-table-column prop="cropName" label="作物" align="center" width="100" />
        <el-table-column prop="farmLandCode" label="耕地编号" align="center" width="110" />
        <el-table-column prop="rating" label="评分" align="center" width="140">
          <template slot-scope="scope">
            <el-rate v-model="scope.row.rating" disabled></el-rate>
          </template>
        </el-table-column>
        <el-table-column prop="comment" label="评价" show-overflow-tooltip />
        <el-table-column prop="actualYield" label="实际产量(kg/亩)" align="center" width="140" />
        <el-table-column prop="nickname" label="用户" align="center" width="100" />
        <el-table-column prop="createTime" label="时间" align="center" width="170" />
        <el-table-column label="操作" align="center" width="100">
          <template slot-scope="scope">
            <el-button size="mini" type="danger" icon="el-icon-delete" @click="handleDelete(scope.row)">删除</el-button>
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

    <!-- 新增反馈对话框 -->
    <el-dialog title="提交反馈" :visible.sync="dialogVisible" width="500px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="耕地编号" prop="farmLandCode">
          <el-input v-model="form.farmLandCode" placeholder="如 FL001"></el-input>
        </el-form-item>
        <el-form-item label="作物ID" prop="cropId">
          <el-input-number v-model="form.cropId" :min="1" style="width: 100%;"></el-input-number>
        </el-form-item>
        <el-form-item label="评分" prop="rating">
          <el-rate v-model="form.rating"></el-rate>
        </el-form-item>
        <el-form-item label="评价">
          <el-input type="textarea" v-model="form.comment" :rows="3" placeholder="请输入您的评价"></el-input>
        </el-form-item>
        <el-form-item label="实际产量">
          <el-input-number v-model="form.actualYield" :min="0" :precision="1" style="width: 100%;"></el-input-number>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">提交</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "RecommendFeedback",
  data() {
    return {
      loading: false,
      submitLoading: false,
      tableData: [],
      total: 0,
      pageNum: 1,
      pageSize: 10,
      dialogVisible: false,
      form: { rating: 3 },
      rules: {
        farmLandCode: [{ required: true, message: "请输入耕地编号", trigger: "blur" }],
        cropId: [{ required: true, message: "请输入作物ID", trigger: "blur" }],
        rating: [{ required: true, message: "请评分", trigger: "change" }]
      }
    };
  },
  mounted() {
    this.loadData();
  },
  methods: {
    async loadData() {
      this.loading = true;
      try {
        const res = await this.$axios.get("/feedback/list", {
          params: { pageNum: this.pageNum, pageSize: this.pageSize }
        });
        if (res.data.code === 200) {
          this.tableData = res.data.data.records || [];
          this.total = res.data.data.total || 0;
        }
      } catch (e) {
        this.$message.error("加载反馈列表失败");
      } finally {
        this.loading = false;
      }
    },
    openDialog() {
      this.form = { rating: 3 };
      this.dialogVisible = true;
    },
    async handleSubmit() {
      this.$refs.formRef.validate(async valid => {
        if (!valid) return;
        this.submitLoading = true;
        try {
          const res = await this.$axios.post("/feedback/add", this.form);
          if (res.data.code === 200) {
            this.$message.success("反馈提交成功");
            this.dialogVisible = false;
            this.loadData();
          } else {
            this.$message.error(res.data.msg || "提交失败");
          }
        } catch (e) {
          this.$message.error("提交失败");
        } finally {
          this.submitLoading = false;
        }
      });
    },
    async handleDelete(row) {
      try {
        await this.$confirm("确定删除该反馈？", "提示", { type: "warning" });
        const res = await this.$axios.delete("/feedback/delete/" + row.id);
        if (res.data.code === 200) {
          this.$message.success("删除成功");
          this.loadData();
        }
      } catch (e) {
        if (e !== "cancel") this.$message.error("删除失败");
      }
    },
    handlePageChange(val) { this.pageNum = val; this.loadData(); },
    handleSizeChange(val) { this.pageSize = val; this.pageNum = 1; this.loadData(); }
  }
};
</script>

<style scoped>
.search-card, .table-card { border-radius: 12px; }
</style>
