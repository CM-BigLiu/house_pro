import { reactive, computed } from 'vue'

// 轻量全局状态（登录用户 + 楼盘字典），持久化到 localStorage

function readUser() {
  try {
    return JSON.parse(localStorage.getItem('userInfo') || 'null')
  } catch (e) {
    return null
  }
}

export const store = reactive({
  token: localStorage.getItem('token') || '',
  user: readUser(),
  // 城市→区域→商圈树（来自 GET /api/dict/cities，经 normalizeCityTree 适配）
  cityTree: [],
  currentCityId: Number(localStorage.getItem('currentCityId') || 0) || null
})

export const isLogin = computed(() => !!store.token)

export const currentCity = computed(() => {
  if (!store.cityTree.length) return null
  return store.cityTree.find(c => c.id === store.currentCityId) || store.cityTree[0]
})

export function setLogin(token, userInfo) {
  store.token = token || ''
  store.user = userInfo || null
  localStorage.setItem('token', store.token)
  localStorage.setItem('userInfo', JSON.stringify(store.user || null))
}

export function logout() {
  store.token = ''
  store.user = null
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
}

export function setCity(id) {
  store.currentCityId = id
  localStorage.setItem('currentCityId', String(id))
}
