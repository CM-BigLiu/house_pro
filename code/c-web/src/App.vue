<template>
  <AppHeader />
  <router-view />
  <AppFooter />
</template>

<script setup>
import { onMounted } from 'vue'
import AppHeader from '@/components/AppHeader.vue'
import AppFooter from '@/components/AppFooter.vue'
import { getCityTree } from '@/api'
import { store, setCity } from '@/store'
import { normalizeCityTree } from '@/utils'

// 应用启动时加载楼盘字典（城市→区域→商圈树），供头部城市切换与列表页区域/商圈筛选用
onMounted(async () => {
  if (store.cityTree.length) return
  try {
    const data = await getCityTree()
    store.cityTree = normalizeCityTree(data)
    if (!store.currentCityId && store.cityTree.length) setCity(store.cityTree[0].id)
  } catch (e) {
    // 字典加载失败不阻塞页面浏览，错误提示由响应拦截器统一处理
  }
})
</script>
