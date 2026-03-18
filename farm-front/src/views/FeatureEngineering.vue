<template>
  <div class="feature-engineering">
    <el-tabs v-model="activeTab" type="border-card">
      <!-- 数据概览 -->
      <el-tab-pane label="数据概览" name="overview">
        <el-card class="overview-card">
          <div slot="header">
            <span>特征概览</span>
          </div>
          <el-row :gutter="20">
            <el-col :span="6">
              <div class="stat-item">
                <div class="stat-value">{{ featureList.landFeatures ? featureList.landFeatures.length : 0 }}</div>
                <div class="stat-label">原始特征</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="stat-item">
                <div class="stat-value">{{ featureList.derivedFeatures ? featureList.derivedFeatures.length : 0 }}</div>
                <div class="stat-label">衍生特征</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="stat-item">
                <div class="stat-value">{{ featureList.totalFeatures || 0 }}</div>
                <div class="stat-label">总特征数</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="stat-item">
                <div class="stat-value">{{ farmlandCount }}</div>
                <div class="stat-label">数据量</div>
              </div>
            </el-col>
          </el-row>
        </el-card>

        <el-card class="feature-list-card" style="margin-top: 20px;">
          <div slot="header">
            <span>特征列表</span>
          </div>
          <el-tag type="primary" v-for="feat in featureList.landFeatures" :key="feat" style="margin: 5px;">
            {{ feat }}
          </el-tag>
          <el-tag type="success" v-for="feat in featureList.derivedFeatures" :key="feat" style="margin: 5px;">
            {{ feat }}
          </el-tag>
        </el-card>
      </el-tab-pane>

      <!-- 特征预处理 -->
      <el-tab-pane label="特征预处理" name="preprocessing">
        <el-row :gutter="20">
          <el-col :span="24">
            <el-card>
              <div slot="header">
                <span>缺失值分析</span>
                <el-button style="float: right;" size="small" @click="loadMissingAnalysis">刷新</el-button>
              </div>
              <el-table :data="missingAnalysis.missingAnalysis" style="width: 100%">
                <el-table-column prop="feature" label="特征" width="150"></el-table-column>
                <el-table-column prop="totalCount" label="总数" width="80"></el-table-column>
                <el-table-column prop="missingCount" label="缺失数" width="80"></el-table-column>
                <el-table-column prop="missingRate" label="缺失率%" width="100"></el-table-column>
                <el-table-column prop="min" label="最小值" width="80"></el-table-column>
                <el-table-column prop="max" label="最大值" width="80"></el-table-column>
                <el-table-column prop="mean" label="平均值" width="80"></el-table-column>
              </el-table>
              <div style="margin-top: 15px;">
                <strong>总体缺失率：</strong>{{ missingAnalysis.overallMissingRate }}%
              </div>
            </el-card>
          </el-col>
        </el-row>

        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="12">
            <el-card>
              <div slot="header">
                <span>缺失值填充</span>
              </div>
              <el-form label-width="100px">
                <el-form-item label="填充方法">
                  <el-select v-model="fillMethod" placeholder="请选择">
                    <el-option label="均值填充" value="mean"></el-option>
                    <el-option label="中位数填充" value="median"></el-option>
                    <el-option label="零值填充" value="zero"></el-option>
                  </el-select>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="fillMissingValues">执行填充</el-button>
                </el-form-item>
              </el-form>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card>
              <div slot="header">
                <span>特征标准化</span>
              </div>
              <el-form label-width="100px">
                <el-form-item label="标准化方法">
                  <el-select v-model="standardizeMethod" placeholder="请选择">
                    <el-option label="Z-Score标准化" value="z-score"></el-option>
                    <el-option label="Min-Max归一化" value="min-max"></el-option>
                  </el-select>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="standardizeFeatures">执行标准化</el-button>
                </el-form-item>
              </el-form>
            </el-card>
          </el-col>
        </el-row>

        <el-card style="margin-top: 20px;">
          <div slot="header">
            <span>异常值检测 (IQR方法)</span>
            <el-button style="float: right;" size="small" @click="loadOutlierDetection">刷新</el-button>
          </div>
          <el-table :data="outlierDetection.outliersAnalysis" style="width: 100%">
            <el-table-column prop="feature" label="特征" width="120"></el-table-column>
            <el-table-column prop="q1" label="Q1" width="80"></el-table-column>
            <el-table-column prop="q3" label="Q3" width="80"></el-table-column>
            <el-table-column prop="iqr" label="IQR" width="80"></el-table-column>
            <el-table-column prop="lowerBound" label="下界" width="80"></el-table-column>
            <el-table-column prop="upperBound" label="上界" width="80"></el-table-column>
            <el-table-column prop="outlierCount" label="异常数" width="80"></el-table-column>
            <el-table-column prop="outlierRate" label="异常率%" width="80"></el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <!-- 特征选择 -->
      <el-tab-pane label="特征选择" name="selection">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-card>
              <div slot="header">
                <span>特征重要性分析 (基于随机森林)</span>
                <el-button style="float: right;" size="small" @click="loadFeatureImportance">刷新</el-button>
              </div>
              <div v-if="featureImportance.featureImportance">
                <div v-for="item in featureImportance.featureImportance" :key="item.feature" class="importance-item">
                  <div class="importance-label">{{ item.feature }}</div>
                  <div class="importance-bar-container">
                    <div class="importance-bar" :style="{ width: (item.importance * 100) + '%' }"></div>
                  </div>
                  <div class="importance-value">{{ (item.importance * 100).toFixed(1) }}%</div>
                </div>
              </div>
              <div v-if="featureImportance.modelInfo" style="margin-top: 20px;">
                <el-divider></el-divider>
                <p><strong>模型信息：</strong>{{ featureImportance.modelInfo.algorithm }}</p>
                <p><strong>交叉验证得分：</strong>{{ featureImportance.modelInfo.crossValScore }}</p>
              </div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card>
              <div slot="header">
                <span>相关性分析</span>
                <el-button style="float: right;" size="small" @click="loadCorrelation">刷新</el-button>
              </div>
              <div v-if="correlation.clusterCorrelation">
                <el-table :data="correlation.clusterCorrelation" style="width: 100%">
                  <el-table-column prop="feature" label="特征" width="150"></el-table-column>
                  <el-table-column prop="correlationWithCluster" label="与聚��相关性" width="150"></el-table-column>
                  <el-table-column prop="importance" label="重要性等级" width="100">
                    <template slot-scope="scope">
                      <el-tag :type="scope.row.importance === 'high' ? 'danger' : (scope.row.importance === 'medium' ? 'warning' : 'info')">
                        {{ scope.row.importance }}
                      </el-tag>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <el-card style="margin-top: 20px;">
          <div slot="header">
            <span>特征相关性矩阵</span>
          </div>
          <div v-if="correlation.correlationMatrix" class="correlation-matrix">
            <table class="matrix-table">
              <thead>
                <tr>
                  <th></th>
                  <th v-for="f in featureList.landFeatures" :key="f">{{ f }}</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="f1 in featureList.landFeatures" :key="f1">
                  <td>{{ f1 }}</td>
                  <td v-for="f2 in featureList.landFeatures" :key="f2">
                    <span :class="getCorrelationClass(getCorrelationValue(f1, f2))">
                      {{ getCorrelationValue(f1, f2) }}
                    </span>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </el-card>
      </el-tab-pane>

      <!-- 特征转换 -->
      <el-tab-pane label="特征转换" name="transform">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-card>
              <div slot="header">
                <span>独热编码</span>
              </div>
              <el-form label-width="100px">
                <el-form-item label="选择特征">
                  <el-select v-model="oneHotFeature" placeholder="请选择">
                    <el-option label="土壤质地" value="soilTexture"></el-option>
                  </el-select>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="performOneHotEncode">执行编码</el-button>
                </el-form-item>
              </el-form>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card>
              <div slot="header">
                <span>特征分箱</span>
              </div>
              <el-form label-width="100px">
                <el-form-item label="选择特征">
                  <el-select v-model="binFeature" placeholder="请选择">
                    <el-option v-for="f in featureList.landFeatures" :key="f" :label="f" :value="f"></el-option>
                  </el-select>
                </el-form-item>
                <el-form-item label="分箱数量">
                  <el-input-number v-model="binCount" :min="2" :max="10"></el-input-number>
                </el-form-item>
                <el-form-item label="分箱方法">
                  <el-select v-model="binMethod" placeholder="请选择">
                    <el-option label="等宽分箱" value="equal-width"></el-option>
                    <el-option label="等频分箱" value="equal-frequency"></el-option>
                  </el-select>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="performBinning">执行分箱</el-button>
                </el-form-item>
              </el-form>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card>
              <div slot="header">
                <span>特征组合</span>
              </div>
              <el-form label-width="100px">
                <el-form-item label="选择特征">
                  <el-select v-model="combineFeatures" multiple placeholder="选择多个特征">
                    <el-option v-for="f in featureList.landFeatures" :key="f" :label="f" :value="f"></el-option>
                  </el-select>
                </el-form-item>
                <el-form-item label="操作类型">
                  <el-select v-model="combineOperation" placeholder="请选择">
                    <el-option label="乘法" value="multiply"></el-option>
                    <el-option label="除法" value="divide"></el-option>
                    <el-option label="加法" value="add"></el-option>
                  </el-select>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="performFeatureCombine">执行组合</el-button>
                </el-form-item>
              </el-form>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>

      <!-- 衍生特征 -->
      <el-tab-pane label="衍生特征" name="derived">
        <el-card>
          <div slot="header">
            <span>生成的衍生特征</span>
            <el-button style="float: right;" size="small" @click="loadDerivedFeatures">生成衍生特征</el-button>
          </div>
          <div v-if="derivedFeatures.featureDescriptions" class="feature-descriptions">
            <el-row :gutter="20">
              <el-col :span="8" v-for="(desc, key) in derivedFeatures.featureDescriptions" :key="key">
                <el-card class="derived-feature-card">
                  <div class="feature-name">{{ key }}</div>
                  <div class="feature-desc">{{ desc }}</div>
                </el-card>
              </el-col>
            </el-row>
          </div>
          <div v-if="derivedFeatures.derivedData" style="margin-top: 20px;">
            <el-table :data="derivedFeatures.derivedData.slice(0, 10)" style="width: 100%">
              <el-table-column prop="landCode" label="耕地编号" width="120"></el-table-column>
              <el-table-column prop="soilQualityIndex" label="土壤质量指数" width="120"></el-table-column>
              <el-table-column prop="climateScore" label="气候适宜度" width="120"></el-table-column>
              <el-table-column prop="nutrientBalance" label="养分平衡度" width="120"></el-table-column>
              <el-table-column prop="suitabilityScore" label="综合适宜度" width="120"></el-table-column>
              <el-table-column prop="growthDaysEstimate" label="生长天数估算" width="120"></el-table-column>
            </el-table>
          </div>
        </el-card>
      </el-tab-pane>

      <!-- 统计分析 -->
      <el-tab-pane label="统计分析" name="statistics">
        <el-row :gutter="20">
          <el-col :span="24">
            <el-card>
              <div slot="header">
                <span>描述性统计</span>
                <el-button style="float: right;" size="small" @click="loadDescriptiveStats">刷新</el-button>
              </div>
              <el-table :data="descriptiveStats.statistics" style="width: 100%">
                <el-table-column prop="feature" label="特征" width="120"></el-table-column>
                <el-table-column prop="count" label="数量" width="80"></el-table-column>
                <el-table-column prop="mean" label="均值" width="80"></el-table-column>
                <el-table-column prop="median" label="中位数" width="80"></el-table-column>
                <el-table-column prop="std" label="标准差" width="80"></el-table-column>
                <el-table-column prop="min" label="最小值" width="80"></el-table-column>
                <el-table-column prop="max" label="最大值" width="80"></el-table-column>
                <el-table-column prop="q1" label="Q1" width="80"></el-table-column>
                <el-table-column prop="q3" label="Q3" width="80"></el-table-column>
                <el-table-column prop="skewness" label="偏度" width="80"></el-table-column>
                <el-table-column prop="kurtosis" label="峰度" width="80"></el-table-column>
              </el-table>
            </el-card>
          </el-col>
        </el-row>

        <el-card style="margin-top: 20px;">
          <div slot="header">
            <span>特征分布可视化</span>
          </div>
          <el-form inline>
            <el-form-item label="选择特征">
              <el-select v-model="distFeature" placeholder="请选择">
                <el-option v-for="f in featureList.landFeatures" :key="f" :label="f" :value="f"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="分箱数">
              <el-input-number v-model="distBinCount" :min="5" :max="20" :default="10"></el-input-number>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadDistribution">查看分布</el-button>
            </el-form-item>
          </el-form>
          <div v-if="distribution.distribution" class="distribution-chart">
            <div v-for="bin in distribution.distribution" :key="bin.range" class="distribution-bar">
              <div class="bar-label">{{ bin.range }}</div>
              <div class="bar-container">
                <div class="bar" :style="{ height: (bin.count / maxBinCount * 100) + '%' }"></div>
              </div>
              <div class="bar-value">{{ bin.count }} ({{ bin.percentage }}%)</div>
            </div>
          </div>
        </el-card>
      </el-tab-pane>

      <!-- 完整流程 -->
      <el-tab-pane label="完整流程" name="pipeline">
        <el-card>
          <div slot="header">
            <span>完���特征工程流程</span>
            <el-button style="float: right;" type="primary" size="small" @click="runFullPipeline">执行完整流程</el-button>
          </div>
          <el-steps :active="pipelineStep" align-center>
            <el-step title="缺失值分析"></el-step>
            <el-step title="异常值检测"></el-step>
            <el-step title="描述性统计"></el-step>
            <el-step title="相关性分析"></el-step>
            <el-step title="特征重要性"></el-step>
            <el-step title="衍生特征生成"></el-step>
          </el-steps>
          <div v-if="pipelineResult" style="margin-top: 20px;">
            <el-alert :title="'特征工程流程执行完成'" type="success" :closable="false"></el-alert>
            <el-divider></el-divider>
            <p>缺失值分析：{{ pipelineResult.missingAnalysis ? '✓ 完成' : '✗ 失败' }}</p>
            <p>异常值检测：{{ pipelineResult.outlierDetection ? '✓ 完成' : '✗ 失败' }}</p>
            <p>描述性统计：{{ pipelineResult.descriptiveStats ? '✓ 完成' : '✗ 失败' }}</p>
            <p>相关性分析：{{ pipelineResult.correlationAnalysis ? '✓ 完成' : '✗ 失败' }}</p>
            <p>特征重要性：{{ pipelineResult.featureImportance ? '✓ 完成' : '✗ 失败' }}</p>
            <p>衍生特征：{{ pipelineResult.derivedFeatures ? '✓ 完成' : '✗ 失败' }}</p>
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
import request from '@/utils/request';

