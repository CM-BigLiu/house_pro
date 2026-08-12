<template>
  <div class="container">
    <!-- 面包屑 -->
    <div class="breadcrumb">
      <router-link to="/">首页</router-link><span class="sep">/</span><span>二手房</span>
    </div>

    <!-- 筛选栏 -->
    <div class="filter-panel">
      <div class="filter-row">
        <span class="filter-label">搜索</span>
        <div class="filter-options">
          <div class="kw-box">
            <input v-model="kw" placeholder="输入小区名或房源标题" @keyup.enter="applyKeyword" />
            <button @click="applyKeyword">搜索</button>
          </div>
        </div>
      </div>
      <FilterRow label="区域" :options="districtOptions" v-model="filters.districtId" @change="onDistrictChange" />
      <FilterRow v-if="bizcircleOptions.length" label="商圈" :options="bizcircleOptions" v-model="filters.bizcircleId" @change="onFilterChange" />
      <FilterRow label="总价" :options="priceOptions" :model-value="priceValue" @change="onPriceChange">
        <span class="range-inputs">
          <input v-model="customMin" placeholder="最低(万)" @keyup.enter="applyCustomPrice" />
          <span>-</span>
          <input v-model="customMax" placeholder="最高(万)" @keyup.enter="applyCustomPrice" />
          <button @click="applyCustomPrice">确定</button>
        </span>
      </FilterRow>
      <FilterRow label="户型" :options="layoutOptions" v-model="filters.layout" @change="onFilterChange" />
      <FilterRow label="面积" :options="areaOptions" :model-value="areaValue" @change="onAreaChange" />
      <FilterRow label="朝向" :options="orientationOptions" v-model="filters.orientation" @change="onFilterChange" />
      <FilterRow label="标签" :options="tagOptions" v-model="filters.tag" @change="onFilterChange" />
    </div>

    <!-- 排序 -->
    <div class="sort-bar">
      <span
        v-for="t in sortTabs"
        :key="t.key"
        class="sort-item"
        :class="{ on: isSortOn(t.key) }"
        @click="clickSort(t.key)"
      >{{ t.label }}{{ sortArrow(t.key) }}</span>
    </div>
    <div class="result-count">共找到 <b>{{ total }}</b> 套房源</div>

    <!-- 房源列表 -->
    <div v-loading="loading">
      <HouseCard v-for="h in list" :key="h.id" :house="h" type="sell" />
      <div v-if="!loading && !list.length" class="empty">暂无符合条件的房源，换个筛选条件试试</div>
    </div>
    <div class="page-wrap" v-if="total > size">
      <el-pagination
        background
        layout="prev, pager, next, total"
        :total="total"
        :page-size="size"
        :current-page="filters.page"
        @current-change="onPage"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getSellList } from '@/api'
import { store } from '@/store'
import { normalizeHouse } from '@/utils'
import HouseCard from '@/components/HouseCard.vue'
import FilterRow from '@/components/FilterRow.vue'

const route = useRoute()
const router = useRouter()
const size = 10

const loading = ref(false)
const list = ref([])
const total = ref(0)
const kw = ref('')
const customMin = ref('')
const customMax = ref('')

const filters = reactive({
  keyword: '',
  districtId: null,   // 仅用于前端展开商圈行，接口约定只支持 bizcircleId 过滤
  bizcircleId: null,
  minPrice: null, maxPrice: null, // 单位：元（选项与自定义输入的「万」会换算）
  layout: '',
  minArea: null, maxArea: null,
  orientation: '',
  tag: '',
  sort: 'default',
  page: 1
})

