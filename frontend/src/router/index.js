import { createRouter, createWebHistory } from 'vue-router'
import { ROLE, homePathForRole } from '@/constants/roles'
import { useUserStore } from '@/stores/user'
import { useCustomerStore } from '@/stores/customer'

const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', component: () => import('@/views/Login.vue') },
  {
    path: '/employee',
    component: () => import('@/layouts/EmployeeLayout.vue'),
    meta: { role: ROLE.EMPLOYEE },
    redirect: '/employee/orders',
    children: [
      { path: 'orders', component: () => import('@/views/employee/Orders.vue'), meta: { title: '订单管理' } },
      { path: 'windows', component: () => import('@/views/employee/Windows.vue'), meta: { title: '我的窗口' } },
      { path: 'payments', component: () => import('@/views/employee/Payments.vue'), meta: { title: '消费记录' } }
    ]
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { role: ROLE.ADMIN },
    redirect: '/admin/statistics',
    children: [
      { path: 'statistics', component: () => import('@/views/admin/Statistics.vue'), meta: { title: '数据统计' } },
      { path: 'dishes', component: () => import('@/views/admin/Dishes.vue'), meta: { title: '菜品管理' } },
      { path: 'windows', component: () => import('@/views/admin/Windows.vue'), meta: { title: '窗口管理' } },
      { path: 'employees', component: () => import('@/views/admin/Employees.vue'), meta: { title: '员工管理' } },
      { path: 'discounts', component: () => import('@/views/admin/Discounts.vue'), meta: { title: '优惠规则' } }
    ]
  },
  { path: '/customer/login', component: () => import('@/views/customer/Login.vue') },
  {
    path: '/customer',
    component: () => import('@/layouts/CustomerLayout.vue'),
    redirect: '/customer/menu',
    children: [
      { path: 'menu', component: () => import('@/views/customer/Menu.vue'), meta: { title: '点餐' } },
      { path: 'orders', component: () => import('@/views/customer/Orders.vue'), meta: { title: '我的订单' } },
      { path: 'payments', component: () => import('@/views/customer/Payments.vue'), meta: { title: '消费记录' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/login' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 登录 + 角色守卫（顾客端与员工/管理员端两套 token 体系）
router.beforeEach((to) => {
  // 顾客端：独立 token（satoken-customer）
  if (to.path.startsWith('/customer')) {
    const customerStore = useCustomerStore()
    const isLogin = to.path === '/customer/login'
    if (!customerStore.token && !isLogin) {
      return '/customer/login'
    }
    if (customerStore.token && isLogin) {
      return '/customer/menu'
    }
    return true
  }

  // 员工 / 管理员端
  const userStore = useUserStore()
  const isLogin = to.path === '/login'

  // 1. 未登录：除登录页外全部回登录页
  if (!userStore.token && !isLogin) {
    return '/login'
  }

  // 2. 已登录：再访问登录页，直接回各自首页
  if (userStore.token && isLogin) {
    return homePathForRole(userStore.role)
  }

  // 3. 已登录：访问需要特定角色的页面，角色不符则打回自己该去的首页
  if (userStore.token && to.meta?.role != null) {
    if (userStore.role != null && Number(userStore.role) !== to.meta.role) {
      return homePathForRole(userStore.role)
    }
  }
})

export default router
