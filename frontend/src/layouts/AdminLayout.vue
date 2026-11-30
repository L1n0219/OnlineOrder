<script setup>
import DashboardLayout from '@/layouts/DashboardLayout.vue'

const menus = [
  { path: '/admin/statistics', label: '数据统计', icon: '📊' },
  { path: '/admin/dishes', label: '菜品管理', icon: '🍱' },
  { path: '/admin/windows', label: '窗口管理', icon: '🪟' },
  { path: '/admin/employees', label: '员工管理', icon: '👥' },
  { path: '/admin/discounts', label: '优惠规则', icon: '🏷️' }
]
</script>

<template>
  <DashboardLayout :menus="menus" brand-sub="管理端" />
</template>