// —— 筛选选项配置 ——
const priceOptions = [
  { label: '100万以下', value: { min: null, max: 1000000 } },
  { label: '100-150万', value: { min: 1000000, max: 1500000 } },
  { label: '150-200万', value: { min: 1500000, max: 2000000 } },
  { label: '200-250万', value: { min: 2000000, max: 2500000 } },
  { label: '250-300万', value: { min: 2500000, max: 3000000 } },
  { label: '300万以上', value: { min: 3000000, max: null } }
]
const layoutOptions = [
  { label: '一室', value: '1室' },
  { label: '二室', value: '2室' },
  { label: '三室', value: '3室' },
  { label: '四室', value: '4室' },
  { label: '五室及以上', value: '5室' }
]
const areaOptions = [
  { label: '50㎡以下', value: { min: null, max: 50 } },
  { label: '50-70㎡', value: { min: 50, max: 70 } },
  { label: '70-90㎡', value: { min: 70, max: 90 } },
  { label: '90-110㎡', value: { min: 90, max: 110 } },
  { label: '110-130㎡', value: { min: 110, max: 130 } },
  { label: '130-150㎡', value: { min: 130, max: 150 } },
  { label: '150㎡以上', value: { min: 150, max: null } }
]
const orientationOptions = ['东', '南', '西', '北', '南北'].map(v => ({ label: v, value: v }))
const tagOptions = ['近地铁', '学区房', '满五唯一', '精装修', '随时看房', '南北通透'].map(v => ({ label: v, value: v }))

// 当前城市下的区域/商圈（商圈随区域联动）
const districts = computed(() => {
  const city = store.cityTree.find(c => c.id === store.currentCityId) || store.cityTree[0]
  return city ? city.districts : []
})
const districtOptions = computed(() => districts.value.map(d => ({ label: d.name, value: d.id })))
const bizcircleOptions = computed(() => {
  const d = districts.value.find(x => x.id === filters.districtId)
  return d ? d.bizcircles.map(b => ({ label: b.name, value: b.id })) : []
})

const priceValue = computed(() =>
  (filters.minPrice == null && filters.maxPrice == null) ? null : { min: filters.minPrice, max: filters.maxPrice }
)
const areaValue = computed(() =>
  (filters.minArea == null && filters.maxArea == null) ? null : { min: filters.minArea, max: filters.maxArea }
)

// —— 排序（sort 枚举见接口约定：default/price_asc/price_desc/area_desc/time_desc）——
const sortTabs = [
  { key: 'default', label: '综合' },
  { key: 'price', label: '总价' },
  { key: 'unitPrice', label: '单价' },
  { key: 'area', label: '面积' },
  { key: 'time', label: '最新' }
]
function isSortOn(key) {
  const s = filters.sort
  if (key === 'price') return s === 'price_asc' || s === 'price_desc'
  if (key === 'unitPrice') return s === 'unit_price_asc' || s === 'unit_price_desc'
  if (key === 'area') return s === 'area_desc'
  if (key === 'time') return s === 'time_desc'
  return s === 'default'
}
function sortArrow(key) {
  const s = filters.sort
  if (key === 'price') return s === 'price_asc' ? ' ↑' : s === 'price_desc' ? ' ↓' : ''
  if (key === 'unitPrice') return s === 'unit_price_asc' ? ' ↑' : s === 'unit_price_desc' ? ' ↓' : ''
  return ''
}
function clickSort(key) {
  if (key === 'price') {
    filters.sort = filters.sort === 'price_asc' ? 'price_desc' : 'price_asc'
  } else if (key === 'unitPrice') {
    // 注意：接口约定的 sort 枚举暂无单价排序，此处按 unit_price_asc/unit_price_desc 传递；
    // 后端未识别时应按默认排序处理，待后端扩展该枚举后即自动生效
    filters.sort = filters.sort === 'unit_price_asc' ? 'unit_price_desc' : 'unit_price_asc'
  } else if (key === 'area') {
    filters.sort = 'area_desc'
  } else if (key === 'time') {
    filters.sort = 'time_desc'
  } else {
    filters.sort = 'default'
  }
  onFilterChange()
}

