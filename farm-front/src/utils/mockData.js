/**
 * 真实数据样本 - 当后端服务不可用时使用
 * 数据来源：耕地质量等级调查评价数据集 + Crop_Recommendation / Crop_recommendation2 / Crop Recommendation using Soil Properties and Weather Prediction 三个作物推荐数据集 + data_core数据集
 * 数据结构与后端API返回格式一致
 */

// 耕地数据样本（15条，来源于鄄城县耕地质量等级调查评价数据）
export const mockFarmLandList = [
  { id: 1, landCode: 'FL001', soilFertility: 18.50, soilPh: 8.27, rainfall: 643.9, sunshine: 2355.0, nitrogen: 90.7, phosphorus: 13.5, potassium: 185.0, soilTexture: '壤土', avgTemperature: 13.4, frostFreePeriod: 202, clusterLabel: 2, createTime: '2025-01-15 10:30:00' },
  { id: 2, landCode: 'FL003', soilFertility: 19.50, soilPh: 8.26, rainfall: 588.7, sunshine: 2434.4, nitrogen: 111.6, phosphorus: 13.5, potassium: 80.0, soilTexture: '壤土', avgTemperature: 13.0, frostFreePeriod: 201, clusterLabel: 0, createTime: '2025-01-16 14:20:00' },
  { id: 3, landCode: 'FL005', soilFertility: 19.20, soilPh: 7.76, rainfall: 650.1, sunshine: 2433.9, nitrogen: 114.9, phosphorus: 38.0, potassium: 92.0, soilTexture: '砂壤土', avgTemperature: 13.7, frostFreePeriod: 203, clusterLabel: 3, createTime: '2025-01-17 09:15:00' },
  { id: 4, landCode: 'FL010', soilFertility: 12.00, soilPh: 7.92, rainfall: 592.5, sunshine: 2534.5, nitrogen: 95.6, phosphorus: 13.2, potassium: 186.0, soilTexture: '壤土', avgTemperature: 13.1, frostFreePeriod: 204, clusterLabel: 2, createTime: '2025-01-18 16:45:00' },
  { id: 5, landCode: 'FL011', soilFertility: 22.80, soilPh: 7.92, rainfall: 662.9, sunshine: 2473.7, nitrogen: 141.6, phosphorus: 38.0, potassium: 236.0, soilTexture: '壤土', avgTemperature: 14.3, frostFreePeriod: 213, clusterLabel: 1, createTime: '2025-01-19 11:00:00' },
  { id: 6, landCode: 'FL017', soilFertility: 18.70, soilPh: 7.98, rainfall: 596.3, sunshine: 2425.9, nitrogen: 141.7, phosphorus: 30.0, potassium: 144.0, soilTexture: '壤土', avgTemperature: 14.5, frostFreePeriod: 215, clusterLabel: 3, createTime: '2025-01-20 08:30:00' },
  { id: 7, landCode: 'FL022', soilFertility: 22.50, soilPh: 8.29, rainfall: 625.9, sunshine: 2403.0, nitrogen: 128.3, phosphorus: 26.0, potassium: 232.0, soilTexture: '壤土', avgTemperature: 13.4, frostFreePeriod: 212, clusterLabel: 1, createTime: '2025-01-21 13:20:00' },
  { id: 8, landCode: 'FL033', soilFertility: 13.10, soilPh: 8.15, rainfall: 609.8, sunshine: 2477.8, nitrogen: 53.8, phosphorus: 23.0, potassium: 198.0, soilTexture: '壤土', avgTemperature: 13.9, frostFreePeriod: 199, clusterLabel: 2, createTime: '2025-01-22 15:10:00' },
  { id: 9, landCode: 'FL035', soilFertility: 20.00, soilPh: 7.83, rainfall: 671.8, sunshine: 2469.8, nitrogen: 135.7, phosphorus: 21.0, potassium: 134.0, soilTexture: '粘土', avgTemperature: 13.7, frostFreePeriod: 198, clusterLabel: 3, createTime: '2025-01-23 10:45:00' },
  { id: 10, landCode: 'FL039', soilFertility: 17.70, soilPh: 8.27, rainfall: 656.6, sunshine: 2375.7, nitrogen: 130.3, phosphorus: 15.5, potassium: 148.0, soilTexture: '壤土', avgTemperature: 13.7, frostFreePeriod: 212, clusterLabel: 0, createTime: '2025-01-24 12:00:00' },
  { id: 11, landCode: 'FL043', soilFertility: 21.60, soilPh: 8.31, rainfall: 625.1, sunshine: 2399.6, nitrogen: 115.8, phosphorus: 26.0, potassium: 260.0, soilTexture: '粘土', avgTemperature: 13.1, frostFreePeriod: 195, clusterLabel: 1, createTime: '2025-01-25 09:30:00' },
  { id: 12, landCode: 'FL047', soilFertility: 18.20, soilPh: 7.93, rainfall: 601.4, sunshine: 2376.5, nitrogen: 83.6, phosphorus: 25.0, potassium: 107.0, soilTexture: '壤土', avgTemperature: 14.4, frostFreePeriod: 213, clusterLabel: 2, createTime: '2025-01-26 11:15:00' },
  { id: 13, landCode: 'FL054', soilFertility: 22.50, soilPh: 8.06, rainfall: 667.4, sunshine: 2365.1, nitrogen: 134.8, phosphorus: 27.0, potassium: 262.0, soilTexture: '壤土', avgTemperature: 14.2, frostFreePeriod: 212, clusterLabel: 1, createTime: '2025-01-27 14:00:00' },
  { id: 14, landCode: 'FL060', soilFertility: 20.90, soilPh: 8.11, rainfall: 646.2, sunshine: 2447.3, nitrogen: 123.5, phosphorus: 34.0, potassium: 104.0, soilTexture: '壤土', avgTemperature: 13.3, frostFreePeriod: 201, clusterLabel: 3, createTime: '2025-01-28 16:30:00' },
  { id: 15, landCode: 'FL064', soilFertility: 18.60, soilPh: 8.09, rainfall: 586.9, sunshine: 2363.6, nitrogen: 97.4, phosphorus: 10.5, potassium: 87.0, soilTexture: '砂壤土', avgTemperature: 14.3, frostFreePeriod: 207, clusterLabel: 0, createTime: '2025-01-29 10:00:00' }
]

