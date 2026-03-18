/**
 * 权限工具函数
 */

// 获取用户信息
export function getUserInfo() {
  const userInfo = localStorage.getItem('userInfo')
  return userInfo ? JSON.parse(userInfo) : null
}

// 获取用户角色
export function getUserRole() {
  const userInfo = getUserInfo()
  return userInfo ? userInfo.role : null
}

// 获取VIP状态
export function getVipStatus() {
  const userInfo = getUserInfo()
  return userInfo ? userInfo.vipStatus : false
}

// 判断是否是管理员
export function isAdmin() {
  return getUserRole() === 'ADMIN'
}

// 判断是否是工厂农场
export function isFactory() {
  return getUserRole() === 'FACTORY'
}

// 判断是否是普通农民
export function isFarmer() {
  return getUserRole() === 'FARMER'
}

// 判断是否有VIP权限（管理员默认有）
export function hasVipAccess() {
  return isAdmin() || getVipStatus()
}

// 判断是否有高级功能权限（管理员和工厂农场有）
export function hasAdvancedAccess() {
  return isAdmin() || isFactory()
}

export default {
  getUserInfo,
  getUserRole,
  getVipStatus,
  isAdmin,
  isFactory,
  isFarmer,
  hasVipAccess,
  hasAdvancedAccess
}