// —— 筛选状态与 URL query 双向同步：变更统一 replace query，由 watcher 解析并请求 ——
function pushQuery() {
  const f = filters
  const query = {}
  if (f.keyword) query.keyword = f.keyword
  if (f.districtId) query.districtId = f.districtId
  if (f.bizcircleId) query.bizcircleId = f.bizcircleId
  if (f.minPrice != null) query.minPrice = f.minPrice
  if (f.maxPrice != null) query.maxPrice = f.maxPrice
  if (f.layout) query.layout = f.layout
  if (f.minArea != null) query.minArea = f.minArea
  if (f.maxArea != null) query.maxArea = f.maxArea
  if (f.orientation) query.orientation = f.orientation
  if (f.tag) query.tag = f.tag
  if (f.sort && f.sort !== 'default') query.sort = f.sort
  if (f.page > 1) query.page = f.page
  router.replace({ query })
}

function onFilterChange() { filters.page = 1; pushQuery() }
function onDistrictChange() { filters.bizcircleId = null; onFilterChange() }
function onPriceChange(v) { filters.minPrice = v ? v.min : null; filters.maxPrice = v ? v.max : null; onFilterChange() }
function onAreaChange(v) { filters.minArea = v ? v.min : null; filters.maxArea = v ? v.max : null; onFilterChange() }
function applyKeyword() { filters.keyword = kw.value.trim(); onFilterChange() }
function applyCustomPrice() {
  const min = Number(customMin.value)
  const max = Number(customMax.value)
  filters.minPrice = customMin.value !== '' && !Number.isNaN(min) ? Math.round(min * 10000) : null
  filters.maxPrice = customMax.value !== '' && !Number.isNaN(max) ? Math.round(max * 10000) : null
  onFilterChange()
}
function onPage(p) { filters.page = p; pushQuery() }

function parseQuery() {
  const q = route.query
  filters.keyword = q.keyword || ''
  filters.districtId = q.districtId ? Number(q.districtId) : null
  filters.bizcircleId = q.bizcircleId ? Number(q.bizcircleId) : null
  filters.minPrice = q.minPrice != null ? Number(q.minPrice) : null
  filters.maxPrice = q.maxPrice != null ? Number(q.maxPrice) : null
  filters.layout = q.layout || ''
  filters.minArea = q.minArea != null ? Number(q.minArea) : null
  filters.maxArea = q.maxArea != null ? Number(q.maxArea) : null
  filters.orientation = q.orientation || ''
  filters.tag = q.tag || ''
  filters.sort = q.sort || 'default'
  filters.page = q.page ? Number(q.page) : 1
  kw.value = filters.keyword
  customMin.value = filters.minPrice != null ? String(filters.minPrice / 10000) : ''
  customMax.value = filters.maxPrice != null ? String(filters.maxPrice / 10000) : ''
  // 仅带 bizcircleId 进入时（如地图找房跳转），反推所属区域以展开商圈行
  if (filters.bizcircleId && !filters.districtId) {
    for (const c of store.cityTree) {
      const hit = c.districts.find(d => d.bizcircles.some(b => b.id === filters.bizcircleId))
      if (hit) { filters.districtId = hit.id; break }
    }
  }
}

async function fetchList() {
  loading.value = true
  try {
    const f = filters
    const params = { page: f.page, size, sort: f.sort }
    if (f.keyword) params.keyword = f.keyword
    if (f.bizcircleId) params.bizcircleId = f.bizcircleId
    if (f.minPrice != null) params.minPrice = f.minPrice
    if (f.maxPrice != null) params.maxPrice = f.maxPrice
    if (f.layout) params.layout = f.layout
    if (f.minArea != null) params.minArea = f.minArea
    if (f.maxArea != null) params.maxArea = f.maxArea
    if (f.orientation) params.orientation = f.orientation
    if (f.tag) params.tag = f.tag
    const data = await getSellList(params)
    // 分页结构 {total, list}（约定第 1 节）
    list.value = ((data && data.list) || []).map(it => normalizeHouse(it, 'sell'))
    total.value = (data && data.total) || 0
  } finally {
    loading.value = false
  }
}

watch(() => route.query, () => { parseQuery(); fetchList() }, { immediate: true })
</script>