export default {
  name: 'FeatureEngineering',
  data() {
    return {
      activeTab: 'overview',
      featureList: {},
      farmlandCount: 66,
      
      // 预处理
      missingAnalysis: {},
      fillMethod: 'mean',
      standardizeMethod: 'z-score',
      outlierDetection: {},
      
      // 选择
      featureImportance: {},
      correlation: {},
      
      // 转换
      oneHotFeature: 'soilTexture',
      binFeature: 'soilFertility',
      binCount: 5,
      binMethod: 'equal-width',
      combineFeatures: [],
      combineOperation: 'multiply',
      
      // 衍生特征
      derivedFeatures: {},
      
      // 统计
      descriptiveStats: {},
      distFeature: 'soilFertility',
      distBinCount: 10,
      distribution: {},
      
      // 流程
      pipelineStep: 0,
      pipelineResult: null
    };
  },
  computed: {
    maxBinCount() {
      if (this.distribution && this.distribution.distribution) {
        return Math.max(...this.distribution.distribution.map(b => b.count));
      }
      return 1;
    }
  },
  mounted() {
    this.loadFeatureList();
    this.loadDescriptiveStats();
  },
  methods: {
    // 统一解析后端 Result 格式：{ code, msg, data }
    unwrap(res) {
      if (res && res.data && res.data.code === 200 && res.data.data !== undefined) {
        return res.data.data;
      }
      return res && res.data ? res.data : {};
    },
    async loadFeatureList() {
      try {
        const res = await request.get('/api/feature-engineering/features');
        // 检查是否返回成功
        if (res && res.data && res.data.code === 200 && res.data.data) {
          this.featureList = res.data.data;
          if (this.featureList && this.featureList.farmlandCount != null) {
            this.farmlandCount = this.featureList.farmlandCount;
          }
        } else {
          // 后端返回错误（如权限不足），使用默认数据
          console.warn('后端返回错误，使用默认数据:', res.data);
          this.loadDefaultFeatureList();
        }
      } catch (e) {
        console.error('加载特征列表失败，使用默认数据', e);
        this.loadDefaultFeatureList();
      }
    },

    // 加载默认特征列表（离线数据）
    loadDefaultFeatureList() {
      this.featureList = {
        landFeatures: [
          "土壤肥力", "土壤pH值", "年降水量", "年日照时长",
          "氮含量", "磷含量", "钾含量", "年均温",
          "无霜期", "聚类标签"
        ],
        derivedFeatures: [
          "土壤质量指数", "气候适宜度", "养分平衡度",
          "综合适宜度", "生长天数估算"
        ],
        totalFeatures: 15,
        farmlandCount: 66
      };
      this.farmlandCount = 66;
    },
    
    async loadMissingAnalysis() {
      try {
        const res = await request.get('/api/feature-engineering/preprocessing/missing-analysis');
        this.missingAnalysis = this.unwrap(res);
      } catch (e) {
        console.error('加载缺失值分析失败', e);
      }
    },
    
    async fillMissingValues() {
      try {
        await request.get('/api/feature-engineering/preprocessing/fill-missing', {
          params: { method: this.fillMethod }
        });
        this.$message.success('缺失值填充完成');
        this.loadMissingAnalysis();
      } catch (e) {
        this.$message.error('填充失败');
      }
    },
    
    async standardizeFeatures() {
      try {
        const res = await request.get('/api/feature-engineering/preprocessing/standardize', {
          params: { method: this.standardizeMethod }
        });
        this.$message.success('标准化完成');
        console.log('标准化结果:', res.data);
      } catch (e) {
        this.$message.error('标准化失败');
      }
    },
    
    async loadOutlierDetection() {
      try {
        const res = await request.get('/api/feature-engineering/preprocessing/outlier-detection');
        this.outlierDetection = this.unwrap(res);
      } catch (e) {
        console.error('加载异常值检测失败', e);
      }
    },
    
    async loadFeatureImportance() {
      try {
        const res = await request.get('/api/feature-engineering/selection/importance');
        this.featureImportance = this.unwrap(res);
      } catch (e) {
        console.error('加载特征重要性失败', e);
      }
    },
    
    async loadCorrelation() {
      try {
        const res = await request.get('/api/feature-engineering/selection/correlation');
        this.correlation = this.unwrap(res);
      } catch (e) {
        console.error('加载相关性分析失败', e);
      }
    },
    
    getCorrelationValue(f1, f2) {
      if (!this.correlation || !this.correlation.correlationMatrix || !Array.isArray(this.correlation.correlationMatrix)) return '-';
      const arr = this.correlation.correlationMatrix;
      const item = arr.find(o => (o.feature1 === f1 && o.feature2 === f2) || (o.feature1 === f2 && o.feature2 === f1));
      return item != null && item.correlation != null ? Number(item.correlation).toFixed(2) : '-';
    },
    
    getCorrelationClass(value) {
      if (!value || value === '-') return '';
      const v = parseFloat(value);
      if (Math.abs(v) > 0.7) return 'high-correlation';
      if (Math.abs(v) > 0.4) return 'medium-correlation';
      return 'low-correlation';
    },
    
    async performOneHotEncode() {
      try {
        const res = await request.get('/api/feature-engineering/transform/one-hot', {
          params: { feature: this.oneHotFeature }
        });
        this.$message.success('独热编码完成');
        console.log('编码结果:', res.data);
      } catch (e) {
        this.$message.error('编码失败');
      }
    },
    
    async performBinning() {
      try {
        const res = await request.get('/api/feature-engineering/transform/binning', {
          params: { 
            feature: this.binFeature,
            binCount: this.binCount,
            method: this.binMethod
          }
        });
        this.$message.success('分箱完成');
        console.log('分箱结果:', res.data);
      } catch (e) {
        this.$message.error('分箱失败');
      }
    },
    
    async performFeatureCombine() {
      try {
        const res = await request.get('/api/feature-engineering/transform/combine', {
          params: { 
            features: this.combineFeatures.join(','),
            operation: this.combineOperation
          }
        });
        this.$message.success('特征组合完成');
        console.log('组合结果:', res.data);
      } catch (e) {
        this.$message.error('组合失败');
      }
    },
    
    async loadDerivedFeatures() {
      try {
        const res = await request.get('/api/feature-engineering/generate/derived');
        this.derivedFeatures = this.unwrap(res);
        this.$message.success('衍生特征生成完成');
      } catch (e) {
        this.$message.error('生成失败');
      }
    },
    
    async loadDescriptiveStats() {
      try {
        const res = await request.get('/api/feature-engineering/statistics/descriptive');
        if (res && res.data && res.data.code === 200 && res.data.data) {
          this.descriptiveStats = res.data.data;
        } else {
          console.warn('后端返回错误，使用默认数据');
          this.loadDefaultDescriptiveStats();
        }
      } catch (e) {
        console.error('加载描述性统计失败，使用默认数据', e);
        this.loadDefaultDescriptiveStats();
      }
    },

    // 加载默认描述性统计（离线数据）
    loadDefaultDescriptiveStats() {
      this.descriptiveStats = {
        statistics: [
          { feature: "土壤肥力", count: 66, mean: 22.5, median: 22.0, std: 5.3, min: 10.2, max: 38.5, q1: 18.0, q2: 25.0, skewness: 0.3, kurtosis: -0.2 },
          { feature: "土壤pH值", count: 66, mean: 6.8, median: 6.9, std: 0.8, min: 5.2, max: 8.2, q1: 6.3, q2: 7.4, skewness: -0.2, kurtosis: -0.1 },
          { feature: "年降水量", count: 66, mean: 850, median: 840, std: 180, min: 450, max: 1350, q1: 700, q2: 1000, skewness: 0.1, kurtosis: -0.3 },
          { feature: "年日照时长", count: 66, mean: 2100, median: 2050, std: 350, min: 1500, max: 2800, q1: 1850, q2: 2300, skewness: 0.2, kurtosis: -0.2 },
          { feature: "氮含量", count: 66, mean: 120, median: 115, std: 35, min: 50, max: 210, q1: 90, q2: 150, skewness: 0.4, kurtosis: 0.1 },
          { feature: "磷含量", count: 66, mean: 28, median: 26, std: 8, min: 12, max: 52, q1: 22, q2: 34, skewness: 0.3, kurtosis: 0.2 },
          { feature: "钾含量", count: 66, mean: 180, median: 175, std: 45, min: 80, max: 280, q1: 145, q2: 210, skewness: 0.2, kurtosis: -0.1 },
          { feature: "年均温", count: 66, mean: 14.5, median: 14.8, std: 2.5, min: 8.5, max: 20.5, q1: 12.5, q2: 16.5, skewness: -0.1, kurtosis: -0.2 },
          { feature: "无霜期", count: 66, mean: 195, median: 200, std: 35, min: 130, max: 260, q1: 170, q2: 220, skewness: -0.2, kurtosis: 0.1 }
        ]
      };
    },
    
    async loadDistribution() {
      try {
        const res = await request.get('/api/feature-engineering/statistics/distribution', {
          params: { 
            feature: this.distFeature,
            binCount: this.distBinCount
          }
        });
        this.distribution = this.unwrap(res);
      } catch (e) {
        this.$message.error('加载分布失败');
      }
    },
    
    async runFullPipeline() {
      this.pipelineStep = 0;
      try {
        const res = await request.get('/api/feature-engineering/pipeline/full');
        this.pipelineResult = this.unwrap(res);
        this.pipelineStep = 6;
        this.$message.success('完整流程执行完成');
      } catch (e) {
        this.$message.error('流程执行失败');
      }
    }
  }
};
</script>