// 作物数据（来源于Crop_recommendation数据集 + data_core肥料数据集）
export const mockCropList = [
  { id: 1, cropName: '小麦', adaptClusterLabel: 0, economicBenefit: 1200, plantingSuggestion: '数据集分析: 适宜N=40mg/kg, P=68mg/kg, K=80mg/kg, pH 7.3。推荐施用尿素(Urea)', createTime: '2025-01-10 09:00:00' },
  { id: 2, cropName: '鹰嘴豆', adaptClusterLabel: 0, economicBenefit: 1100, plantingSuggestion: '数据集分析: 适宜N=40mg/kg, P=68mg/kg, K=80mg/kg, pH 7.3。豆科固氮作物，适合偏碱土壤', createTime: '2025-01-10 09:10:00' },
  { id: 3, cropName: '扁豆', adaptClusterLabel: 0, economicBenefit: 950, plantingSuggestion: '数据集分析: 适宜N=19mg/kg, P=68mg/kg, K=19mg/kg, pH 6.9。耐碱性强，短生育期', createTime: '2025-01-10 09:20:00' },
  { id: 4, cropName: '橙子', adaptClusterLabel: 0, economicBenefit: 3500, plantingSuggestion: '数据集分析: 适宜N=20mg/kg, P=17mg/kg, K=10mg/kg, pH 7.0。经济效益高', createTime: '2025-01-10 09:30:00' },
  { id: 5, cropName: '石榴', adaptClusterLabel: 0, economicBenefit: 4200, plantingSuggestion: '数据集分析: 适宜N=19mg/kg, P=19mg/kg, K=40mg/kg, pH 6.4。耐旱耐碱', createTime: '2025-01-10 09:40:00' },
  { id: 6, cropName: '黑豆', adaptClusterLabel: 0, economicBenefit: 1050, plantingSuggestion: '数据集分析: 适宜N=40mg/kg, P=68mg/kg, K=19mg/kg, pH 7.1。耐碱固氮作物', createTime: '2025-01-10 09:50:00' },
  { id: 7, cropName: '水稻', adaptClusterLabel: 1, economicBenefit: 1500, plantingSuggestion: '数据集分析: 适宜N=80mg/kg, P=48mg/kg, K=40mg/kg, pH 6.4, 降水236mm。推荐施用尿素', createTime: '2025-01-10 10:00:00' },
  { id: 8, cropName: '玉米', adaptClusterLabel: 1, economicBenefit: 1800, plantingSuggestion: '数据集分析: 适宜N=78mg/kg, P=48mg/kg, K=20mg/kg, pH 6.3。推荐施用尿素(Urea)', createTime: '2025-01-10 10:10:00' },
  { id: 9, cropName: '棉花', adaptClusterLabel: 1, economicBenefit: 2200, plantingSuggestion: '数据集分析: 适宜N=118mg/kg, P=46mg/kg, K=20mg/kg, pH 6.9。推荐14-35-14复合肥', createTime: '2025-01-10 10:20:00' },
  { id: 10, cropName: '黄麻', adaptClusterLabel: 1, economicBenefit: 1600, plantingSuggestion: '数据集分析: 适宜N=78mg/kg, P=47mg/kg, K=40mg/kg, pH 6.7。纤维作物，需高肥力', createTime: '2025-01-10 10:30:00' },
  { id: 11, cropName: '咖啡', adaptClusterLabel: 1, economicBenefit: 5500, plantingSuggestion: '数据集分析: 适宜N=101mg/kg, P=29mg/kg, K=30mg/kg, pH 6.8。经济价值高', createTime: '2025-01-10 10:40:00' },
  { id: 12, cropName: '香蕉', adaptClusterLabel: 1, economicBenefit: 3800, plantingSuggestion: '数据集分析: 适宜N=100mg/kg, P=82mg/kg, K=50mg/kg, pH 6.0。需高肥高钾土壤', createTime: '2025-01-10 10:50:00' },
  { id: 13, cropName: '绿豆', adaptClusterLabel: 2, economicBenefit: 1300, plantingSuggestion: '数据集分析: 适宜N=21mg/kg, P=47mg/kg, K=20mg/kg, pH 6.7。耐瘠薄固氮作物', createTime: '2025-01-10 11:00:00' },
  { id: 14, cropName: '蛾豆', adaptClusterLabel: 2, economicBenefit: 1000, plantingSuggestion: '数据集分析: 适宜N=21mg/kg, P=48mg/kg, K=20mg/kg, pH 6.8。耐旱耐瘠薄', createTime: '2025-01-10 11:10:00' },
  { id: 15, cropName: '木豆', adaptClusterLabel: 2, economicBenefit: 1150, plantingSuggestion: '数据集分析: 适宜N=21mg/kg, P=68mg/kg, K=20mg/kg, pH 5.8。多年生豆科灌木', createTime: '2025-01-10 11:20:00' },
  { id: 16, cropName: '芸豆', adaptClusterLabel: 2, economicBenefit: 1400, plantingSuggestion: '数据集分析: 适宜N=21mg/kg, P=68mg/kg, K=20mg/kg, pH 5.8。喜凉豆科作物', createTime: '2025-01-10 11:30:00' },
  { id: 17, cropName: '椰子', adaptClusterLabel: 2, economicBenefit: 4800, plantingSuggestion: '数据集分析: 适宜N=22mg/kg, P=17mg/kg, K=31mg/kg, pH 6.0。低氮需求热带作物', createTime: '2025-01-10 11:40:00' },
  { id: 18, cropName: '苹果', adaptClusterLabel: 2, economicBenefit: 5200, plantingSuggestion: '数据集分析: 适宜N=21mg/kg, P=134mg/kg, K=200mg/kg, pH 5.9。经济效益高', createTime: '2025-01-10 11:50:00' },
  { id: 19, cropName: '西瓜', adaptClusterLabel: 3, economicBenefit: 2800, plantingSuggestion: '数据集分析: 适宜N=99mg/kg, P=17mg/kg, K=50mg/kg, pH 6.5。推荐20-20复合肥', createTime: '2025-01-10 12:00:00' },
  { id: 20, cropName: '甜瓜', adaptClusterLabel: 3, economicBenefit: 3200, plantingSuggestion: '数据集分析: 适宜N=100mg/kg, P=18mg/kg, K=50mg/kg, pH 6.4。建议吊蔓栽培', createTime: '2025-01-10 12:10:00' },
  { id: 21, cropName: '木瓜', adaptClusterLabel: 3, economicBenefit: 3600, plantingSuggestion: '数据集分析: 适宜N=50mg/kg, P=59mg/kg, K=50mg/kg, pH 6.7。热带水果', createTime: '2025-01-10 12:20:00' },
  { id: 22, cropName: '葡萄', adaptClusterLabel: 3, economicBenefit: 6000, plantingSuggestion: '数据集分析: 适宜N=23mg/kg, P=133mg/kg, K=200mg/kg, pH 6.0。高经济效益', createTime: '2025-01-10 12:30:00' },
  { id: 23, cropName: '芒果', adaptClusterLabel: 3, economicBenefit: 4500, plantingSuggestion: '数据集分析: 适宜N=20mg/kg, P=27mg/kg, K=30mg/kg, pH 5.8。热带水果', createTime: '2025-01-10 12:40:00' },
  { id: 24, cropName: '花生', adaptClusterLabel: 3, economicBenefit: 1600, plantingSuggestion: '数据集分析: 适宜N=22mg/kg, P=17mg/kg, K=31mg/kg。推荐施用DAP磷酸二铵', createTime: '2025-01-10 12:50:00' }
]

