<template>
  <div class="farmland-container">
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

    <!-- 搜索和操作栏 - 置顶 -->
    <div class="sticky-search-wrapper">
      <el-card shadow="hover" class="search-card">
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12" :md="8" :lg="5">
            <el-input
              v-model="searchForm.landCode"
              placeholder="请输入耕地编号"
              clearable
              prefix-icon="el-icon-search"
            ></el-input>
          </el-col>
          <el-col :xs="24" :sm="12" :md="8" :lg="5">
            <el-select v-model="searchForm.clusterLabel" placeholder="聚类分组" clearable style="width: 100%;">
              <el-option label="全部分组" value=""></el-option>
              <el-option label="中等肥力碱性型 (0)" :value="0"></el-option>
              <el-option label="高肥力高钾型 (1)" :value="1"></el-option>
              <el-option label="低肥力低氮型 (2)" :value="2"></el-option>
              <el-option label="良好肥力均衡型 (3)" :value="3"></el-option>
            </el-select>
          </el-col>
          <el-col :xs="24" :sm="12" :md="8" :lg="6">
            <div class="button-group">
              <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
              <el-button icon="el-icon-refresh" @click="handleReset">重置</el-button>
            </div>
          </el-col>
          <el-col :xs="24" :sm="12" :md="12" :lg="8" style="text-align: right;">
            <el-button type="info" icon="el-icon-top" @click="scrollToTop" title="一键置顶">置顶</el-button>
            <el-button type="success" icon="el-icon-plus" @click="handleAdd">新增耕地</el-button>
            <el-button type="warning" icon="el-icon-s-data" @click="handleCluster" :loading="clusterLoading">
              执行聚类
            </el-button>
          </el-col>
        </el-row>
      </el-card>
    </div>

    <!-- 数据表格 -->
    <el-card shadow="hover" class="table-card">
      <div slot="header" class="card-header">
        <span class="card-title">
          <i class="el-icon-place"></i> 耕地数据管理
        </span>
        <span class="card-info">共 {{ filteredData.length }} 条数据</span>
      </div>
      <el-table
        :data="paginatedData"
        border
        stripe
        v-loading="loading"
        style="width: 100%;"
        :header-cell-style="{ background: '#f5f7fa', color: '#606266', fontWeight: 'bold' }"
        @sort-change="handleSortChange"
      >
        <el-table-column prop="landCode" label="耕地编号" align="center" width="140" sortable="custom" />
        <el-table-column prop="soilFertility" label="土壤肥力(g/kg)" align="center" width="180" sortable="custom">
          <template slot-scope="scope">
            <el-tag :type="getFertilityType(scope.row.soilFertility)" effect="dark">
              {{ scope.row.soilFertility }} g/kg
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="soilPh" label="土壤pH值" align="center" width="140" sortable="custom">
          <template slot-scope="scope">
            <el-tag :type="getPhType(scope.row.soilPh)">{{ scope.row.soilPh }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="rainfall" label="年降水量(mm)" align="center" width="160" sortable="custom">
          <template slot-scope="scope">
            <span><i class="el-icon-heavy-rain" style="color: #409EFF;"></i> {{ scope.row.rainfall }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="sunshine" label="年日照时长(h)" align="center" width="170" sortable="custom">
          <template slot-scope="scope">
            <span><i class="el-icon-sunny" style="color: #E6A23C;"></i> {{ scope.row.sunshine }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="nitrogen" label="氮(mg/kg)" align="center" width="130" sortable="custom" />
        <el-table-column prop="phosphorus" label="磷(mg/kg)" align="center" width="130" sortable="custom" />
        <el-table-column prop="potassium" label="钾(mg/kg)" align="center" width="130" sortable="custom" />
        <el-table-column prop="soilTexture" label="土壤质地" align="center" width="120">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.soilTexture" size="small">{{ scope.row.soilTexture }}</el-tag>
            <span v-else style="color: #c0c4cc;">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="avgTemperature" label="均温(℃)" align="center" width="120" sortable="custom" />
        <el-table-column prop="frostFreePeriod" label="无霜期(天)" align="center" width="130" sortable="custom" />
        <el-table-column prop="clusterLabel" label="聚类分组" align="center" width="160">
          <template slot-scope="scope">
            <el-tag 
              v-if="scope.row.clusterLabel !== null" 
              :type="['primary', 'success', 'warning', 'danger'][scope.row.clusterLabel] || 'info'"
              effect="plain"
            >
              {{ {0:'中等肥力碱性型',1:'高肥力高钾型',2:'低肥力低氮型',3:'良好肥力均衡型'}[scope.row.clusterLabel] || ('聚类'+scope.row.clusterLabel) }}
            </el-tag>
            <el-tag v-else type="info">未分类</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" fixed="right" width="220">
          <template slot-scope="scope">
            <div class="action-buttons">
              <el-button type="warning" size="small" icon="el-icon-star-off" @click="handleFavorite(scope.row)">收藏</el-button>
              <el-button type="primary" size="small" icon="el-icon-edit" @click="handleEdit(scope.row)">编辑</el-button>
              <el-button type="danger" size="small" icon="el-icon-delete" @click="handleDelete(scope.row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="pagination.currentPage"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pagination.pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="filteredData.length"
        >
        </el-pagination>
      </div>
    </el-card>

    <!-- 新增/编辑对话框 - 简化版表单 -->
    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="650px"
      :close-on-click-modal="false"
      class="farmland-dialog"
    >
      <!-- 模式切换 -->
      <div class="mode-switch">
        <el-radio-group v-model="inputMode" size="small">
          <el-radio-button label="simple">
            <i class="el-icon-s-grid"></i> 简化输入（推荐）
          </el-radio-button>
          <el-radio-button label="expert">
            <i class="el-icon-s-data"></i> 详细参数
          </el-radio-button>
        </el-radio-group>
      </div>

      <!-- 简化输入模式 -->
      <div v-if="inputMode === 'simple'" class="simple-form">
        <el-alert
          title="只需回答几个简单问题，系统会自动推断您的土壤和气候条件"
          type="info"
          :closable="false"
          style="margin-bottom: 20px;"
        ></el-alert>

        <el-form label-width="100px">
          <el-form-item label="耕地名称">
            <el-input v-model="simpleForm.name" placeholder="如：老张家地块"></el-input>
          </el-form-item>

          <el-divider content-position="left">地理位置（自动获取气候数据）</el-divider>

          <el-form-item label="所在地区">
            <el-cascader
              v-model="simpleForm.regionPath"
              :options="regionCascaderOptions"
              :props="{ expandTrigger: 'hover', value: 'label', label: 'label', children: 'children' }"
              placeholder="请选择省市区"
              style="width: 100%;"
              @change="handleRegionChange"
              clearable
            ></el-cascader>
          </el-form-item>

          <el-divider content-position="left">土壤状况（根据经验判断）</el-divider>

          <el-form-item label="土壤手感">
            <el-radio-group v-model="simpleForm.soilFeel" @change="calculateSoilParams">
              <el-radio-button label="sandy">
                <div class="radio-label">
                  <span class="label-title">沙土</span>
                  <span class="label-desc">手感松散，像沙子一样</span>
                </div>
              </el-radio-button>
              <el-radio-button label="loamy">
                <div class="radio-label">
                  <span class="label-title">壤土</span>
                  <span class="label-desc">手感松软，略有粘性</span>
                </div>
              </el-radio-button>
              <el-radio-button label="clay">
                <div class="radio-label">
                  <span class="label-title">粘土</span>
                  <span class="label-desc">手感粘重，容易成团</span>
                </div>
              </el-radio-button>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="土壤颜色">
            <el-radio-group v-model="simpleForm.soilColor" @change="calculateSoilParams">
              <el-radio-button label="light">
                <div class="radio-label">
                  <span class="label-title">浅色</span>
                  <span class="label-desc">发白或浅黄</span>
                </div>
              </el-radio-button>
              <el-radio-button label="dark">
                <div class="radio-label">
                  <span class="label-title">深色</span>
                  <span class="label-desc">发黑或深褐</span>
                </div>
              </el-radio-button>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="往年产量">
            <el-select v-model="simpleForm.pastYield" placeholder="这块地往年产量如何" style="width: 100%;">
              <el-option label="很低（收成很差）" value="low"></el-option>
              <el-option label="一般（勉强够本）" value="medium"></el-option>
              <el-option label="较高（收益不错）" value="high"></el-option>
            </el-select>
          </el-form-item>

          <el-form-item label="灌溉条件">
            <el-radio-group v-model="simpleForm.irrigation">
              <el-radio-button label="good">水源充足</el-radio-button>
              <el-radio-button label="limited">基本靠天</el-radio-button>
              <el-radio-button label="none">无法灌溉</el-radio-button>
            </el-radio-group>
          </el-form-item>
        </el-form>

        <!-- 预览推断结果 -->
        <el-collapse style="margin-top: 20px;">
          <el-collapse-item title="查看自动推断的土壤参数（可修改）" name="preview">
            <el-form label-width="140px" size="small">
              <el-form-item label="土壤肥力">
                <el-slider v-model="simpleForm.soilFertility" :min="5" :max="40" :step="0.5"></el-slider>
                <span class="param-value">{{ simpleForm.soilFertility }} g/kg</span>
              </el-form-item>
              <el-form-item label="土壤pH值">
                <el-slider v-model="simpleForm.soilPh" :min="4" :max="9" :step="0.1"></el-slider>
                <span class="param-value">{{ simpleForm.soilPh }}</span>
              </el-form-item>
              <el-form-item label="年降水量">
                <el-input-number v-model="simpleForm.rainfall" :min="200" :max="2500" :step="50" size="small"></el-input-number>
                <span class="param-unit">mm</span>
              </el-form-item>
              <el-form-item label="年均温">
                <el-input-number v-model="simpleForm.avgTemperature" :min="-5" :max="30" :step="0.5" size="small"></el-input-number>
                <span class="param-unit">℃</span>
              </el-form-item>
            </el-form>
          </el-collapse-item>
        </el-collapse>
      </div>

      <!-- 专家模式：原详细表单 -->
      <div v-else class="expert-form">
        <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
          <el-form-item label="耕地编号" prop="landCode">
            <el-input v-model="form.landCode" placeholder="如：FL001" :disabled="isEdit"></el-input>
          </el-form-item>
          <el-form-item label="土壤肥力" prop="soilFertility">
            <el-input-number
              v-model="form.soilFertility"
              :min="0"
              :max="50"
              :precision="2"
              :step="0.5"
              placeholder="0-50 g/kg"
              style="width: 100%;"
            ></el-input-number>
          </el-form-item>
          <el-form-item label="土壤pH值" prop="soilPh">
            <el-slider v-model="form.soilPh" :min="4" :max="9" :step="0.1" show-input></el-slider>
          </el-form-item>
          <el-form-item label="年降水量" prop="rainfall">
            <el-input-number
              v-model="form.rainfall"
              :min="0"
              :max="3000"
              :precision="1"
              :step="10"
              placeholder="0-3000 mm"
              style="width: 100%;"
            ></el-input-number>
          </el-form-item>
          <el-form-item label="年日照时长" prop="sunshine">
            <el-input-number
              v-model="form.sunshine"
              :min="0"
              :max="4000"
              :precision="1"
              :step="50"
              placeholder="0-4000 h"
              style="width: 100%;"
            ></el-input-number>
          </el-form-item>
          <el-form-item label="氮含量(mg/kg)">
            <el-input-number v-model="form.nitrogen" :min="0" :max="500" :precision="1" :step="5" style="width: 100%;"></el-input-number>
          </el-form-item>
          <el-form-item label="磷含量(mg/kg)">
            <el-input-number v-model="form.phosphorus" :min="0" :max="200" :precision="1" :step="2" style="width: 100%;"></el-input-number>
          </el-form-item>
          <el-form-item label="钾含量(mg/kg)">
            <el-input-number v-model="form.potassium" :min="0" :max="500" :precision="1" :step="5" style="width: 100%;"></el-input-number>
          </el-form-item>
          <el-form-item label="土壤质地">
            <el-select v-model="form.soilTexture" placeholder="请选择土壤质地" clearable style="width: 100%;">
              <el-option label="砂土" value="砂土"></el-option>
              <el-option label="壤土" value="壤土"></el-option>
              <el-option label="粘土" value="粘土"></el-option>
              <el-option label="砂壤土" value="砂壤土"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="年均温(℃)">
            <el-input-number v-model="form.avgTemperature" :precision="1" :step="0.5" style="width: 100%;"></el-input-number>
          </el-form-item>
          <el-form-item label="无霜期(天)">
            <el-input-number v-model="form.frostFreePeriod" :min="0" :max="365" :step="5" style="width: 100%;"></el-input-number>
          </el-form-item>
        </el-form>
      </div>

      <div slot="footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { mockFarmLandList } from "@/utils/mockData";
import { getCascaderOptions, getWeatherDataByProvince } from "@/utils/regionData";

export default {
  name: "FarmLandManage",
  data() {
    return {
      loading: false,
      submitLoading: false,
      clusterLoading: false,
      usingMockData: false,
      tableData: [],
      allData: [],
      sortState: {
        prop: "",
        order: ""
      },
      // 输入模式：simple=简化输入, expert=详细参数
      inputMode: "simple",
      // 简化表单数据
      simpleForm: {
        soilFeel: "",      // sandy/loamy/clay
        soilColor: "",     // light/dark
        pastYield: "",     // low/medium/high
        irrigation: "good",
        // 推断后的参数（可微调）
        soilFertility: 20,
        soilPh: 7,
        rainfall: 800,
        avgTemperature: 15,
        sunshine: 2000,
        frostFreePeriod: 200
      },
      // 省市区级联选择器选项
      regionCascaderOptions: [],
      // 分页配置
      pagination: {
        currentPage: 1,
        pageSize: 20
      },
      searchForm: {
        landCode: "",
        clusterLabel: ""
      },
      dialogVisible: false,
      dialogTitle: "新增耕地",
      isEdit: false,
      form: {
        landCode: "",
        province: "",
        region: "",
        soilFertility: 20,
        soilPh: 7,
        rainfall: 800,
        sunshine: 2000,
        nitrogen: null,
        phosphorus: null,
        potassium: null,
        soilTexture: "",
        avgTemperature: null,
        frostFreePeriod: null
      },
      rules: {
        landCode: [
          { required: true, message: "请输入耕地编号", trigger: "blur" },
          { pattern: /^FL\d{3}$/, message: "格式应为FL+三位数字，如FL001", trigger: "blur" }
        ],
        soilFertility: [{ required: true, message: "请输入土壤肥力", trigger: "blur" }],
        soilPh: [{ required: true, message: "请选择土壤pH值", trigger: "change" }],
        rainfall: [{ required: true, message: "请输入年降水量", trigger: "blur" }],
        sunshine: [{ required: true, message: "请输入年日照时长", trigger: "blur" }]
      }
    };
  },
  mounted() {
    this.fetchData();
    // 初始化省市区级联选择器选项
    this.regionCascaderOptions = getCascaderOptions();
  },
  computed: {
    // 过滤后的数据（基于搜索条件）
    filteredData() {
      const keyword = this.searchForm.landCode.trim().toLowerCase();
      const clusterFilter = this.searchForm.clusterLabel;

      return this.allData.filter(item => {
        const matchCode = !keyword || item.landCode.toLowerCase().includes(keyword);
        const matchCluster = clusterFilter === "" || item.clusterLabel === clusterFilter;
        return matchCode && matchCluster;
      });
    },
    // 排序后的数据（全量排序，再分页）
    sortedData() {
      const { prop, order } = this.sortState;
      if (!prop || !order) return this.filteredData;

      const isAsc = order === "ascending";
      const data = [...this.filteredData];

      data.sort((a, b) => {
        const va = this.getSortableValue(a, prop);
        const vb = this.getSortableValue(b, prop);

        // null/undefined 统一放最后
        const aNil = va === null || va === undefined || va === "";
        const bNil = vb === null || vb === undefined || vb === "";
        if (aNil && bNil) return 0;
        if (aNil) return 1;
        if (bNil) return -1;

        // number 优先按数值，否则按字符串
        if (typeof va === "number" && typeof vb === "number") {
          return isAsc ? va - vb : vb - va;
        }

        const sa = String(va);
        const sb = String(vb);
        return isAsc ? sa.localeCompare(sb) : sb.localeCompare(sa);
      });

      return data;
    },
    // 分页后的数据
    paginatedData() {
      const start = (this.pagination.currentPage - 1) * this.pagination.pageSize;
      const end = start + this.pagination.pageSize;
      return this.sortedData.slice(start, end);
    }
  },
  methods: {
    // 省市区变更时自动填充气象数据
    handleRegionChange(value) {
      if (value && value.length > 0) {
        this.simpleForm.province = value[0] || "";
        this.simpleForm.city = value[1] || "";
        this.simpleForm.district = value[2] || "";
        // 根据省份获取气象数据
        const weatherData = getWeatherDataByProvince(this.simpleForm.province);
        this.simpleForm.rainfall = weatherData.rainfall;
        this.simpleForm.avgTemperature = weatherData.temp;
        this.simpleForm.frostFreePeriod = weatherData.frostFreePeriod;
        this.simpleForm.sunshine = weatherData.sunshine;
      }
    },

    // 根据土壤手感、颜色、往年产量推断土壤参数
    calculateSoilParams() {
      if (!this.simpleForm.soilFeel && !this.simpleForm.soilColor && !this.simpleForm.pastYield) {
        return;
      }

      // 基础肥力值（根据土壤手感）
      let fertility = 20;
      if (this.simpleForm.soilFeel === "sandy") fertility = 12;      // 沙土肥力低
      else if (this.simpleForm.soilFeel === "loamy") fertility = 25; // 壤土肥力中
      else if (this.simpleForm.soilFeel === "clay") fertility = 30;  // 粘土肥力高

      // 肥力调整（根据土壤颜色）
      if (this.simpleForm.soilColor === "dark") {
        fertility += 5; // 深色土壤通常更肥沃
      }

      // 肥力调整（根据往年产量）
      if (this.simpleForm.pastYield === "low") fertility -= 5;
      else if (this.simpleForm.pastYield === "high") fertility += 5;

      // 确保肥力在合理范围内
      this.simpleForm.soilFertility = Math.max(5, Math.min(40, fertility));

      // pH值推断（根据土壤手感）
      let ph = 7.0;
      if (this.simpleForm.soilFeel === "sandy") ph = 6.5;  // 沙土偏酸性
      else if (this.simpleForm.soilFeel === "loamy") ph = 7.0; // 壤土中性
      else if (this.simpleForm.soilFeel === "clay") ph = 7.5;  // 粘土偏碱性

      this.simpleForm.soilPh = ph;
    },

    // 将简化表单转换为完整表单数据
    convertSimpleToForm() {
      // 生成耕地编号
      const landCode = "FL" + String(Date.now()).slice(-5);

      // 根据土壤手感确定质地
      let soilTexture = "壤土";
      if (this.simpleForm.soilFeel === "sandy") soilTexture = "砂土";
      else if (this.simpleForm.soilFeel === "clay") soilTexture = "粘土";

      // 根据推断的NPK含量
      const fertility = this.simpleForm.soilFertility;
      const nitrogen = Math.round(fertility * 6);    // 氮含量与肥力正相关
      const phosphorus = Math.round(fertility * 1.5); // 磷含量
      const potassium = Math.round(fertility * 8);   // 钾含量

      // 组合省市区信息
      const regionPath = this.simpleForm.regionPath;
      const province = regionPath[0] || "";
      const city = regionPath[1] || "";
      const district = regionPath[2] || "";
      const region = province + (city ? "-" + city : "") + (district ? "-" + district : "");

      return {
        landCode: landCode,
        province: province,
        region: region,
        soilFertility: this.simpleForm.soilFertility,
        soilPh: this.simpleForm.soilPh,
        rainfall: this.simpleForm.rainfall,
        sunshine: this.simpleForm.sunshine,
        nitrogen: nitrogen,
        phosphorus: phosphorus,
        potassium: potassium,
        soilTexture: soilTexture,
        avgTemperature: this.simpleForm.avgTemperature,
        frostFreePeriod: this.simpleForm.frostFreePeriod
      };
    },

    handleSortChange({ prop, order }) {
      // order: ascending / descending / null
      this.sortState = { prop: prop || "", order: order || "" };
      this.pagination.currentPage = 1;
    },

    toNumberMaybe(value) {
      if (value === null || value === undefined || value === "") return null;
      if (typeof value === "number") return Number.isFinite(value) ? value : null;
      if (typeof value === "string") {
        const cleaned = value.replace(/,/g, "").replace(/[^\d.+-eE]/g, "");
        const n = Number(cleaned);
        return Number.isFinite(n) ? n : null;
      }
      return null;
    },

    normalizeLandItem(item) {
      const numericFields = [
        "soilFertility",
        "soilPh",
        "rainfall",
        "sunshine",
        "nitrogen",
        "phosphorus",
        "potassium",
        "avgTemperature",
        "frostFreePeriod",
        "clusterLabel"
      ];

      const next = { ...item };
      numericFields.forEach(key => {
        next[key] = this.toNumberMaybe(next[key]);
      });

      return next;
    },

    normalizeLandList(list) {
      if (!Array.isArray(list)) return [];
      return list.map(item => this.normalizeLandItem(item));
    },

    getSortableValue(row, prop) {
      // 确保数值字段排序按数值
      const numericProps = new Set([
        "soilFertility",
        "soilPh",
        "rainfall",
        "sunshine",
        "nitrogen",
        "phosphorus",
        "potassium",
        "avgTemperature",
        "frostFreePeriod",
        "clusterLabel"
      ]);
      if (numericProps.has(prop)) return this.toNumberMaybe(row?.[prop]);
      return row?.[prop];
    },

    async fetchData() {
      this.loading = true;
      try {
        const res = await this.$axios.get("/farmLand/list");
        if (res.data.code === 200 && res.data.data && res.data.data.length > 0) {
          this.allData = this.normalizeLandList(res.data.data);
          this.pagination.currentPage = 1;
          this.usingMockData = false;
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
      this.allData = this.normalizeLandList(JSON.parse(JSON.stringify(mockFarmLandList)));
      this.pagination.currentPage = 1;
    },

    handleSearch() {
      this.pagination.currentPage = 1; // 搜索时重置到第一页
    },

    handleReset() {
      this.searchForm = { landCode: "", clusterLabel: "" };
      this.pagination.currentPage = 1;
    },

    scrollToTop() {
      window.scrollTo({ top: 0, behavior: "smooth" });
    },

    // 分页大小改变
    handleSizeChange(val) {
      this.pagination.pageSize = val;
      this.pagination.currentPage = 1;
    },

    // 当前页改变
    handleCurrentChange(val) {
      this.pagination.currentPage = val;
    },

    handleAdd() {
      this.dialogTitle = "新增耕地";
      this.isEdit = false;
      this.inputMode = "simple"; // 默认使用简化输入
      // 重置简化表单
      this.simpleForm = {
        name: "",
        province: "",
        city: "",
        district: "",
        regionPath: [],
        soilFeel: "",
        soilColor: "",
        pastYield: "",
        irrigation: "good",
        soilFertility: 20,
        soilPh: 7,
        rainfall: 800,
        avgTemperature: 15,
        sunshine: 2000,
        frostFreePeriod: 200
      };
      // 重置专家表单
      this.form = {
        landCode: "",
        soilFertility: 20,
        soilPh: 7,
        rainfall: 800,
        sunshine: 2000,
        nitrogen: null,
        phosphorus: null,
        potassium: null,
        soilTexture: "",
        avgTemperature: null,
        frostFreePeriod: null
      };
      this.dialogVisible = true;
      this.$nextTick(() => {
        this.$refs.formRef && this.$refs.formRef.clearValidate();
      });
    },

    handleEdit(row) {
      this.dialogTitle = "编辑耕地";
      this.isEdit = true;
      this.form = { ...row };
      this.dialogVisible = true;
      this.$nextTick(() => {
        this.$refs.formRef && this.$refs.formRef.clearValidate();
      });
    },

    async handleSubmit() {
      // 简化模式需要验证
      if (this.inputMode === "simple") {
        if (!this.simpleForm.regionPath || this.simpleForm.regionPath.length === 0) {
          this.$message.warning("请选择所在省市区");
          return;
        }
        if (!this.simpleForm.soilFeel) {
          this.$message.warning("请选择土壤手感");
          return;
        }

        // 将简化表单转换为完整数据
        this.form = this.convertSimpleToForm();
      } else {
        // 专家模式验证
        this.$refs.formRef.validate(async valid => {
          if (!valid) return;
        });
      }

      this.submitLoading = true;

      // 模拟数据模式
      if (this.usingMockData) {
        setTimeout(() => {
          if (this.isEdit) {
            const index = this.allData.findIndex(item => item.landCode === this.form.landCode);
            if (index !== -1) {
              this.allData.splice(index, 1, this.normalizeLandItem({ ...this.form }));
            }
          } else {
            // 检查编号是否存在
            if (this.allData.some(item => item.landCode === this.form.landCode)) {
              this.$message.error("耕地编号已存在");
              this.submitLoading = false;
              return;
            }
            this.allData.unshift({
              ...this.normalizeLandItem({ ...this.form }),
              id: Date.now(),
              createTime: new Date().toISOString(),
              clusterLabel: null
            });
          }
          this.submitLoading = false;
          this.pagination.currentPage = 1; // 操作后重置到第一页
          this.dialogVisible = false;
          this.$message.success(this.isEdit ? "修改成功（模拟）" : "新增成功（模拟）");
        }, 500);
        return;
      }

      try {
        let res;
        if (this.isEdit) {
          res = await this.$axios.put("/farmLand/update", this.form);
        } else {
          res = await this.$axios.post("/farmLand/add", this.form);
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
    },

    handleDelete(row) {
      this.$confirm(`确定要删除耕地 "${row.landCode}" 吗？`, "警告", {
        type: "warning",
        confirmButtonText: "确定删除",
        cancelButtonText: "取消"
      })
        .then(async () => {
          // 模拟数据模式
          if (this.usingMockData) {
            const index = this.allData.findIndex(item => item.landCode === row.landCode);
            if (index !== -1) {
              this.allData.splice(index, 1);
              this.$message.success("删除成功（模拟）");
            }
            return;
          }

          try {
            const res = await this.$axios.delete(`/farmLand/delete/${row.landCode}`);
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

    async handleFavorite(row) {
      try {
        const res = await this.$axios.post("/favorite/add", {
          farmLandCode: row.landCode
        });
        if (res.data.code === 200) {
          this.$message.success("收藏成功");
        } else {
          this.$message.error(res.data.msg || "收藏失败");
        }
      } catch (e) {
        this.$message.error("收藏请求失败");
      }
    },

    handleCluster() {
      this.$confirm("确定执行K-means聚类分析吗？这将更新所有耕地的聚类标签。", "聚类分析", {
        confirmButtonText: "确定执行",
        cancelButtonText: "取消",
        type: "info"
      }).then(async () => {
        this.clusterLoading = true;

        // 模拟数据模式
        if (this.usingMockData) {
          setTimeout(() => {
            // 离线聚类：根据肥力、氮含量、钾含量综合分组
            this.allData.forEach(item => {
              const sf = item.soilFertility || 0;
              const n = item.nitrogen || 0;
              const k = item.potassium || 0;
              if (sf >= 20 && k >= 200) item.clusterLabel = 1;       // 高肥力高钾型
              else if (sf < 16 && n < 100) item.clusterLabel = 2;    // 低肥力低氮型
              else if (sf >= 17 && n >= 110) item.clusterLabel = 3;  // 良好肥力均衡型
              else item.clusterLabel = 0;                            // 中等肥力碱性型
            });
            this.clusterLoading = false;
            this.$message.success("聚类分析完成（离线）- 基于土壤肥力、氮含量和钾含量");
          }, 1500);
          return;
        }

        try {
          const res = await this.$axios.get("/farmLand/cluster?nClusters=4");
          if (res.data.code === 200) {
            this.$message.success("聚类分析完成");
            this.fetchData();
          } else {
            this.$message.error(res.data.msg || "聚类失败");
          }
        } catch (error) {
          this.$message.error("聚类分析失败");
          console.error(error);
        } finally {
          this.clusterLoading = false;
        }
      }).catch(() => {});
    },

    getFertilityType(value) {
      if (value < 15) return "danger";
      if (value < 25) return "warning";
      return "success";
    },

    getPhType(value) {
      if (value < 5.5 || value > 8) return "danger";
      if (value < 6 || value > 7.5) return "warning";
      return "success";
    }
  }
};
</script>

<style scoped>
.farmland-container {
  padding: 0;
}

/* 对话框模式切换 */
.mode-switch {
  text-align: center;
  margin-bottom: 20px;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 8px;
}

.mode-switch .el-radio-button {
  margin-right: 0;
}

/* 简化表单样式 */
.simple-form .el-divider__text {
  background: #f5f7fa;
  color: #409EFF;
  font-weight: bold;
}

.radio-label {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 5px 10px;
}

.radio-label .label-title {
  font-weight: bold;
  font-size: 14px;
}

.radio-label .label-desc {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.simple-form .el-radio-button {
  height: auto;
  padding: 10px 15px;
}

.simple-form .el-radio-button__inner {
  height: auto;
  white-space: normal;
}

/* 推断参数预览 */
.param-value {
  margin-left: 15px;
  font-weight: bold;
  color: #409EFF;
}

.param-unit {
  margin-left: 8px;
  color: #909399;
}

.simple-form .el-collapse-item__header {
  font-weight: bold;
  color: #606266;
}

.expert-form {
  max-height: 500px;
  overflow-y: auto;
}

.sticky-search-wrapper {
  position: sticky;
  top: 0;
  z-index: 100;
  background: #fff;
  padding: 20px 0;
  margin: -20px -20px 20px -20px;
  padding-left: 20px;
  padding-right: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.search-card {
  margin-bottom: 0;
  border-radius: 12px;
}

.button-group {
  display: flex;
  gap: 10px;
}

.button-group .el-button {
  flex: 1;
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
  color: #409EFF;
}

.card-info {
  color: #909399;
  font-size: 14px;
}

.el-table {
  border-radius: 8px;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 6px;
}

.action-buttons .el-button {
  padding: 5px 10px;
  font-size: 12px;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .sticky-search-wrapper {
    position: static;
    box-shadow: none;
    padding: 10px;
    margin: 0 0 10px 0;
    background: transparent;
  }

  .pagination-wrapper {
    justify-content: center;
  }
}
</style>
