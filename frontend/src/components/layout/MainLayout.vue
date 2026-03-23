<template>
  <div class="layout">
    <!-- 侧边栏遮罩（手机端） -->
    <div v-if="sidebarOpen && isMobile" class="sidebar-mask" @click="sidebarOpen = false" />

    <!-- 侧边栏 -->
    <aside :class="['sidebar', { open: sidebarOpen, collapsed: isCollapsed && !isMobile }]">
      <div class="sidebar-logo">
        <el-icon size="22" color="#4F6EF7"><Box /></el-icon>
        <span v-if="!isCollapsed || isMobile" class="logo-text">智能仓库</span>
      </div>

      <nav class="sidebar-nav">
        <router-link
          v-for="item in navItems"
          :key="item.path"
          :to="item.path"
          :class="['nav-item', { active: isActive(item.path) }]"
          @click="isMobile && (sidebarOpen = false)"
        >
          <el-icon><component :is="item.icon" /></el-icon>
          <span v-if="!isCollapsed || isMobile" class="nav-label">{{ item.label }}</span>
          <el-badge v-if="item.badge && getBadge(item.badge)" :value="getBadge(item.badge)" class="nav-badge" />
        </router-link>
      </nav>

      <div class="sidebar-bottom">
        <div class="user-info" v-if="!isCollapsed || isMobile">
          <el-avatar :size="32" :src="userStore.userInfo?.avatar">{{ userStore.userInfo?.realName?.[0] }}</el-avatar>
          <div class="user-meta">
            <div class="user-name">{{ userStore.userInfo?.realName || userStore.userInfo?.username }}</div>
            <div class="user-role">{{ roleLabel }}</div>
          </div>
        </div>
        <button class="logout-btn" @click="handleLogout">
          <el-icon><SwitchButton /></el-icon>
          <span v-if="!isCollapsed || isMobile">退出</span>
        </button>
      </div>
    </aside>

    <!-- 主区域 -->
    <div class="main-wrap">
      <!-- 顶栏 -->
      <header class="topbar">
        <button class="menu-btn" @click="toggleSidebar">
          <el-icon size="20"><Fold v-if="!isCollapsed" /><Expand v-else /></el-icon>
        </button>
        <el-breadcrumb separator="/" class="breadcrumb">
          <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item>{{ currentTitle }}</el-breadcrumb-item>
        </el-breadcrumb>
        <div class="topbar-right">
          <el-badge :value="totalAlert" :hidden="!totalAlert" type="danger">
            <el-button circle text @click="$router.push('/inventory')">
              <el-icon size="18"><Bell /></el-icon>
            </el-button>
          </el-badge>
        </div>
      </header>

      <!-- 内容 -->
      <main class="content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getInventoryStats } from '@/api/index'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapsed = ref(false)
const sidebarOpen = ref(false)
const isMobile = ref(window.innerWidth < 768)
const alertStats = ref({ low: 0, high: 0 })

const totalAlert = computed(() => alertStats.value.low + alertStats.value.high)

function checkMobile() { isMobile.value = window.innerWidth < 768 }
onMounted(() => {
  window.addEventListener('resize', checkMobile)
  getInventoryStats().then(d => alertStats.value = d).catch(() => {})
})
onUnmounted(() => window.removeEventListener('resize', checkMobile))

function toggleSidebar() {
  if (isMobile.value) sidebarOpen.value = !sidebarOpen.value
  else isCollapsed.value = !isCollapsed.value
}

const roleMap = { ADMIN: '超级管理员', STAFF: '仓库员工', FINANCE: '财务人员' }
const roleLabel = computed(() => roleMap[userStore.userInfo?.role] || '')

const navItems = computed(() => {
  const items = [
    { path: '/dashboard',     label: '数据大屏',  icon: 'DataAnalysis' },
    { path: '/goods',         label: '货物管理',  icon: 'Goods' },
    { path: '/inventory',     label: '库存管理',  icon: 'Box',    badge: 'alert' },
    { path: '/inbound',       label: '入库管理',  icon: 'Download' },
    { path: '/outbound',      label: '出库管理',  icon: 'Upload' },
    { path: '/replenishment', label: '补货管理',  icon: 'RefreshRight', badge: 'replenish' },
    { path: '/stocktake',     label: '盘点管理',  icon: 'Memo' },
  ]
  if (userStore.isAdmin) {
    items.push({ path: '/users', label: '用户管理', icon: 'User' })
    items.push({ path: '/logs',  label: '操作日志', icon: 'Document' })
  }
  return items
})

