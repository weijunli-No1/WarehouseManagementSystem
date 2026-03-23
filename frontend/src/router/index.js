import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const routes = [
  { path: '/login', component: () => import('@/views/auth/Login.vue'), meta: { guest: true } },
  {
    path: '/',
    component: () => import('@/components/layout/MainLayout.vue'),
    meta: { requiresAuth: true },
    redirect: '/dashboard',
    children: [
      { path: 'dashboard',    component: () => import('@/views/dashboard/Dashboard.vue') },
      { path: 'goods',        component: () => import('@/views/goods/GoodsList.vue') },
      { path: 'goods/categories', component: () => import('@/views/goods/CategoryList.vue') },
      { path: 'inventory',    component: () => import('@/views/inventory/InventoryList.vue') },
      { path: 'inbound',      component: () => import('@/views/inbound/InboundList.vue') },
      { path: 'outbound',     component: () => import('@/views/outbound/OutboundList.vue') },
      { path: 'stocktake',    component: () => import('@/views/stocktake/StocktakeList.vue') },
      { path: 'replenishment',component: () => import('@/views/replenishment/ReplenishmentList.vue') },
      { path: 'users',        component: () => import('@/views/user/UserList.vue'), meta: { adminOnly: true } },
      { path: 'logs',         component: () => import('@/views/log/LogList.vue'),  meta: { adminOnly: true } },
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const store = useUserStore()
  if (to.meta.requiresAuth && !store.isLoggedIn) {
    ElMessage.warning('请先登录')
    return next('/login')
  }
  if (to.meta.guest && store.isLoggedIn) return next('/')
  if (to.meta.adminOnly && !store.isAdmin) {
    ElMessage.error('权限不足')
    return next('/')
  }
  next()
})

export default router
