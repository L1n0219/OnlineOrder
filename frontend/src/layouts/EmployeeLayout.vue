<script setup>
import DashboardLayout from '@/layouts/DashboardLayout.vue'

const menus = [
  { path: '/employee/orders', label: '订单管理', icon: '📋' },
  { path: '/employee/windows', label: '我的窗口', icon: '🪟' },
  { path: '/employee/payments', label: '消费记录', icon: '🧾' }
]
</script>

<template>
  <DashboardLayout :menus="menus" brand-sub="员工端" show-customer-switch />
</template>
