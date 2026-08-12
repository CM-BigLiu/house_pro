import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '../utils/auth.js'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/login/Index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('../layout/Index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/dashboard/Index.vue'),
        meta: { title: '数据看板' }
      },
      {
        path: 'house/sell',
        name: 'HouseSell',
        component: () => import('../views/house/Sell.vue'),
        meta: { title: '出售房源管理' }
      },
      {
        path: 'house/sell/fill',
        name: 'HouseSellFill',
        component: () => import('../views/house/SellFill.vue'),
        meta: { title: '出售房源填报' }
      },
      {
        path: 'house/rent',
        name: 'HouseRent',
        component: () => import('../views/house/Rent.vue'),
        meta: { title: '出租房源管理' }
      },
      {
        path: 'house/rent/fill',
        name: 'HouseRentFill',
        component: () => import('../views/house/RentFill.vue'),
        meta: { title: '出租房源填报' }
      },
      {
        path: 'house/sell/:id',
        name: 'HouseSellDetail',
        component: () => import('../views/house/SellDetail.vue'),
        meta: { title: '出售房源详情' }
      },
     {
       path: 'house/rent/:id',
       name: 'HouseRentDetail',
       component: () => import('../views/house/RentDetail.vue'),
       meta: { title: '出租房源详情' }
     },
      {
        path: 'house/sell/pool',
        name: 'HouseSellPool',
        component: () => import('../views/house/SellPool.vue'),
        meta: { title: '出售房屋资源池' }
      },
      {
        path: 'house/rent/pool',
        name: 'HouseRentPool',
        component: () => import('../views/house/RentPool.vue'),
        meta: { title: '出租房屋资源池' }
      },
     {
       path: 'customer',
        name: 'Customer',
        component: () => import('../views/customer/Index.vue'),
        meta: { title: '客户管理' }
      },
      {
        path: 'attendance',
        name: 'Attendance',
        component: () => import('../views/attendance/Index.vue'),
        meta: { title: '考勤管理' }
      },
      {
        path: 'appointment',
        name: 'Appointment',
        component: () => import('../views/appointment/Index.vue'),
        meta: { title: '预约管理' }
      },
      {
        path: 'entrust',
        name: 'Entrust',
        component: () => import('../views/entrust/Index.vue'),
        meta: { title: '委托管理' }
      },
      {
        path: 'community',
        name: 'Community',
        component: () => import('../views/community/Index.vue'),
        meta: { title: '小区管理' }
      },
      {
        path: 'survey',
        name: 'Survey',
        component: () => import('../views/survey/Index.vue'),
        meta: { title: '实勘管理' }
      },
      {
        path: 'key',
        name: 'Key',
        component: () => import('../views/key/Index.vue'),
        meta: { title: '钥匙管理' }
      },
      {
        path: 'review',
        name: 'Review',
        component: () => import('../views/review/Index.vue'),
        meta: { title: '评价管理' }
      },
      {
        path: 'sys/menu',
        name: 'SysMenu',
        component: () => import('../views/sys/Menu.vue'),
        meta: { title: '菜单管理' }
      },
      {
        path: 'sys/staff',
        name: 'SysStaff',
        component: () => import('../views/sys/Staff.vue'),
        meta: { title: '员工管理' }
      },
      {
        path: 'sys/role',
        name: 'SysRole',
        component: () => import('../views/sys/Role.vue'),
        meta: { title: '权限管理' }
      }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  document.title = to.meta.title
    ? `${to.meta.title} - 代老大的房产 · 经纪人工作台`
    : '代老大的房产 · 经纪人工作台'
  if (to.path === '/login') return true
  if (!getToken()) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  return true
})

export default router
