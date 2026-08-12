import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', name: 'home', component: () => import('@/views/Home.vue'), meta: { title: '首页' } },
  { path: '/sell', name: 'sell', component: () => import('@/views/SellList.vue'), meta: { title: '二手房' } },
  { path: '/rent', name: 'rent', component: () => import('@/views/RentList.vue'), meta: { title: '租房' } },
  { path: '/sell/:id', name: 'sellDetail', component: () => import('@/views/SellDetail.vue'), meta: { title: '房源详情' } },
  { path: '/rent/:id', name: 'rentDetail', component: () => import('@/views/RentDetail.vue'), meta: { title: '房源详情' } },
  { path: '/map', name: 'map', component: () => import('@/views/MapSearch.vue'), meta: { title: '地图找房' } },
  { path: '/community', name: 'community', component: () => import('@/views/CommunityList.vue'), meta: { title: '小区' } },
  { path: '/community/:id', name: 'communityDetail', component: () => import('@/views/CommunityDetail.vue'), meta: { title: '小区详情' } },
  { path: '/login', name: 'login', component: () => import('@/views/Login.vue'), meta: { title: '登录' } },
  { path: '/user', name: 'user', component: () => import('@/views/UserCenter.vue'), meta: { title: '个人中心', requiresAuth: true } },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach((to) => {
  document.title = (to.meta.title ? to.meta.title + ' - ' : '') + '代老大的房产'
  // 需要登录的页面统一拦截到登录页，登录后回跳
  if (to.meta.requiresAuth && !localStorage.getItem('token')) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  return true
})

export default router
