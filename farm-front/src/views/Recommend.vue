<template>
  <div class="recommend-container">
    <!-- 选择耕地 -->
    <el-card shadow="hover" class="search-card">
      <el-row :gutter="20" type="flex" align="middle">
        <el-col :span="8">
          <el-select
            v-model="selectedLandCode"
            placeholder="请选择耕地编号"
            filterable
            style="width: 100%;"
          >
            <el-option
              v-for="item in farmLandList"
              :key="item.landCode"
              :label="item.landCode + ' (肥力:' + item.soilFertility + ', pH:' + item.soilPh + ')'"
              :value="item.landCode"
            ></el-option>
          </el-select>
        </el-col>
        <el-col :span="8">
          <el-radio-group v-model="recommendType" size="medium">
            <el-radio-button label="smart">智能推荐</el-radio-button>
            <el-radio-button label="ml">机器学习</el-radio-button>
            <el-radio-button label="cf">协同过滤</el-radio-button>
            <el-radio-button label="seasonal">季节推荐</el-radio-button>
          </el-radio-group>
        </el-col>
        <el-col :span="4">
          <el-button type="primary" icon="el-icon-magic-stick" :loading="loading" @click="handleRecommend">
            开始推荐
          </el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 推荐结果 -->
    <div v-if="result">
      <!-- ========== 智能推荐（原有） ========== -->
      <template v-if="recommendType === 'smart'">
        <el-card shadow="hover" style="margin-top: 20px;">
          <div slot="header" class="card-header">
            <span class="card-title"><i class="el-icon-place"></i> 耕地信息 - {{ result.landCode }}</span>
            <div>
              <el-tag :type="clusterTagType(result.clusterLabel)" effect="dark" style="margin-right: 8px;">
                {{ clusterName(result.clusterLabel) }}
              </el-tag>
              <el-tag v-if="result.matchDegree" type="success" effect="plain">
                匹配度 {{ result.matchDegree }}%
              </el-tag>
            </div>
          </div>
          <el-descriptions :column="5" border size="small">
            <el-descriptions-item label="土壤肥力">{{ result.farmLand ? result.farmLand.soilFertility : '-' }} g/kg</el-descriptions-item>
            <el-descriptions-item label="土壤pH">{{ result.farmLand ? result.farmLand.soilPh : '-' }}</el-descriptions-item>
            <el-descriptions-item label="降水量">{{ result.farmLand ? result.farmLand.rainfall : '-' }} mm</el-descriptions-item>
            <el-descriptions-item label="日照">{{ result.farmLand ? result.farmLand.sunshine : '-' }} h</el-descriptions-item>
            <el-descriptions-item label="氮含量">{{ (result.farmLand && result.farmLand.nitrogen) || '-' }} mg/kg</el-descriptions-item>
            <el-descriptions-item label="磷含量">{{ (result.farmLand && result.farmLand.phosphorus) || '-' }} mg/kg</el-descriptions-item>
            <el-descriptions-item label="钾含量">{{ (result.farmLand && result.farmLand.potassium) || '-' }} mg/kg</el-descriptions-item>
            <el-descriptions-item label="土壤质地">{{ (result.farmLand && result.farmLand.soilTexture) || '-' }}</el-descriptions-item>
            <el-descriptions-item label="年均温">{{ (result.farmLand && result.farmLand.avgTemperature) || '-' }} ℃</el-descriptions-item>
            <el-descriptions-item label="无霜期">{{ (result.farmLand && result.farmLand.frostFreePeriod) || '-' }} 天</el-descriptions-item>
          </el-descriptions>
        </el-card>

        <!-- 推荐理由 -->
        <el-card shadow="hover" style="margin-top: 20px;" v-if="result.recommendReason">
          <div slot="header" class="card-header">
            <span class="card-title"><i class="el-icon-document"></i> 智能分析报告</span>
          </div>
          <el-alert
            :title="result.recommendReason"
            type="info"
            :closable="false"
            show-icon
          ></el-alert>
          <div v-if="result.clusterOverview && result.clusterOverview.length > 0" style="margin-top: 16px;">
            <span style="font-size: 14px; color: #606266; font-weight: bold;">各类型耕地匹配度：</span>
            <div style="display: flex; gap: 16px; margin-top: 10px; flex-wrap: wrap;">
              <div v-for="item in result.clusterOverview" :key="item.clusterLabel" class="cluster-match-item"
                :class="{ 'cluster-match-primary': item.isPrimary }">
                <div class="cluster-match-name">{{ item.clusterName }}</div>
                <el-progress
                  type="circle"
                  :percentage="Math.round(item.matchDegree)"
                  :width="70"
                  :stroke-width="6"
                  :color="getMatchColor(item.matchDegree)"
                ></el-progress>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 数据集推荐 -->
        <el-card v-if="result.datasetSuggestedCrops && result.datasetSuggestedCrops.length > 0" shadow="hover" style="margin-top: 20px;">
          <div slot="header" class="card-header">
            <span class="card-title"><i class="el-icon-data-analysis"></i> 数据集推荐参考</span>
          </div>
          <div class="dataset-crops-tags">
            <el-tag
              v-for="(name, idx) in result.datasetSuggestedCrops"
              :key="idx"
              type="success"
              effect="plain"
              size="medium"
              style="margin: 4px 8px 4px 0;"
            >
              {{ name }}
            </el-tag>
          </div>
        </el-card>

        <!-- 主推荐作物 -->
        <el-card shadow="hover" style="margin-top: 20px;">
          <div slot="header" class="card-header">
            <span class="card-title"><i class="el-icon-cherry"></i> 最佳推荐作物</span>
            <span class="card-info">共推荐 {{ (result.adaptCrops || []).length }} 种作物</span>
          </div>
          <el-table :data="result.adaptCrops || []" border stripe
            :header-cell-style="{ background: '#f0f9eb', color: '#67c23a', fontWeight: 'bold' }">
            <el-table-column type="index" label="排名" align="center" width="70">
              <template slot-scope="scope">
                <el-tag :type="scope.$index === 0 ? 'danger' : scope.$index === 1 ? 'warning' : 'info'" effect="dark">
                  {{ scope.$index + 1 }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="cropName" label="作物名称" align="center" width="110">
              <template slot-scope="scope">
                <span style="font-weight: bold; font-size: 15px;"><i class="el-icon-cherry" style="color: #67c23a;"></i> {{ scope.row.cropName }}</span>
              </template>
            </el-table-column>
            <el-table-column label="综合评分" align="center" width="110">
              <template slot-scope="scope">
                <span class="score-text">{{ scope.row.matchScore }}</span>
              </template>
            </el-table-column>
            <el-table-column label="匹配度" align="center" width="130">
              <template slot-scope="scope">
                <el-progress
                  :percentage="Math.round(scope.row.matchDegree)"
                  :color="getMatchColor(scope.row.matchDegree)"
                  :stroke-width="14"
                  :text-inside="true"
                  style="width: 100px;"
                ></el-progress>
              </template>
            </el-table-column>
            <el-table-column label="置信度" align="center" width="80">
              <template slot-scope="scope">
                <el-tag
                  :type="scope.row.confidence === '高' ? 'success' : scope.row.confidence === '中' ? 'warning' : 'info'"
                  size="small"
                >{{ scope.row.confidence }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="economicBenefit" label="经济效益" align="center" width="120">
              <template slot-scope="scope">
                <span style="color: #f56c6c; font-weight: bold; font-size: 16px;">{{ (scope.row.economicBenefit || 0).toLocaleString() }}</span>
              </template>
            </el-table-column>
            <el-table-column label="推荐理由" show-overflow-tooltip>
              <template slot-scope="scope">
                <el-popover placement="top-start" width="350" trigger="hover" :content="scope.row.recommendReason">
                  <span slot="reference" class="suggestion-text"><i class="el-icon-info"></i> {{ scope.row.recommendReason }}</span>
                </el-popover>
              </template>
            </el-table-column>
            <el-table-column label="操作" align="center" width="180">
              <template slot-scope="scope">
                <el-button size="mini" type="warning" icon="el-icon-star-off" @click="handleFavorite(scope.row)">收藏</el-button>
                <el-button size="mini" type="success" icon="el-icon-notebook-2" @click="handleAddPlanting(scope.row)">种植</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>

        <!-- 跨聚类推荐 -->
        <el-card shadow="hover" style="margin-top: 20px;" v-if="result.crossClusterCrops && result.crossClusterCrops.length > 0">
          <div slot="header" class="card-header">
            <span class="card-title"><i class="el-icon-discover"></i> 扩展推荐（跨类型）</span>
          </div>
          <el-table :data="result.crossClusterCrops" border stripe size="small"
            :header-cell-style="{ background: '#fdf6ec', color: '#e6a23c', fontWeight: 'bold' }">
            <el-table-column type="index" label="#" align="center" width="50"></el-table-column>
            <el-table-column prop="cropName" label="作物名称" align="center" width="110"></el-table-column>
            <el-table-column label="综合评分" align="center" width="100">
              <template slot-scope="scope">
                <span class="score-text-sm">{{ scope.row.matchScore }}</span>
              </template>
            </el-table-column>
            <el-table-column label="匹配度" align="center" width="120">
              <template slot-scope="scope">
                <el-progress
                  :percentage="Math.round(scope.row.matchDegree)"
                  :color="getMatchColor(scope.row.matchDegree)"
                  :stroke-width="12"
                  :text-inside="true"
                  style="width: 90px;"
                ></el-progress>
              </template>
            </el-table-column>
            <el-table-column label="适应类型" align="center" width="140">
              <template slot-scope="scope">
                <el-tag :type="clusterTagType(scope.row.adaptClusterLabel)" size="small">
                  {{ clusterName(scope.row.adaptClusterLabel) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="economicBenefit" label="经济效益" align="center" width="120"></el-table-column>
            <el-table-column label="推荐理由" show-overflow-tooltip>
              <template slot-scope="scope">
                {{ scope.row.recommendReason }}
              </template>
            </el-table-column>
            <el-table-column label="操作" align="center" width="180">
              <template slot-scope="scope">
                <el-button size="mini" type="warning" icon="el-icon-star-off" @click="handleFavorite(scope.row)">收藏</el-button>
                <el-button size="mini" type="success" icon="el-icon-notebook-2" @click="handleAddPlanting(scope.row)">种植</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </template>

      <!-- ========== 机器学习推荐 ========== -->
      <template v-else-if="recommendType === 'ml'">
        <!-- 算法选择 -->
        <el-card shadow="hover" style="margin-top: 20px;">
          <div slot="header" class="card-header">
            <span class="card-title"><i class="el-icon-cpu"></i> 机器学习推荐</span>
            <el-radio-group v-model="mlAlgorithm" size="small" @change="handleRecommend">
              <el-radio-button label="ensemble">综合推荐</el-radio-button>
              <el-radio-button label="rf">随机森林</el-radio-button>
              <el-radio-button label="nn">神经网络</el-radio-button>
            </el-radio-group>
          </div>

          <!-- 特征重要性 -->
          <div v-if="mlResult.featureImportance">
            <h4 style="color: #409EFF; margin-bottom: 10px;">特征重要性分析</h4>
            <el-row :gutter="20">
              <el-col :span="8" v-for="(value, key) in mlResult.featureImportance" :key="key">
                <div class="feature-item">
                  <span class="feature-name">{{ getFeatureName(key) }}</span>
                  <el-progress :percentage="Math.round(value * 100)" :color="getFeatureColor(value)"></el-progress>
                </div>
              </el-col>
            </el-row>
          </div>

          <!-- 综合推荐结果 -->
          <div v-if="mlResult.combinedRecommendations && mlResult.combinedRecommendations.length > 0" style="margin-top: 20px;">
            <h4 style="color: #67c23a; margin-bottom: 10px;">综合推荐作物（随机森林 + 神经网络）</h4>
            <el-table :data="mlResult.combinedRecommendations" border stripe
              :header-cell-style="{ background: '#f0f9eb', color: '#67c23a', fontWeight: 'bold' }">
              <el-table-column type="index" label="排名" align="center" width="70">
                <template slot-scope="scope">
                  <el-tag :type="scope.$index === 0 ? 'danger' : scope.$index === 1 ? 'warning' : 'info'" effect="dark">
                    {{ scope.$index + 1 }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="cropName" label="作物名称" align="center"></el-table-column>
              <el-table-column label="ML评分" align="center">
                <template slot-scope="scope">
                  <span class="score-text">{{ scope.row.mlScore }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="economicBenefit" label="经济效益(元/亩)" align="center">
                <template slot-scope="scope">
                  <span style="color: #f56c6c; font-weight: bold;">{{ (scope.row.economicBenefit || 0).toLocaleString() }}</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" align="center" width="180">
                <template slot-scope="scope">
                  <el-button size="mini" type="warning" icon="el-icon-star-off" @click="handleFavorite(scope.row)">收藏</el-button>
                  <el-button size="mini" type="success" icon="el-icon-notebook-2" @click="handleAddPlanting(scope.row)">种植</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>

          <!-- 算法说明 -->
          <el-alert
            v-if="mlAlgorithm === 'rf'"
            title="随机森林算法说明"
            type="info"
            :closable="false"
            style="margin-top: 20px;"
          >
            随机森林通过构建多棵决策树并综合它们的预测结果来进行推荐。每棵树的训练使用了不同的样本和特征子集，这种"集成学习"方式可以有效减少过拟合，提高推荐的准确性和稳定性。
          </el-alert>
          <el-alert
            v-else-if="mlAlgorithm === 'nn'"
            title="神经网络算法说明"
            type="info"
            :closable="false"
            style="margin-top: 20px;"
          >
            神经网络（MLP）通过模拟人脑神经元的连接方式，从耕地特征中学习非线性关系。三层隐藏层(64-32-16)可以捕获复杂的土壤-作物匹配模式，提供更精准的推荐。
          </el-alert>
        </el-card>
      </template>

      <!-- ========== 协同过滤推荐 ========== -->
      <template v-else-if="recommendType === 'cf'">
        <el-card shadow="hover" style="margin-top: 20px;">
          <div slot="header" class="card-header">
            <span class="card-title"><i class="el-icon-user"></i> 协同过滤推荐</span>
            <span class="card-info">基于相似用户的推荐</span>
          </div>

          <!-- 用户画像 -->
          <div v-if="cfResult.userProfile">
            <el-row :gutter="20">
              <el-col :span="8">
                <el-statistic title="交互作物数" :value="cfResult.userProfile.uniqueCrops || 0"></el-statistic>
              </el-col>
              <el-col :span="8">
                <el-statistic title="总交互次数" :value="cfResult.userProfile.totalInteractions || 0"></el-statistic>
              </el-col>
              <el-col :span="8">
                <el-statistic title="相似用户数" :value="(cfResult.similarUsers || []).length"></el-statistic>
              </el-col>
            </el-row>
          </div>

          <!-- 相似用户 -->
          <div v-if="cfResult.similarUsers && cfResult.similarUsers.length > 0" style="margin-top: 20px;">
            <h4 style="color: #409EFF; margin-bottom: 10px;">与您相似的用户</h4>
            <div class="similar-users">
              <el-tag v-for="user in cfResult.similarUsers" :key="user.user_id" type="info" style="margin: 4px;">
                用户{{ user.user_id }} (相似度: {{ (user.similarity * 100).toFixed(1) }}%)
              </el-tag>
            </div>
          </div>

          <!-- 推荐列表 -->
          <div v-if="cfResult.recommendations && cfResult.recommendations.length > 0" style="margin-top: 20px;">
            <h4 style="color: #67c23a; margin-bottom: 10px;">为您推荐的作物</h4>
            <el-table :data="cfResult.recommendations" border stripe
              :header-cell-style="{ background: '#f0f9eb', color: '#67c23a', fontWeight: 'bold' }">
              <el-table-column type="index" label="排名" align="center" width="70">
                <template slot-scope="scope">
                  <el-tag :type="scope.$index === 0 ? 'danger' : scope.$index === 1 ? 'warning' : 'info'" effect="dark">
                    {{ scope.$index + 1 }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="cropName" label="作物名称" align="center"></el-table-column>
              <el-table-column label="推荐分数" align="center">
                <template slot-scope="scope">
                  <span class="score-text">{{ scope.row.score }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="reason" label="推荐理由" align="center"></el-table-column>
              <el-table-column prop="economicBenefit" label="经济效益" align="center">
                <template slot-scope="scope">
                  <span style="color: #f56c6c; font-weight: bold;">{{ (scope.row.economicBenefit || 0).toLocaleString() }}</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" align="center" width="180">
                <template slot-scope="scope">
                  <el-button size="mini" type="warning" icon="el-icon-star-off" @click="handleFavorite(scope.row)">收藏</el-button>
                  <el-button size="mini" type="success" icon="el-icon-notebook-2" @click="handleAddPlanting(scope.row)">种植</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>

          <el-empty v-else description="暂无推荐，请先进行一些种植或评价操作"></el-empty>

          <!-- 算法说明 -->
          <el-alert
            title="协同过滤算法说明"
            type="info"
            :closable="false"
            style="margin-top: 20px;"
          >
            协同过滤推荐通过分析您与相似用户的历史行为，发现与您有相似偏好的用户喜欢的作物，从而进行推荐。这种方法可以发现您可能感兴趣但从未尝试过的作物。
          </el-alert>
        </el-card>
      </template>

      <!-- ========== 季节性推荐 ========== -->
      <template v-else-if="recommendType === 'seasonal'">
        <el-card shadow="hover" style="margin-top: 20px;">
          <div slot="header" class="card-header">
            <span class="card-title"><i class="el-icon-calendar"></i> 季节性推荐</span>
            <div>
              <el-tag type="success">当前季节: {{ getSeasonName(seasonalResult.currentSeason) }}</el-tag>
              <el-tag type="info" style="margin-left: 10px;">当前月份: {{ seasonalResult.currentMonth }}月</el-tag>
            </div>
          </div>

          <!-- 推荐的作物 -->
          <div v-if="seasonalResult.recommendedCrops && seasonalResult.recommendedCrops.length > 0">
            <h4 style="color: #67c23a; margin-bottom: 10px;">当前季节适宜种植的作物</h4>
            <el-table :data="seasonalResult.recommendedCrops" border stripe
              :header-cell-style="{ background: '#f0f9eb', color: '#67c23a', fontWeight: 'bold' }">
              <el-table-column type="index" label="排名" align="center" width="70">
                <template slot-scope="scope">
                  <el-tag :type="scope.$index === 0 ? 'danger' : scope.$index === 1 ? 'warning' : 'info'" effect="dark">
                    {{ scope.$index + 1 }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="cropName" label="作物名称" align="center"></el-table-column>
              <el-table-column label="温度匹配度" align="center" width="120">
                <template slot-scope="scope">
                  <el-progress
                    :percentage="Math.round(scope.row.temperatureScore)"
                    :color="getMatchColor(scope.row.temperatureScore)"
                    :stroke-width="12"
                  ></el-progress>
                </template>
              </el-table-column>
              <el-table-column label="种植期" align="center">
                <template slot-scope="scope">
                  <el-tag :type="scope.row.inPlantingPeriod ? 'success' : 'info'" size="small">
                    {{ scope.row.inPlantingPeriod ? '当前适宜' : scope.row.plantingStartMonth + '-' + scope.row.plantingEndMonth + '月' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="生长周期" align="center">
                <template slot-scope="scope">
                  {{ scope.row.growthDays ? scope.row.growthDays + '天' : '-' }}
                </template>
              </el-table-column>
              <el-table-column label="水分需求" align="center">
                <template slot-scope="scope">
                  <el-tag :type="scope.row.waterRequirement === 'HIGH' ? 'warning' : scope.row.waterRequirement === 'LOW' ? 'success' : 'info'" size="small">
                    {{ getWaterRequirement(scope.row.waterRequirement) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="economicBenefit" label="经济效益" align="center">
                <template slot-scope="scope">
                  <span style="color: #f56c6c; font-weight: bold;">{{ (scope.row.economicBenefit || 0).toLocaleString() }}</span>
                </template>
              </el-table-column>
              <el-table-column label="推荐理由" show-overflow-tooltip>
                <template slot-scope="scope">
                  {{ scope.row.recommendReason }}
                </template>
              </el-table-column>
              <el-table-column label="操作" align="center" width="180">
                <template slot-scope="scope">
                  <el-button size="mini" type="warning" icon="el-icon-star-off" @click="handleFavorite(scope.row)">收藏</el-button>
                  <el-button size="mini" type="success" icon="el-icon-notebook-2" @click="handleAddPlanting(scope.row)">种植</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>

          <el-empty v-else description="暂无季节性推荐数据"></el-empty>

          <!-- 算法说明 -->
          <el-alert
            title="季节性推荐说明"
            type="info"
            :closable="false"
            style="margin-top: 20px;"
          >
            季节性推荐根据当前季节和温度条件，推荐最适合当前时令种植的作物。系统会分析作物所需的温度范围、生长周期、水分需求等因素，结合您耕地的实际条件，给出最合适的推荐。
          </el-alert>
        </el-card>
      </template>
    </div>

    <el-card shadow="hover" v-else style="margin-top: 20px;">
      <el-empty description="请选择耕地并点击开始推荐"></el-empty>
    </el-card>
  </div>
</template>

<script>
export default {
  name: "SmartRecommend",
  data() {
    return {
      loading: false,
      farmLandList: [],
      selectedLandCode: "",
      result: null,
      recommendType: "smart",
      mlAlgorithm: "ensemble",
      mlResult: {},
      cfResult: {},
      seasonalResult: {}
    };
  },
  mounted() {
    this.loadFarmLands();
  },
  methods: {
    clusterName(label) {
      const names = {
        0: '中等肥力碱性型',
        1: '高肥力高钾型',
        2: '低肥力低氮型',
        3: '良好肥力均衡型'
      };
      return names[label] || ('Cluster ' + label);
    },
    clusterTagType(label) {
      return ['primary', 'success', 'warning', 'danger'][label] || 'info';
    },
    getMatchColor(degree) {
      if (degree >= 80) return '#67c23a';
      if (degree >= 60) return '#e6a23c';
      return '#f56c6c';
    },
    getFeatureName(key) {
      const names = {
        soilFertility: '土壤肥力',
        soilPh: '土壤pH',
        rainfall: '降水量',
        sunshine: '日照时长',
        nitrogen: '氮含量',
        phosphorus: '磷含量',
        potassium: '钾含量',
        avgTemperature: '年均温'
      };
      return names[key] || key;
    },
    getFeatureColor(value) {
      if (value >= 0.15) return '#67c23a';
      if (value >= 0.1) return '#e6a23c';
      return '#f56c6c';
    },
    getSeasonName(season) {
      const names = { SPRING: '春季', SUMMER: '夏季', AUTUMN: '秋季', WINTER: '冬季' };
      return names[season] || season;
    },
    getWaterRequirement(level) {
      const names = { HIGH: '高', MEDIUM: '中', LOW: '低' };
      return names[level] || level;
    },
    async loadFarmLands() {
      try {
        const res = await this.$axios.get("/farmLand/list");
        if (res.data.code === 200) {
          this.farmLandList = res.data.data || [];
        }
      } catch (e) {
        console.error(e);
      }
    },
    async handleRecommend() {
      if (!this.selectedLandCode) {
        this.$message.warning("请先选择耕地");
        return;
      }
      this.loading = true;
      try {
        if (this.recommendType === 'smart') {
          const res = await this.$axios.get("/farmLand/recommendCrop", {
            params: { landCode: this.selectedLandCode }
          });
          if (res.data.code === 200) {
            this.result = res.data.data;
            this.$message.success("智能推荐完成");
          } else {
            this.$message.error(res.data.msg || "推荐失败");
          }
        } else if (this.recommendType === 'ml') {
          let url = "/farmLand/recommend/ensemble";
          if (this.mlAlgorithm === 'rf') url = "/farmLand/recommend/randomForest";
          else if (this.mlAlgorithm === 'nn') url = "/farmLand/recommend/neuralNetwork";

          const res = await this.$axios.get(url, {
            params: { landCode: this.selectedLandCode }
          });
          if (res.data.code === 200) {
            this.mlResult = res.data.data || {};
            this.result = { mlResult: this.mlResult };
            this.$message.success("机器学习推荐完成");
          } else {
            this.$message.error(res.data.msg || "推荐失败");
          }
        } else if (this.recommendType === 'cf') {
          const res = await this.$axios.get("/farmLand/recommend/collaborative", {
            params: { limit: 10 }
          });
          if (res.data.code === 200) {
            this.cfResult = res.data.data || {};
            this.result = { cfResult: this.cfResult };
            this.$message.success("协同过滤推荐完成");
          } else {
            this.$message.error(res.data.msg || "推荐失败");
          }
        } else if (this.recommendType === 'seasonal') {
          const res = await this.$axios.get("/farmLand/recommend/seasonal", {
            params: { landCode: this.selectedLandCode }
          });
          if (res.data.code === 200) {
            this.seasonalResult = res.data.data || {};
            this.result = { seasonalResult: this.seasonalResult };
            this.$message.success("季节性推荐完成");
          } else {
            this.$message.error(res.data.msg || "推荐失败");
          }
        }
      } catch (e) {
        this.$message.error("推荐请求失败");
      } finally {
        this.loading = false;
      }
    },
    async handleFavorite(crop) {
      try {
        const res = await this.$axios.post("/favorite/add", {
          farmLandCode: this.selectedLandCode,
          cropId: crop.cropId || crop.id
        });
        if (res.data.code === 200) {
          this.$message.success("收藏成功");
          // 记录行为
          await this.$axios.post("/farmLand/behavior/record", null, {
            params: { cropId: crop.cropId || crop.id, behaviorType: 'FAVORITE', farmLandCode: this.selectedLandCode }
          });
        } else {
          this.$message.error(res.data.msg || "收藏失败");
        }
      } catch (e) {
        this.$message.error("收藏请求失败");
      }
    },
    async handleAddPlanting(crop) {
      try {
        const res = await this.$axios.post("/planting/add", {
          farmLandCode: this.selectedLandCode,
          cropId: crop.cropId || crop.id,
          status: "PLANNED"
        });
        if (res.data.code === 200) {
          this.$message.success("已添加到种植计划");
          // 记录行为
          await this.$axios.post("/farmLand/behavior/record", null, {
            params: { cropId: crop.cropId || crop.id, behaviorType: 'PLANT', farmLandCode: this.selectedLandCode }
          });
        } else {
          this.$message.error(res.data.msg || "添加失败");
        }
      } catch (e) {
        this.$message.error("请求失败");
      }
    }
  }
};
</script>

<style scoped>
.search-card { border-radius: 12px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.card-title { font-weight: bold; font-size: 16px; color: #303133; }
.card-title i { margin-right: 8px; color: #409EFF; }
.card-info { color: #909399; font-size: 14px; }

.score-text { color: #409EFF; font-weight: bold; font-size: 18px; }
.score-text-sm { color: #409EFF; font-weight: bold; font-size: 15px; }

.cluster-match-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px 16px;
  border-radius: 8px;
  background: #f5f7fa;
  min-width: 100px;
}
.cluster-match-primary { background: #f0f9eb; border: 1px solid #c2e7b0; }
.cluster-match-name { font-size: 12px; color: #606266; margin-bottom: 8px; font-weight: bold; }

.suggestion-text { cursor: pointer; color: #606266; }
.suggestion-text:hover { color: #409EFF; }

.dataset-crops-tags { display: flex; flex-wrap: wrap; align-items: center; }

.feature-item { margin-bottom: 10px; }
.feature-name { display: block; margin-bottom: 5px; font-size: 14px; color: #606266; }

.similar-users { display: flex; flex-wrap: wrap; gap: 8px; }
</style>
