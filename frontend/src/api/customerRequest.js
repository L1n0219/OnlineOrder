import axios from 'axios'

// 顾客账号体系独立的 axios 实例。
// 注意：Sa-Token 的顾客 token 与员工/管理员一样都放在 `satoken` 请求头里，
// 后端靠 token 会话里的 loginType（customer vs login）区分两套账号。
// 这里用独立的 localStorage key 保存顾客 token，避免与员工 token 互相覆盖。
const customerRequest = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 10000
})

// 请求拦截：带上顾客 token
customerRequest.interceptors.request.use((config) => {
  const token = localStorage.getItem('satoken-customer')
  if (token) {
    config.headers['satoken'] = token
  }
  return config
})

// 响应拦截：统一返回结构 { code, msg, data }
customerRequest.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code === 401) {
      localStorage.removeItem('satoken-customer')
      window.location.href = '/customer/login'
      return Promise.reject(new Error('未登录或登录已过期'))
    }
    if (res.code !== 200) {
      return Promise.reject(new Error(res.msg || '请求失败'))
    }
    return res.data
  },
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('satoken-customer')
      window.location.href = '/customer/login'
    }
    return Promise.reject(error)
  }
)

export default customerRequest
