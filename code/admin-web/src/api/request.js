import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getToken, clearAuth } from '../utils/auth.js'
import router from '../router/index.js'

// axios 实例：baseURL /api，经 vite proxy 转发至 http://localhost:8080
const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

// 请求拦截：携带 Bearer token
request.interceptors.request.use(
  (config) => {
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

function toLogin(msg) {
  if (msg) ElMessage.error(msg)
  clearAuth()
  // 避免在登录页重复跳转
  if (router.currentRoute.value.path !== '/login') {
    router.replace('/login')
  }
}

// 响应拦截：统一响应体 {code,msg,data}，code 非 0 提示；401 清登录态跳登录
request.interceptors.response.use(
  (response) => {
    const res = response.data
    // 非约定结构（异常场景兜底），原样返回
    if (!res || typeof res !== 'object' || !('code' in res)) {
      return res
    }
    if (res.code === 0) {
      return res.data
    }
    if (res.code === 401) {
      toLogin(res.msg || '登录已过期，请重新登录')
      return Promise.reject(new Error(res.msg || 'Unauthorized'))
    }
    ElMessage.error(res.msg || '请求失败')
    return Promise.reject(new Error(res.msg || 'Error'))
  },
  (error) => {
    const status = error.response && error.response.status
    const msg = error.response && error.response.data && error.response.data.msg
    if (status === 401) {
      toLogin(msg || '登录已过期，请重新登录')
    } else {
      ElMessage.error(msg || error.message || '网络异常，请稍后重试')
    }
    return Promise.reject(error)
  }
)

export default request
