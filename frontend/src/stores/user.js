import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { ROLE, roleLabel } from '@/constants/roles'

const TOKEN_KEY = 'satoken'
const USER_KEY = 'user_info'

function readUserInfo() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY)) || null
  } catch {
    return null
  }
}

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem(TOKEN_KEY) || '')
  const userInfo = ref(readUserInfo())

  // 角色：后端 LoginVO.role 是 1（员工）/ 2（管理员）
  const role = computed(() => userInfo.value?.role)
  const roleName = computed(() => roleLabel(userInfo.value?.role))
  const isAdmin = computed(() => Number(userInfo.value?.role) === ROLE.ADMIN)
  const isEmployee = computed(() => Number(userInfo.value?.role) === ROLE.EMPLOYEE)

  function setLogin(data) {
    token.value = data.token
    localStorage.setItem(TOKEN_KEY, data.token)

    // userInfo 也持久化，刷新后角色守卫仍能拿到 role
    userInfo.value = data
    localStorage.setItem(USER_KEY, JSON.stringify(data))
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
  }

  return { token, userInfo, role, roleName, isAdmin, isEmployee, setLogin, logout }
})
