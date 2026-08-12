<template>
  <div class="home">
    <!-- 顶部横幅：当前城市 + 大搜索框 -->
    <section class="hero">
      <div class="container">
        <div class="hero-city">
          当前城市：<b>{{ cityName }}</b>
          <span class="hero-city-tip">（可在顶部导航切换城市）</span>
        </div>
        <h1 class="hero-title">真房源 · 安心家</h1>
        <p class="hero-sub">二手房 / 租房 / 小区 / 房价行情，一站式找房平台</p>
        <div class="search-box">
          <div class="search-tabs">
            <span
              v-for="t in searchTabs"
              :key="t.key"
              :class="{ on: searchTarget === t.key }"
              @click="searchTarget = t.key"
            >{{ t.label }}</span>
          </div>
          <div class="search-input">
            <input v-model="keyword" :placeholder="searchPlaceholder" @keyup.enter="doSearch" />
            <button @click="doSearch">开始找房</button>
          </div>
        </div>
      </div>
    </section>

    <!-- 业务入口 -->
    <section class="container entries">
      <div class="entry" v-for="e in entries" :key="e.title" @click="goEntry(e)">
        <div class="e-icon">{{ e.icon }}</div>
        <div class="e-title">{{ e.title }}</div>
        <div class="e-desc">{{ e.desc }}</div>
      </div>
    </section>

    <!-- 精选房源推荐（调出售列表接口） -->
    <section class="container featured">
      <div class="section-head">
        <h2>精选房源</h2>
        <router-link to="/sell" class="more">更多房源 &gt;</router-link>
      </div>
      <div v-loading="loading">
        <div class="f-grid" v-if="featured.length">
          <div class="f-card" v-for="h in featured" :key="h.id" @click="goHouse(h)">
            <div class="f-cover">
              <img :src="h.cover || PLACEHOLDER_IMG" :alt="h.title" loading="lazy" @error="onImgError" />
            </div>
            <div class="f-info">
              <div class="f-title">{{ h.title }}</div>
              <div class="f-meta">
                {{ h.layout }}
                <template v-if="h.area"> · {{ h.area }}㎡</template>
                <template v-if="h.orientation"> · {{ h.orientation }}</template>
              </div>
              <div class="f-bottom">
                <span class="f-comm">{{ h.communityName }}</span>
                <span class="f-price">{{ formatWan(h.totalPrice) }}<i>万</i></span>
              </div>
            </div>
          </div>
        </div>
        <div v-if="!loading && !featured.length" class="empty">暂无推荐房源</div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getSellList } from '@/api'
import { currentCity } from '@/store'
import { normalizeHouse, formatWan, onImgError, PLACEHOLDER_IMG } from '@/utils'

const router = useRouter()

// —— 大搜索框：支持二手房 / 租房 / 小区三个方向 ——
const keyword = ref('')
const searchTarget = ref('sell')
const searchTabs = [
  { key: 'sell', label: '找二手房' },
  { key: 'rent', label: '找租房' },
  { key: 'community', label: '找小区' }
]
const searchPlaceholder = computed(() =>
  searchTarget.value === 'community' ? '输入小区名或地址' : '输入小区名、商圈或房源标题'
)

const cityName = computed(() => (currentCity.value ? currentCity.value.name : '请选择'))

// 业务入口
const entries = [
  { title: '二手房', desc: '真实在售 核验保真', icon: '售', to: { path: '/sell' } },
  { title: '租房', desc: '整租合租 拎包入住', icon: '租', to: { path: '/rent' } },
  { title: '小区大全', desc: '楼盘字典 一目了然', icon: '区', to: { path: '/community' } },
  { title: '地图找房', desc: '商圈聚合 直观找房', icon: '图', to: { path: '/map' } },
  { title: '房价行情', desc: '各小区参考均价', icon: '价', to: { path: '/community', query: { view: 'price' } } },
  { title: '我要卖房', desc: '在线委托 专属服务', icon: '托', to: { path: '/user', query: { tab: 'entrust' } } }
]

