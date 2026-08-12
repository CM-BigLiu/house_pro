<template>
  <div class="container">
    <div class="breadcrumb">
      <router-link to="/">首页</router-link><span class="sep">/</span>
      <span>{{ isPriceView ? '房价行情' : '小区大全' }}</span>
    </div>

    <!-- 搜索 + 商圈筛选 -->
    <div class="filter-panel">
      <div class="filter-row">
        <span class="filter-label">搜索</span>
        <div class="filter-options">
          <div class="kw-box">
            <input v-model="kw" placeholder="输入小区名或地址" @keyup.enter="applySearch" />
            <button @click="applySearch">搜索</button>
          </div>
        </div>
      </div>
      <FilterRow label="商圈" :options="bizOptions" v-model="bizcircleId" @change="applySearch" />
    </div>

    <div class="result-count">共找到 <b>{{ total }}</b> 个小区<span v-if="isPriceView" style="margin-left: 8px; color: var(--text-light);">（按参考均价从高到低展示当前页）</span></div>

    <div v-loading="loading">
      <div class="comm-list" v-if="displayList.length">
        <div class="comm-item" v-for="c in displayList" :key="c.id" @click="goDetail(c)">
          <div class="cm-main">
            <div class="cm-name">{{ c.name }}</div>
            <div class="cm-meta">{{ c.address || '地址暂无' }}</div>
            <div class="cm-meta" v-if="c.buildYear">建成年代：{{ c.buildYear }}</div>
          </div>
          <div class="cm-price" v-if="c.avgPrice">
            <div class="num">{{ c.avgPrice }}</div>
            <div class="lab">元/平</div>
          </div>
        </div>
      </div>
      <div v-if="!loading && !displayList.length" class="empty">暂无小区数据</div>
    </div>

    <div class="page-wrap" v-if="total > size">
      <el-pagination
        background
        layout="prev, pager, next, total"
        :total="total"
        :page-size="size"
        :current-page="page"
        @current-change="onPage"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getCommunityList } from '@/api'
import { store } from '@/store'
import { normalizeCommunity } from '@/utils'
import FilterRow from '@/components/FilterRow.vue'

const route = useRoute()
const router = useRouter()
const size = 10

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const kw = ref('')
const bizcircleId = ref(null)

// 「房价」导航入口即本页的价格视图：强调均价，前端按均价降序展示当前页
const isPriceView = computed(() => route.query.view === 'price')

// 当前城市全部商圈（跨区域平铺）
const bizOptions = computed(() => {
  const city = store.cityTree.find(c => c.id === store.currentCityId) || store.cityTree[0]
  if (!city) return []
  return city.districts.flatMap(d => d.bizcircles).map(b => ({ label: b.name, value: b.id }))
})

const displayList = computed(() => {
  if (!isPriceView.value) return list.value
  return [...list.value].sort((a, b) => (Number(b.avgPrice) || 0) - (Number(a.avgPrice) || 0))
})

async function fetchList() {
  loading.value = true
  try {
    const params = { page: page.value, size }
    const keyword = kw.value.trim()
    if (keyword) params.keyword = keyword
    if (bizcircleId.value) params.bizcircleId = bizcircleId.value
    const data = await getCommunityList(params)
    // 分页结构 {total, list}（约定第 1 节）
    list.value = ((data && data.list) || []).map(normalizeCommunity)
    total.value = (data && data.total) || 0
  } finally {
    loading.value = false
  }
}

function applySearch() { page.value = 1; fetchList() }
function onPage(p) { page.value = p; fetchList() }
function goDetail(c) { router.push(`/community/${c.id}`) }

onMounted(() => {
  // 支持首页搜索带 keyword 进入
  if (route.query.keyword) kw.value = String(route.query.keyword)
  fetchList()
})
</script>
