<script setup>
import { useRoute, useRouter } from 'vue-router'
import { useCustomerStore } from '@/stores/customer'
import { customerLogout } from '@/api/customer'
import ToastHost from '@/components/ToastHost.vue'

const route = useRoute()
const router = useRouter()
const customerStore = useCustomerStore()

const tabs = [
  { path: '/customer/menu', label: '点餐', icon: '🍚' },
  { path: '/customer/orders', label: '订单', icon: '📋' },
  { path: '/customer/payments', label: '消费', icon: '🧾' }
]

async function handleLogout() {
  try {
    await customerLogout()
  } catch (e) {
    // 后端登出失败也照常清理本地状态
  }
  customerStore.logout()
  router.push('/customer/login')
}
</script>

<template>
  <div class="customer-layout">
    <ToastHost />

    <header class="app-header">
      <div class="header-left">
        <span class="logo" aria-hidden="true">🍜</span>
        <div class="header-text">
          <strong>食堂点单</strong>
          <span>{{ customerStore.nickname }}</span>
        </div>
      </div>
      <button class="logout" @click="handleLogout">退出</button>
    </header>

    <main class="content">
      <router-view />
    </main>

    <nav class="tabbar">
      <router-link
        v-for="t in tabs"
        :key="t.path"
        :to="t.path"
        class="tab"
        :class="{ active: route.path === t.path }"
      >
        <span class="tab-icon" aria-hidden="true">{{ t.icon }}</span>
        <span class="tab-label">{{ t.label }}</span>
      </router-link>
    </nav>
  </div>
</template>

<style scoped>
.customer-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f7f8fa;
}

.app-header {
  position: sticky;
  top: 0;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 20px;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.logo {
  width: 34px;
  height: 34px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  border-radius: 10px;
  background: linear-gradient(135deg, #ff8a3d 0%, #ff5f2e 100%);
}

.header-text {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
}

.header-text strong {
  font-size: 15px;
  color: #1f2937;
}

.header-text span {
  font-size: 12px;
  color: #9ca3af;
}

.logout {
  padding: 6px 14px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
  color: #6b7280;
  font-size: 13px;
  cursor: pointer;
}

.logout:hover {
  border-color: #ff5f2e;
  color: #ff5f2e;
}

.content {
  flex: 1;
  width: 100%;
  max-width: 680px;
  margin: 0 auto;
  padding: 16px 16px 88px;
}

.tabbar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 10;
  display: flex;
  background: #fff;
  border-top: 1px solid #f0f0f0;
  box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.04);
}

.tab {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  padding: 8px 0 10px;
  text-decoration: none;
  color: #9ca3af;
}

.tab.active {
  color: #ff5f2e;
}

.tab-icon {
  font-size: 20px;
}

.tab-label {
  font-size: 11px;
}
</style>
