<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useLogout } from '@/composables/useLogout'
import ToastHost from '@/components/ToastHost.vue'

const props = defineProps({
  /** 侧边栏菜单 [{ path, label, icon }] */
  menus: { type: Array, default: () => [] },
  /** 侧边栏品牌副标题，如「管理端」「员工端」 */
  brandSub: { type: String, default: '' },
  /** 是否在顶栏显示「切换到顾客端」入口（员工端显示） */
  showCustomerSwitch: { type: Boolean, default: false }
})

const route = useRoute()
const userStore = useUserStore()
const { handleLogout } = useLogout()

const pageTitle = computed(() => route.meta?.title || props.brandSub)
</script>

<template>
  <div class="dashboard-layout">
    <ToastHost />

    <aside class="sidebar">
      <div class="brand">
        <span class="brand-logo" aria-hidden="true">🍜</span>
        <div class="brand-text">
          <strong>食堂点单系统</strong>
          <span>{{ brandSub }}</span>
        </div>
      </div>

      <nav class="menu">
        <router-link
          v-for="m in menus"
          :key="m.path"
          :to="m.path"
          class="menu-item"
          :class="{ active: route.path === m.path }"
        >
          <span class="menu-icon" aria-hidden="true">{{ m.icon }}</span>
          <span>{{ m.label }}</span>
        </router-link>
      </nav>

      <div class="sidebar-foot">
        <div class="user">
          <span class="avatar">{{ (userStore.userInfo?.name || '员').slice(0, 1) }}</span>
          <div class="user-meta">
            <strong>{{ userStore.userInfo?.name || '未登录' }}</strong>
            <span>{{ userStore.roleName }}</span>
          </div>
        </div>
        <button class="logout" @click="handleLogout">退出登录</button>
      </div>
    </aside>

    <div class="main">
      <header class="topbar">
        <h1 class="page-title">{{ pageTitle }}</h1>
        <div class="topbar-right">
          <router-link v-if="showCustomerSwitch" class="switch-customer" to="/customer/login">
            🍚 切换到顾客端
          </router-link>
          <span class="user-badge">{{ userStore.userInfo?.name }} · {{ userStore.roleName }}</span>
        </div>
      </header>

      <main class="content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<style scoped>
.dashboard-layout {
  display: flex;
  min-height: 100vh;
  background: #f7f8fa;
}

/* 侧边栏 */
.sidebar {
  flex: none;
  width: 220px;
  display: flex;
  flex-direction: column;
  background: #23272f;
  color: #cbd5e1;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 20px 18px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.brand-logo {
  flex: none;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  border-radius: 10px;
  background: linear-gradient(135deg, #ff8a3d 0%, #ff5f2e 100%);
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.3;
}

.brand-text strong {
  font-size: 14px;
  color: #fff;
}

.brand-text span {
  font-size: 11px;
  color: #9ca3af;
}

.menu {
  flex: 1;
  padding: 14px 10px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 11px 14px;
  border-radius: 8px;
  font-size: 14px;
  color: #cbd5e1;
  text-decoration: none;
  transition: background 0.15s, color 0.15s;
}

.menu-item:hover {
  background: rgba(255, 255, 255, 0.06);
  color: #fff;
}

.menu-item.active {
  background: linear-gradient(135deg, #ff8a3d 0%, #ff5f2e 100%);
  color: #fff;
}

.menu-icon {
  font-size: 16px;
}

.sidebar-foot {
  padding: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.user {
  display: flex;
  align-items: center;
  gap: 10px;
}

.avatar {
  width: 34px;
  height: 34px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  background: #ff5f2e;
  border-radius: 50%;
}

.user-meta {
  display: flex;
  flex-direction: column;
  line-height: 1.3;
}

.user-meta strong {
  font-size: 13px;
  color: #fff;
}

.user-meta span {
  font-size: 11px;
  color: #9ca3af;
}

.logout {
  padding: 8px 12px;
  border: 1px solid rgba(255, 255, 255, 0.16);
  border-radius: 8px;
  background: transparent;
  color: #cbd5e1;
  font-size: 13px;
  cursor: pointer;
  transition: 0.15s;
}

.logout:hover {
  color: #ff8a3d;
  border-color: #ff8a3d;
}

/* 主区域 */
.main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.topbar {
  position: sticky;
  top: 0;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 28px;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.page-title {
  margin: 0;
  font-size: 17px;
  font-weight: 700;
  color: #1f2937;
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 14px;
}

.switch-customer {
  padding: 6px 14px;
  border: 1px solid var(--border);
  border-radius: 999px;
  font-size: 13px;
  color: #6b7280;
  text-decoration: none;
  white-space: nowrap;
  transition: border-color 0.15s, color 0.15s;
}

.switch-customer:hover {
  border-color: var(--primary);
  color: var(--primary);
}

.user-badge {
  font-size: 13px;
  color: #6b7280;
}

.content {
  flex: 1;
  padding: 24px 28px 40px;
}

@media (max-width: 860px) {
  .sidebar {
    width: 68px;
  }

  .brand-text,
  .menu-item span:not(.menu-icon),
  .user-meta,
  .logout {
    display: none;
  }

  .menu-item {
    justify-content: center;
    padding: 12px;
  }

  .user {
    justify-content: center;
  }
}
</style>