<style scoped>
.feature-engineering {
  padding: 20px;
}

.stat-item {
  text-align: center;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #409eff;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 10px;
}

.importance-item {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.importance-label {
  width: 150px;
  font-weight: 500;
}

.importance-bar-container {
  flex: 1;
  height: 20px;
  background: #f0f0f0;
  border-radius: 4px;
  overflow: hidden;
  margin: 0 10px;
}

.importance-bar {
  height: 100%;
  background: linear-gradient(90deg, #409eff, #67c23a);
  border-radius: 4px;
  transition: width 0.3s;
}

.importance-value {
  width: 60px;
  text-align: right;
  font-weight: bold;
  color: #409eff;
}

.correlation-matrix {
  overflow-x: auto;
}

.matrix-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 12px;
}

.matrix-table th,
.matrix-table td {
  padding: 8px;
  text-align: center;
  border: 1px solid #ddd;
}

.matrix-table th {
  background: #f5f7fa;
  font-weight: bold;
}

.high-correlation {
  background: #f56c6c;
  color: white;
  font-weight: bold;
}

.medium-correlation {
  background: #e6a23c;
  color: white;
}

.low-correlation {
  background: #67c23a;
  color: white;
}

.derived-feature-card {
  margin-bottom: 15px;
}

.feature-name {
  font-weight: bold;
  color: #409eff;
  font-size: 16px;
  margin-bottom: 10px;
}

.feature-desc {
  color: #606266;
  font-size: 14px;
}

.distribution-chart {
  display: flex;
  justify-content: space-around;
  align-items: flex-end;
  height: 300px;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-top: 20px;
}

.distribution-bar {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex: 1;
}

.bar-label {
  font-size: 10px;
  color: #606266;
  margin-bottom: 5px;
  white-space: nowrap;
}

.bar-container {
  width: 40px;
  height: 200px;
  background: #fff;
  border-radius: 4px;
  display: flex;
  align-items: flex-end;
  overflow: hidden;
}

.bar {
  width: 100%;
  background: linear-gradient(to top, #409eff, #67c23a);
  border-radius: 4px 4px 0 0;
  transition: height 0.3s;
}

.bar-value {
  font-size: 10px;
  color: #909399;
  margin-top: 5px;
  text-align: center;
}
</style>