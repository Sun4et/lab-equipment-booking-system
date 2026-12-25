<template>
  <div class="layout">
    <aside class="sidebar">
      <div class="brand">
        <div class="brand-mark">
          <el-icon :size="21"><Monitor /></el-icon>
        </div>
        <div class="brand-text">
          <strong>实验室设备预约</strong>
          <span>LAB EQUIPMENT</span>
        </div>
      </div>

      <div class="menu-caption">工作台</div>
      <el-menu :default-active="route.path" router class="side-menu">
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.title }}</span>
        </el-menu-item>
      </el-menu>

      <div class="sidebar-foot">
        <div class="system-status"><span class="dot"></span>系统运行正常</div>
        <div class="version">v1.0 · Java 课程设计</div>
      </div>
    </aside>

    <div class="main-area">
      <header class="topbar">
        <div class="breadcrumb">
          <span>工作台</span>
          <el-icon><ArrowRight /></el-icon>
          <strong>{{ route.meta.title }}</strong>
        </div>
        <div class="topbar-right">
          <el-tag effect="plain" round class="role-tag">{{ roleLabel(auth.role) }}</el-tag>
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-chip">
              <div class="avatar">{{ avatarText }}</div>
              <div class="user-meta">
                <strong>{{ auth.displayName }}</strong>
                <span>{{ auth.user?.username }}</span>
              </div>
              <el-icon class="chevron"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'
import { roleLabel } from '../utils/format'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const menusByRole = {
  ADMIN: [
    { path: '/dashboard', title: '首页看板', icon: 'DataBoard' },
    { path: '/admin/users', title: '用户管理', icon: 'User' },
    { path: '/admin/labs', title: '实验室管理', icon: 'OfficeBuilding' },
    { path: '/admin/categories', title: '设备分类', icon: 'Menu' },
    { path: '/admin/equipment', title: '设备管理', icon: 'Setting' },
    { path: '/approvals', title: '预约审批', icon: 'Stamp' },
    { path: '/admin/announcements', title: '公告管理', icon: 'Notification' },
    { path: '/profile', title: '个人中心', icon: 'UserFilled' }
  ],
  TEACHER: [
    { path: '/dashboard', title: '首页', icon: 'HomeFilled' },
    { path: '/equipment', title: '设备预约', icon: 'Monitor' },
    { path: '/approvals', title: '预约审批', icon: 'Stamp' },
    { path: '/my-bookings', title: '我的预约', icon: 'Tickets' },
    { path: '/announcements', title: '公告', icon: 'Bell' },
    { path: '/profile', title: '个人中心', icon: 'UserFilled' }
  ],
  STUDENT: [
    { path: '/dashboard', title: '首页', icon: 'HomeFilled' },
    { path: '/equipment', title: '设备预约', icon: 'Monitor' },
    { path: '/my-bookings', title: '我的预约', icon: 'Tickets' },
    { path: '/announcements', title: '公告', icon: 'Bell' },
    { path: '/profile', title: '个人中心', icon: 'UserFilled' }
  ]
}

const menus = computed(() => menusByRole[auth.role] || [])
const avatarText = computed(() => {
  const name = auth.displayName || 'U'
  return name.slice(0, 1).toUpperCase()
})

function handleCommand(command) {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    auth.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  }
}
</script>

<style scoped>
.layout {
  display: flex;
  min-height: 100vh;
  background: var(--app-bg);
}

.sidebar {
  position: sticky;
  top: 0;
  display: flex;
  flex-direction: column;
  width: var(--app-sidebar-width);
  height: 100vh;
  flex-shrink: 0;
  background: #ffffff;
  border-right: 1px solid var(--app-border);
}

.brand {
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 24px 20px 20px;
}

.brand-mark {
  display: grid;
  place-items: center;
  width: 40px;
  height: 40px;
  color: #ffffff;
  background: #111827;
  border-radius: 11px;
  box-shadow: 0 6px 16px rgba(17, 24, 39, 0.18);
}

.brand-text {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.brand-text strong {
  font-size: 14px;
  font-weight: 650;
  letter-spacing: 0.01em;
}

.brand-text span {
  font-size: 9px;
  letter-spacing: 0.18em;
  color: var(--app-text-light);
  font-weight: 600;
}

.menu-caption {
  padding: 12px 24px 6px;
  font-size: 11px;
  color: var(--app-text-light);
  letter-spacing: 0.14em;
}

.side-menu {
  flex: 1;
  padding: 2px 12px;
  border-right: none;
  background: transparent;
}

.side-menu .el-menu-item {
  height: 43px;
  margin: 3px 0;
  padding: 0 14px !important;
  border-radius: 10px;
  color: #4b5563;
  font-weight: 500;
}

.side-menu .el-menu-item .el-icon {
  margin-right: 10px;
  font-size: 17px;
}

.side-menu .el-menu-item:hover {
  background: #f7f8fa;
  color: #111827;
}

.side-menu .el-menu-item.is-active {
  background: #f0f5ff;
  color: var(--el-color-primary);
  font-weight: 600;
}

.sidebar-foot {
  padding: 18px 22px 22px;
  border-top: 1px solid #f1f3f6;
}

.system-status {
  display: flex;
  align-items: center;
  gap: 7px;
  font-size: 12px;
  color: var(--app-text-secondary);
}

.system-status .dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #10b981;
  box-shadow: 0 0 0 3px rgba(16, 185, 129, 0.12);
}

.version {
  margin-top: 7px;
  font-size: 11px;
  color: var(--app-text-light);
}

.main-area {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-width: 0;
}

.topbar {
  position: sticky;
  top: 0;
  z-index: 20;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
  padding: 0 28px;
  background: rgba(255, 255, 255, 0.92);
  border-bottom: 1px solid var(--app-border);
  backdrop-filter: blur(12px);
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: 7px;
  font-size: 13px;
  color: var(--app-text-light);
}

.breadcrumb .el-icon {
  font-size: 12px;
}

.breadcrumb strong {
  color: var(--app-text);
  font-weight: 600;
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 18px;
}

.role-tag {
  border-color: #e5e7eb;
  color: var(--app-text-secondary);
  background: #fafafa;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 5px 4px 5px 6px;
  border-radius: 12px;
  cursor: pointer;
  outline: none;
  transition: background 0.2s ease;
}

.user-chip:hover {
  background: #f6f7f9;
}

.avatar {
  display: grid;
  place-items: center;
  width: 35px;
  height: 35px;
  border-radius: 10px;
  background: #111827;
  color: #ffffff;
  font-size: 14px;
  font-weight: 600;
}

.user-meta {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
}

.user-meta strong {
  font-size: 13px;
  font-weight: 600;
}

.user-meta span {
  font-size: 11px;
  color: var(--app-text-light);
}

.chevron {
  margin-left: 2px;
  color: #9ca3af;
  font-size: 12px;
}

.content {
  flex: 1;
  width: 100%;
  max-width: 1560px;
  margin: 0 auto;
  padding: 26px 28px 40px;
}

@media (max-width: 960px) {
  :root {
    --app-sidebar-width: 200px;
  }

  .content {
    padding: 20px 18px 32px;
  }

  .topbar {
    padding: 0 18px;
  }

  .role-tag {
    display: none;
  }
}
</style>
