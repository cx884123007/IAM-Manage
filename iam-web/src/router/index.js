import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '@/utils/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/components/layout/AppLayout.vue'),
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      {
        path: 'users',
        name: 'User',
        component: () => import('@/views/user/index.vue'),
        meta: { title: '用户管理', icon: 'User', permission: 'system:user:list' }
      },
      {
        path: 'roles',
        name: 'Role',
        component: () => import('@/views/role/index.vue'),
        meta: { title: '角色管理', icon: 'UserFilled', permission: 'system:role:list' }
      },
      {
        path: 'permissions',
        name: 'Permission',
        component: () => import('@/views/permission/index.vue'),
        meta: { title: '菜单管理', icon: 'Menu', permission: 'system:perm:list' }
      },
      {
        path: 'biz/accounts',
        name: 'BizAccount',
        component: () => import('@/views/account/index.vue'),
        meta: { title: '账号管理', icon: 'Avatar', permission: 'biz:account:list' }
      },
      {
        path: 'depts',
        name: 'Dept',
        component: () => import('@/views/dept/index.vue'),
        meta: { title: '部门管理', icon: 'OfficeBuilding', permission: 'system:dept:list' }
      },
      {
        path: 'logs/operation',
        name: 'OperationLog',
        component: () => import('@/views/log/operation.vue'),
        meta: { title: '操作日志', icon: 'Tickets', permission: 'system:log:operation' }
      },
      {
        path: 'integration/systems',
        name: 'IntegrationSystem',
        component: () => import('@/views/integration/system/index.vue'),
        meta: { title: '接入管理', icon: 'Monitor', permission: 'integration:system:list' }
      },
      {
        path: 'integration/sync',
        name: 'IntegrationSync',
        component: () => import('@/views/integration/sync/index.vue'),
        meta: { title: '数据同步', icon: 'Refresh', permission: 'integration:sync:list' }
      },
      {
        path: 'integration/auth',
        name: 'IntegrationAuth',
        component: () => import('@/views/integration/auth/index.vue'),
        meta: { title: '认证管理', icon: 'Lock', permission: 'integration:auth:list' }
      },
      {
        path: 'integration/scope',
        name: 'IntegrationScope',
        component: () => import('@/views/integration/scope/index.vue'),
        meta: { title: 'Scope映射', icon: 'Connection', permission: 'integration:scope:list' }
      },
      {
        path: 'logs/login',
        name: 'LoginLog',
        component: () => import('@/views/log/login.vue'),
        meta: { title: '登录日志', icon: 'Notebook', permission: 'system:log:login' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// Navigation guard
router.beforeEach((to, from, next) => {
  const token = getToken()

  if (to.meta.requiresAuth !== false && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    next('/')
  } else {
    next()
  }
})

export default router