function getBadge(key) {
  if (key === 'alert') return totalAlert.value || null
  return null
}

function isActive(path) { return route.path.startsWith(path) }

const titleMap = {
  '/dashboard': '数据大屏', '/goods': '货物管理', '/inventory': '库存管理',
  '/inbound': '入库管理', '/outbound': '出库管理', '/stocktake': '盘点管理',
  '/replenishment': '补货管理', '/users': '用户管理', '/logs': '操作日志'
}
const currentTitle = computed(() => {
  for (const [p, t] of Object.entries(titleMap)) {
    if (route.path.startsWith(p)) return t
  }
  return ''
})

async function handleLogout() {
  await ElMessageBox.confirm('确定退出登录？', '提示', { type: 'warning' })
  userStore.logout()
  ElMessage.success('已退出')
  router.push('/login')
}
</script>

<style scoped>
.layout { display: flex; height: 100vh; overflow: hidden; }

.sidebar {
  width: var(--sidebar-width);
  background: #1a1a2e;
  color: #fff;
  display: flex;
  flex-direction: column;
  transition: width 0.25s ease;
  flex-shrink: 0;
  z-index: 100;
  overflow-y: auto;
  overflow-x: hidden;
}

.sidebar.collapsed { width: var(--sidebar-collapsed); }

.sidebar-logo {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 16px;
  border-bottom: 1px solid rgba(255,255,255,0.08);
  min-height: var(--header-height);
}

.logo-text { font-size: 16px; font-weight: 700; white-space: nowrap; }

.sidebar-nav { flex: 1; padding: 12px 0; }

.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 16px;
  color: rgba(255,255,255,0.7);
  text-decoration: none;
  font-size: 14px;
  transition: all 0.2s;
  position: relative;
  white-space: nowrap;
  border-radius: 0;
}

.nav-item:hover { background: rgba(255,255,255,0.08); color: #fff; }
.nav-item.active { background: var(--primary); color: #fff; }
.nav-label { flex: 1; }
.nav-badge { position: absolute; right: 12px; }

.sidebar-bottom {
  border-top: 1px solid rgba(255,255,255,0.08);
  padding: 12px;
}

.user-info { display: flex; align-items: center; gap: 10px; margin-bottom: 10px; }
.user-name { font-size: 13px; font-weight: 600; white-space: nowrap; }
.user-role { font-size: 11px; color: rgba(255,255,255,0.5); }

.logout-btn {
  width: 100%;
  padding: 8px;
  background: rgba(255,255,255,0.06);
  border: none;
  border-radius: 8px;
  color: rgba(255,255,255,0.7);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 13px;
  transition: all 0.2s;
}
.logout-btn:hover { background: rgba(245,108,108,0.2); color: #F56C6C; }

.main-wrap { flex: 1; display: flex; flex-direction: column; overflow: hidden; }

.topbar {
  height: var(--header-height);
  background: var(--card-bg);
  border-bottom: 1px solid var(--border);
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 20px;
  flex-shrink: 0;
}

.menu-btn {
  background: none;
  border: none;
  cursor: pointer;
  color: var(--text-secondary);
  display: flex;
  align-items: center;
  padding: 4px;
  border-radius: 6px;
  transition: background 0.2s;
}
.menu-btn:hover { background: var(--bg); }

.breadcrumb { flex: 1; }
.topbar-right { display: flex; align-items: center; gap: 8px; }

.content {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.sidebar-mask {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.4);
  z-index: 99;
}

.fade-enter-active, .fade-leave-active { transition: opacity 0.15s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }

/* 手机端 */
@media (max-width: 767px) {
  .sidebar {
    position: fixed;
    left: -240px;
    top: 0;
    height: 100%;
    width: 240px !important;
    transition: left 0.25s ease;
  }
  .sidebar.open { left: 0; }
  .content { padding: 12px; }
  .breadcrumb { display: none; }
}

/* 平板 */
@media (min-width: 768px) and (max-width: 1023px) {
  .sidebar { width: var(--sidebar-collapsed); }
  .nav-label, .logo-text, .user-info, .user-name, .user-role { display: none; }
  .logout-btn span { display: none; }
}
</style>
