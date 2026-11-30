import axios from 'axios'

// axios 实例：baseURL 为 /api，由 vite.config.js 的 proxy 转发到后端 8080
const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 10000
})

// 请求拦截：带上 Sa-Token 的 token（后端 token-name 是 satoken）
request.interceptors.request.use(config => {
  const token = localStorage.getItem('satoken')
  if (token) {
    config.headers['satoken'] = token
  }
  return config
})

// 响应拦截：后端统一返回 { code, msg, data }，code === 200 才算成功
request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 401) {
      localStorage.removeItem('satoken')
      window.location.href = '/login'
      return Promise.reject(new Error('未登录或登录已过期'))
    }
    if (res.code !== 200) {
      return Promise.reject(new Error(res.msg || '请求失败'))
    }
    return res.data
  },
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('satoken')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export default request