function doSearch() {
  const kw = keyword.value.trim()
  const target = searchTarget.value === 'community' ? '/community' : `/${searchTarget.value}`
  router.push({ path: target, query: kw ? { keyword: kw } : {} })
}
function goEntry(e) {
  router.push(e.to)
}

// —— 精选房源：出售列表接口第一页 ——
const loading = ref(false)
const featured = ref([])
async function fetchFeatured() {
  loading.value = true
  try {
    const data = await getSellList({ page: 1, size: 6, sort: 'default' })
    featured.value = ((data && data.list) || []).map(it => normalizeHouse(it, 'sell'))
  } finally {
    loading.value = false
  }
}
function goHouse(h) {
  router.push(`/sell/${h.id}`)
}

onMounted(fetchFeatured)
</script>

<style scoped>
.hero { background: linear-gradient(135deg, #00AE66, #00915a); padding: 72px 0 72px; color: #fff; }
.hero-city { font-size: 14px; opacity: .95; }
.hero-city-tip { font-size: 12px; opacity: .7; }
.hero-title { font-size: 40px; margin-top: 14px; letter-spacing: 2px; }
.hero-sub { margin-top: 10px; opacity: .9; }
.search-box { margin-top: 32px; max-width: 720px; }
.search-tabs { display: flex; gap: 4px; }
.search-tabs span { padding: 8px 22px; background: rgba(255,255,255,.25); color: #fff; border-radius: 6px 6px 0 0; cursor: pointer; font-size: 14px; }
.search-tabs span.on { background: #fff; color: var(--green); font-weight: 600; }
.search-input { display: flex; background: #fff; border-radius: 0 6px 6px 6px; padding: 6px; }
.search-input input { flex: 1; border: none; outline: none; padding: 0 16px; font-size: 15px; height: 44px; color: var(--text-main); }
.search-input button { width: 140px; border: none; border-radius: 4px; background: var(--green); color: #fff; font-size: 16px; cursor: pointer; }
.search-input button:hover { background: var(--green-dark); }

.entries { display: grid; grid-template-columns: repeat(6, 1fr); gap: 14px; margin-top: -28px; position: relative; z-index: 2; }
.entry { background: #fff; border-radius: 8px; padding: 20px 12px; text-align: center; cursor: pointer; box-shadow: 0 4px 16px rgba(0,0,0,.06); transition: transform .15s; }
.entry:hover { transform: translateY(-3px); }
.e-icon { width: 44px; height: 44px; margin: 0 auto 10px; border-radius: 50%; background: var(--green-light); color: var(--green); font-weight: 700; display: flex; align-items: center; justify-content: center; font-size: 18px; }
.e-title { font-weight: 600; }
.e-desc { color: var(--text-light); font-size: 12px; margin-top: 4px; }

.featured { margin-top: 36px; }
.section-head { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.section-head h2 { font-size: 22px; }
.section-head .more { color: var(--text-light); }
.section-head .more:hover { color: var(--green); }
.f-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; }
.f-card { background: #fff; border-radius: 8px; overflow: hidden; cursor: pointer; transition: box-shadow .2s; }
.f-card:hover { box-shadow: 0 8px 24px rgba(0,0,0,.1); }
.f-cover { height: 180px; background: #eef1f3; }
.f-cover img { width: 100%; height: 100%; object-fit: cover; }
.f-info { padding: 12px 14px 14px; }
.f-title { font-weight: 600; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.f-meta { color: var(--text-sub); font-size: 13px; margin-top: 6px; }
.f-bottom { display: flex; justify-content: space-between; align-items: center; margin-top: 10px; gap: 8px; }
.f-comm { color: var(--text-light); font-size: 12px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.f-price { color: var(--price-red); font-size: 20px; font-weight: 700; flex: none; }
.f-price i { font-style: normal; font-size: 12px; margin-left: 2px; }
</style>
