/**
 * 数据分析相关 API 调用
 */
import request from '@/utils/request'

/**
 * 获取耕地 - 作物交叉分析数据
 */
export function getFarmlandCropAnalysis(dimension = 1) {
  return request({
    url: '/analysis/farmland-crop',
    method: 'get',
    params: { dimension }
  })
}

/**
 * 获取时间趋势分析数据
 */
export function getTrendAnalysis(type, startDate, endDate) {
  return request({
    url: '/analysis/trend',
    method: 'get',
    params: { type, startDate, endDate }
  })
}

/**
 * 获取相关性分析数据
 */
export function getCorrelationAnalysis(factor1, factor2) {
  return request({
    url: '/analysis/correlation',
    method: 'get',
    params: { factor1, factor2 }
  })
}

/**
 * 获取用户行为分析数据
 */
export function getUserBehaviorAnalysis() {
  return request({
    url: '/analysis/user-behavior',
    method: 'get'
  })
}

/**
 * 获取管理员驾驶舱数据
 */
export function getAdminDashboard() {
  return request({
    url: '/analysis/admin/dashboard',
    method: 'get'
  })
}

/**
 * 获取管理员日志（仅管理员可见，用于排查 Bug、查看 AI 输出等）
 */
export function getAdminLogs(params) {
  return request({
    url: '/analysis/admin/logs',
    method: 'get',
    params: params || {}
  })
}
