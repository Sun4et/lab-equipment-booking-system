import { createRouter, createWebHashHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { public: true, title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { public: true, title: '注册' }
  },
  {
    path: '/',
    component: () => import('../layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '首页', icon: 'HomeFilled', roles: ['STUDENT', 'TEACHER', 'ADMIN'] }
      },
      {
        path: 'equipment',
        name: 'Equipment',
        component: () => import('../views/EquipmentBrowse.vue'),
        meta: { title: '设备预约', icon: 'Monitor', roles: ['STUDENT', 'TEACHER'] }
      },
      {
        path: 'my-bookings',
        name: 'MyBookings',
        component: () => import('../views/MyBookings.vue'),
        meta: { title: '我的预约', icon: 'Tickets', roles: ['STUDENT', 'TEACHER'] }
      },
      {
        path: 'approvals',
        name: 'Approvals',
        component: () => import('../views/Approvals.vue'),
        meta: { title: '预约审批', icon: 'Stamp', roles: ['TEACHER', 'ADMIN'] }
      },
      {
        path: 'announcements',
        name: 'Announcements',
        component: () => import('../views/AnnouncementList.vue'),
        meta: { title: '公告', icon: 'Bell', roles: ['STUDENT', 'TEACHER', 'ADMIN'] }
      },
      {
        path: 'admin/users',
        name: 'UserManagement',
        component: () => import('../views/UserManagement.vue'),
        meta: { title: '用户管理', icon: 'User', roles: ['ADMIN'] }
      },
      {
        path: 'admin/categories',
        name: 'CategoryManagement',
        component: () => import('../views/CategoryManagement.vue'),
        meta: { title: '设备分类', icon: 'Menu', roles: ['ADMIN'] }
      },
      {
        path: 'admin/labs',
        name: 'LabManagement',
        component: () => import('../views/LabManagement.vue'),
        meta: { title: '实验室管理', icon: 'OfficeBuilding', roles: ['ADMIN'] }
      },
      {
        path: 'admin/equipment',
        name: 'EquipmentManagement',
        component: () => import('../views/EquipmentManagement.vue'),
        meta: { title: '设备管理', icon: 'Setting', roles: ['ADMIN'] }
      },
      {
        path: 'admin/announcements',
        name: 'AnnouncementManagement',
        component: () => import('../views/AnnouncementManagement.vue'),
        meta: { title: '公告管理', icon: 'Notification', roles: ['ADMIN'] }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('../views/Profile.vue'),
        meta: { title: '个人中心', icon: 'UserFilled', roles: ['STUDENT', 'TEACHER', 'ADMIN'] }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('../views/NotFound.vue'),
    meta: { public: true, title: '页面不存在' }
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach((to) => {
  document.title = `${to.meta.title ? to.meta.title + ' - ' : ''}实验室设备预约与管理系统`
  const auth = useAuthStore()
  if (to.meta.public) {
    if (auth.token && (to.path === '/login' || to.path === '/register')) {
      return '/dashboard'
    }
    return true
  }
  if (!auth.token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.meta.roles && !to.meta.roles.includes(auth.role)) {
    return '/dashboard'
  }
  return true
})

export default router
