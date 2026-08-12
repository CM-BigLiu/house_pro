// 登录态存取：token 与管理员/经纪人信息（localStorage）
const TOKEN_KEY = 'hp_admin_token'
const INFO_KEY = 'hp_admin_info'

export function getToken() {
  return localStorage.getItem(TOKEN_KEY) || ''
}

export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token || '')
}

export function getAdminInfo() {
  try {
    return JSON.parse(localStorage.getItem(INFO_KEY) || '{}') || {}
  } catch (e) {
    return {}
  }
}

export function setAdminInfo(info) {
  localStorage.setItem(INFO_KEY, JSON.stringify(info || {}))
}

export function clearAuth() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(INFO_KEY)
}

// 当前登录人是否为管理员角色
export function isAdmin() {
  return getAdminInfo().role === 'admin'
}

// 当前登录人是否为店长/管理员
export function isManager() {
  const role = getAdminInfo().role
  return role === 'admin' || role === 'store_manager'
}

// 当前登录人是否为业务员
export function isSales() {
  return getAdminInfo().role === 'sales'
}
