<template>
  <div class="container" v-loading="loading">
    <div class="breadcrumb">
      <router-link to="/">首页</router-link><span class="sep">/</span>
      <router-link to="/community">小区</router-link><span class="sep">/</span>
      <span>{{ community.name || '小区详情' }}</span>
    </div>

    <div class="section" v-if="community.id" style="margin-top: 0;">
      <div class="community-card">
        <div>
          <div class="c-name" style="font-size: 20px;">{{ community.name }}</div>
          <div class="c-meta">
            <div>地址：{{ community.address || '暂无' }}</div>
            <div v-if="community.buildYear">建成年代：{{ community.buildYear }}</div>
            <div v-if="community.lng && community.lat">坐标：{{ community.lng }}, {{ community.lat }}</div>
          </div>
        </div>
        <div class="c-price" v-if="community.avgPrice">
          <div class="num">{{ community.avgPrice }}</div>
          <div class="lab">参考均价（元/平）</div>
        </div>
      </div>
    </div>

    <!-- 在售 / 在租数量（接口约定：小区详情含在售/在租数量） -->
    <div class="cd-stats" v-if="community.id">
      <div class="cd-stat" @click="goSell">
        <div class="s-num">{{ sellCount }}</div>
        <div class="s-lab">在售房源（套）</div>
        <el-button type="primary" plain size="small" style="margin-top: 12px;">查看在售房源</el-button>
      </div>
      <div class="cd-stat" @click="goRent">
        <div class="s-num">{{ rentCount }}</div>
        <div class="s-lab">在租房源（套）</div>
        <el-button type="primary" plain size="small" style="margin-top: 12px;">查看在租房源</el-button>
      </div>
    </div>

    <div v-if="!loading && !community.id" class="empty">小区不存在或已下线</div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getCommunityDetail } from '@/api'
import { normalizeCommunity, pick } from '@/utils'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const community = ref({})
const sellCount = ref(0)
const rentCount = ref(0)

async function fetchDetail() {
  if (!route.params.id) return
  loading.value = true
  try {
    const data = (await getCommunityDetail(route.params.id)) || {}
    const raw = data.community || data
    community.value = normalizeCommunity(raw)
    // 在售/在租数量：可能在详情顶层，也可能随小区对象返回，做防御性取值
    sellCount.value = pick(data, 'sellCount', 'sell_count', 'onSellCount') ?? pick(raw, 'sellCount', 'sell_count') ?? 0
    rentCount.value = pick(data, 'rentCount', 'rent_count', 'onRentCount') ?? pick(raw, 'rentCount', 'rent_count') ?? 0
  } finally {
    loading.value = false
  }
}

// 列表接口 keyword 支持小区名模糊（约定），跳到对应房源列表页查看该小区房源
function goSell() { router.push({ path: '/sell', query: { keyword: community.value.name } }) }
function goRent() { router.push({ path: '/rent', query: { keyword: community.value.name } }) }

watch(() => route.params.id, fetchDetail, { immediate: true })
</script>
