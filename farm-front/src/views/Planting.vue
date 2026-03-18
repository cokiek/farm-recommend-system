<template>
  <div class="planting-container">
    <el-card shadow="hover" class="search-card">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-select v-model="statusFilter" placeholder="按状态筛选" clearable style="width: 100%;" @change="loadData">
            <el-option label="计划中" value="PLANNED"></el-option>
            <el-option label="生长中" value="GROWING"></el-option>
            <el-option label="已收获" value="HARVESTED"></el-option>
          </el-select>
        </el-col>
        <el-col :span="10"></el-col>
        <el-col :span="8" style="text-align: right;">
          <el-button type="primary" icon="el-icon-plus" @click="openDialog(null)">新增记录</el-button>
        </el-col>
      </el-row>
    </el-card>

    <el-card shadow="hover" class="table-card" style="margin-top: 20px;">
      <div slot="header" class="card-header">
        <span class="card-title"><i class="el-icon-notebook-2"></i> 种植记录</span>
        <span class="card-info">共 {{ total }} 条记录</span>
      </div>
      <el-table :data="tableData" border stripe v-loading="loading"
        :header-cell-style="{ background: '#f5f7fa', color: '#606266', fontWeight: 'bold' }">
        <el-table-column prop="cropName" label="作物" align="center" width="100" />
        <el-table-column prop="farmLandCode" label="耕地编号" align="center" width="110" />
        <el-table-column prop="plantingDate" label="播种日期" align="center" width="120" />
        <el-table-column prop="harvestDate" label="收获日期" align="center" width="120" />
        <el-table-column prop="actualYield" label="产量(kg/亩)" align="center" width="110" />
        <el-table-column prop="status" label="状态" align="center" width="100">
          <template slot-scope="scope">
            <el-tag :type="statusTagType(scope.row.status)">{{ statusLabel(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="note" label="备注" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" align="center" width="170" />
        <el-table-column label="操作" align="center" width="140" fixed="right">
          <template slot-scope="scope">
            <div class="action-buttons">
              <el-button size="small" type="primary" icon="el-icon-edit" @click="openDialog(scope.row)">编辑</el-button>
              <el-button size="small" type="danger" icon="el-icon-delete" @click="handleDelete(scope.row)">删除</el-button>
            </div>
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

    <!-- 新增/编辑对话框 -->
    <el-dialog :title="isEdit ? '编辑记录' : '新增记录'" :visible.sync="dialogVisible" width="500px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="耕地编号" prop="farmLandCode">
          <el-input v-model="form.farmLandCode" :disabled="isEdit" placeholder="如 FL001"></el-input>
        </el-form-item>
        <el-form-item label="作物ID" prop="cropId">
          <el-input-number v-model="form.cropId" :min="1" :disabled="isEdit" style="width: 100%;"></el-input-number>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" style="width: 100%;">
            <el-option label="计划中" value="PLANNED"></el-option>
            <el-option label="生长中" value="GROWING"></el-option>
            <el-option label="已收获" value="HARVESTED"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="播种日期">
          <el-date-picker v-model="form.plantingDate" type="date" value-format="yyyy-MM-dd" style="width: 100%;"></el-date-picker>
        </el-form-item>
        <el-form-item label="收获日期">
          <el-date-picker v-model="form.harvestDate" type="date" value-format="yyyy-MM-dd" style="width: 100%;"></el-date-picker>
        </el-form-item>
        <el-form-item label="实际产量">
          <el-input-number v-model="form.actualYield" :min="0" :precision="1" style="width: 100%;"></el-input-number>
        </el-form-item>
        <el-form-item label="备注">
          <el-input type="textarea" v-model="form.note" :rows="2"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "PlantingRecord",
  data() {
    return {
      loading: false,
      submitLoading: false,
      tableData: [],
      total: 0,
      pageNum: 1,
      pageSize: 10,
      statusFilter: "",
      dialogVisible: false,
      isEdit: false,
      form: {},
      rules: {
        farmLandCode: [{ required: true, message: "请输入耕地编号", trigger: "blur" }],
        cropId: [{ required: true, message: "请输入作物ID", trigger: "blur" }],
        status: [{ required: true, message: "请选择状态", trigger: "change" }]
      }
    };
  },
  mounted() {
    this.loadData();
  },
  methods: {
    statusLabel(s) {
      return { PLANNED: "计划中", GROWING: "生长中", HARVESTED: "已收获" }[s] || s;
    },
    statusTagType(s) {
      return { PLANNED: "info", GROWING: "warning", HARVESTED: "success" }[s] || "";
    },
    async loadData() {
      this.loading = true;
      try {
        const res = await this.$axios.get("/planting/page", {
          params: { pageNum: this.pageNum, pageSize: this.pageSize, status: this.statusFilter }
        });
        if (res.data.code === 200) {
          this.tableData = res.data.data.records || [];
          this.total = res.data.data.total || 0;
        }
      } catch (e) {
        this.$message.error("加载种植记录失败");
      } finally {
        this.loading = false;
      }
    },
    openDialog(row) {
      this.isEdit = !!row;
      this.form = row ? { ...row } : { status: "PLANNED" };
      this.dialogVisible = true;
      this.$nextTick(() => {
        this.$refs.formRef && this.$refs.formRef.clearValidate();
      });
    },
    async handleSubmit() {
      this.$refs.formRef.validate(async valid => {
        if (!valid) return;
        this.submitLoading = true;
        try {
          let res;
          if (this.isEdit) {
            res = await this.$axios.put("/planting/update", this.form);
          } else {
            res = await this.$axios.post("/planting/add", this.form);
          }
          if (res.data.code === 200) {
            this.$message.success(this.isEdit ? "更新成功" : "新增成功");
            this.dialogVisible = false;
            this.loadData();
          } else {
            this.$message.error(res.data.msg || "操作失败");
          }
        } catch (e) {
          this.$message.error("操作失败");
        } finally {
          this.submitLoading = false;
        }
      });
    },
    async handleDelete(row) {
      try {
        await this.$confirm("确定删除该记录？", "提示", { type: "warning" });
        const res = await this.$axios.delete("/planting/delete/" + row.id);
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
.card-header { display: flex; justify-content: space-between; align-items: center; }
.card-title { font-weight: bold; font-size: 16px; color: #303133; }
.card-title i { margin-right: 8px; color: #409EFF; }
.card-info { color: #909399; font-size: 14px; }
.action-buttons {
  display: flex;
  justify-content: center;
  gap: 8px;
}
.action-buttons .el-button {
  padding: 6px 12px;
  font-size: 12px;
}
</style>
