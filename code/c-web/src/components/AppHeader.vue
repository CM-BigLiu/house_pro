<template>
  <header class="header">
    <div class="container header-inner">
      <router-link to="/" class="logo">代老大<span>的房产</span></router-link>
      <el-select
        :model-value="store.currentCityId"
        size="small"
        class="city-select"
        placeholder="选择城市"
        @change="onCityChange"
      >
        <el-option v-for="c in store.cityTree" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <nav class="nav">
        <router-link to="/sell" :class="{ on: isOn('/sell') }">二手房</router-link>
        <router-link to="/rent" :class="{ on: isOn('/rent') }">租房</router-link>
        <router-link to="/community" :class="{ on: isOn('/community') && route.query.view !== 'price' }">小区</router-link>
        <router-link to="/community?view=price" :class="{ on: isOn('/community') && route.query.view === 'price' }">房价</router-link>
        <router-link to="/map" :class="{ on: isOn('/map') }">地图找房</router-link>
      </nav>
      <div class="user-area">
        <template v-if="isLogin">
          <router-link to="/user" class="nick">{{ nickname }}</router-link>
          <span class="logout" @click="onLogout">退出</span>
        </template>
        <template v-else>
          <router-link to="/login">登录</router-link>
          <span>/</span>
          <router-link :to="{ path: '/login', query: { mode: 'register' } }">注册</router-link>
        </template>
      </div>
    </div>
  </header>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { store, isLogin, logout, setCity } from '@/store'

const route = useRoute()
const router = useRouter()

const isOn = (p) => route.path.startsWith(p)
const nickname = computed(() => (store.user && (store.user.nickname || store.user.phone)) || '个人中心')

function onCityChange(id) {
  setCity(id)
  ElMessage.success('已切换城市')
}

function onLogout() {
  logout()
  ElMessage.success('已退出登录')
  if (route.meta.requiresAuth) router.push('/')
}
</script>
