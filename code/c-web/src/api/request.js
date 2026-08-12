import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'
import { logout } from '@/store'

// axios 封装：baseURL /api（vite proxy 到 http://localhost:8080）
// 请求自动携带 Bearer token；响应统一处理 {code,msg,data}，code 非 0 视为失败，401 跳登录
const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

request.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

let kicking = false
function kickToLogin(msg) {
  logout()
  if (router.currentRoute.value.path === '/login') return
  if (kicking) return
  kicking = true
  ElMessage.error(msg || '登录已过期，请重新登录')
  router
    .push({ path: '/login', query: { redirect: router.currentRoute.value.fullPath } })
    .finally(() => { kicking = false })
}

request.interceptors.response.use(
  (res) => {
    const body = res.data
    // 统一响应体 {code,msg,data}
    if (body && typeof body === 'object' && 'code' in body) {
      if (body.code === 0) return body.data
      if (body.code === 401) {
        kickToLogin(body.msg)
        return Promise.reject(new Error(body.msg || '未登录'))
      }
      ElMessage.error(body.msg || '请求失败')
      return Promise.reject(new Error(body.msg || '请求失败'))
    }
    return body
  },
  (err) => {
    if (err.response && err.response.status === 401) {
      kickToLogin(err.response.data && err.response.data.msg)
    } else {
      ElMessage.error((err.response && err.response.data && err.response.data.msg) || err.message || '网络异常，请稍后重试')
    }
    return Promise.reject(err)
  }
)

export default request