// 统计数据（基于真实数据集计算）
export const mockStatistics = {
  farmLandCount: 66,
  cropCount: 24,
  avgFertility: 18.24,
  avgPh: 8.08,
  clusterCount: 4,
  // 肥力分布：按区间统计（真实数据范围12-23 g/kg）
  fertilityDistribution: [
    { range: '12-14', count: 6 },
    { range: '14-16', count: 8 },
    { range: '16-18', count: 12 },
    { range: '18-20', count: 20 },
    { range: '20-23', count: 20 }
  ],
  // 聚类分布
  clusterDistribution: [
    { clusterLabel: 0, count: 16, name: '中等肥力碱性型' },
    { clusterLabel: 1, count: 15, name: '高肥力高钾型' },
    { clusterLabel: 2, count: 16, name: '低肥力低氮型' },
    { clusterLabel: 3, count: 19, name: '良好肥力均衡型' }
  ]
}

// 聚类名称映射
export const clusterNames = {
  0: '中等肥力碱性型',
  1: '高肥力高钾型',
  2: '低肥力低氮型',
  3: '良好肥力均衡型'
}

// 作物推荐（基于真实聚类匹配；离线时 datasetSuggestedCrops 为同聚类作物名列表，与后端使用三个数据集 KNN 结果一致）
export function getMockRecommendation(landCode) {
  const land = mockFarmLandList.find(item => item.landCode === landCode)
  if (!land) return null

  const adaptCrops = mockCropList.filter(crop => crop.adaptClusterLabel === land.clusterLabel)
  const datasetSuggestedCrops = adaptCrops.slice(0, 5).map(c => c.cropName)

  return {
    landCode: land.landCode,
    clusterLabel: land.clusterLabel,
    soilFertility: land.soilFertility,
    soilPh: land.soilPh,
    rainfall: land.rainfall,
    sunshine: land.sunshine,
    adaptCrops,
    datasetSuggestedCrops
  }
}
