import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

// 前端存储 key（与员工 token 区分）；请求时由 customerRequest 统一放到 satoken 头
const TOKEN_KEY = 'satoken-customer'
const INFO_KEY = 'customer_info'

function readInfo() {
  try {
    return JSON.parse(localStorage.getItem(INFO_KEY)) || null
  } catch {
    return null
  }
}

export const useCustomerStore = defineStore('customer', () => {
  const token = ref(localStorage.getItem(TOKEN_KEY) || '')
  const userInfo = ref(readInfo())

  const nickname = computed(() => userInfo.value?.nickname || '顾客')

  function setLogin(data) {
    token.value = data.token
    localStorage.setItem(TOKEN_KEY, data.token)
    userInfo.value = data
    localStorage.setItem(INFO_KEY, JSON.stringify(data))
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(INFO_KEY)
  }

  return { token, userInfo, nickname, setLogin, logout }
})
