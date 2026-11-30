import { useRouter } from 'vue-router'
import { logout as apiLogout } from '@/api/auth'
import { useUserStore } from '@/stores/user'

/**
 * 退出登录：先调后端接口（失败也继续），再清理本地状态并回登录页。
 */
export function useLogout() {
  const router = useRouter()
  const userStore = useUserStore()

  async function handleLogout() {
    try {
      await apiLogout()
    } catch (e) {
      // 后端登出失败不影响本地清理
    }
    userStore.logout()
    router.push('/login')
  }

  return { handleLogout }
}
