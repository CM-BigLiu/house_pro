<template>
  <div class="container">
    <div class="breadcrumb">
      <router-link to="/">首页</router-link><span class="sep">/</span><span>地图找房</span>
    </div>

    <div class="map-toolbar">
      <div class="map-tabs">
        <span :class="{ on: type === 'sell' }" @click="switchType('sell')">二手房</span>
        <span :class="{ on: type === 'rent' }" @click="switchType('rent')">租房</span>
      </div>
      <span class="map-tip">数据按商圈聚合，点击气泡或左侧列表查看该商圈房源</span>
    </div>

    <div class="map-layout" v-loading="loading">
      <!-- 左侧：商圈聚合列表 -->
      <div class="map-list">
        <div
          v-for="p in points"
          :key="p.bizcircleId"
          class="map-item"
          :class="{ on: activeId === p.bizcircleId }"
          @mouseenter="activeId = p.bizcircleId"
          @mouseleave="activeId = null"
          @click="goList(p)"
        >
          <div class="m-name">{{ p.name }}</div>
          <div class="m-meta">{{ p.count }} 套</div>
          <div class="m-price" v-if="p.avgPrice">{{ avgText(p) }}</div>
        </div>
        <div v-if="!loading && !points.length" class="empty">暂无数据</div>
      </div>

      <!--
        右侧地图区域（占位实现：无真实地图 Key，用静态网格底图 + 经纬度相对坐标渲染聚合气泡）
        ┌─────────────────────────────────────────────────────────────────┐
        │ 真实地图 API 接入位置：申请高德/百度地图 Key 后——                  │
        │ 1) 在 index.html 引入地图 JS SDK（如 AMap Loader）；              │
        │ 2) 将下方 .map-canvas 容器作为地图挂载节点（id="mapContainer"）；  │
        │ 3) onMounted 中初始化地图实例（new AMap.Map('mapContainer', ...)）；│
        │ 4) 把 points 渲染为 Marker / 聚合点（如 AMap.MarkerCluster）；     │
        │ 5) Marker 点击回调中调用 goList(point) 跳转对应商圈房源列表。       │
        └─────────────────────────────────────────────────────────────────┘
      -->
      <div class="map-canvas" id="mapContainer">
        <div
          v-for="p in points"
          :key="'b-' + p.bizcircleId"
          class="map-bubble"
          :class="{ on: activeId === p.bizcircleId }"
          :style="bubbleStyle(p)"
          @mouseenter="activeId = p.bizcircleId"
          @mouseleave="activeId = null"
          @click="goList(p)"
        >
          <div class="b-count">{{ p.count }}</div>
          <div class="b-name">{{ p.name }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMapPoints } from '@/api'
import { pick } from '@/utils'

const router = useRouter()
const type = ref('sell') // sell | rent
const points = ref([])
const loading = ref(false)
const activeId = ref(null)

// 点位适配：约定返回 {bizcircleId, name, lng, lat, count, avgPrice}
function normalizePoint(p) {
  return {
    bizcircleId: pick(p, 'bizcircleId', 'bizcircle_id', 'id'),
    name: p.name || '',
    lng: Number(p.lng),
    lat: Number(p.lat),
    count: p.count || 0,
    avgPrice: pick(p, 'avgPrice', 'avg_price')
  }
}

async function fetchPoints() {
  loading.value = true
  try {
    const data = await getMapPoints({ type: type.value })
    const arr = Array.isArray(data) ? data : (data && data.list) || []
    points.value = arr.map(normalizePoint).filter(p => !Number.isNaN(p.lng) && !Number.isNaN(p.lat))
  } finally {
    loading.value = false
  }
}

function switchType(t) {
  type.value = t
  fetchPoints()
}

// 按经纬度相对位置把聚合点投射到占位底图（min/max 归一化为百分比，四周留 10% 边距）
function bubbleStyle(p) {
  const xs = points.value.map(x => x.lng)
  const ys = points.value.map(x => x.lat)
  const minX = Math.min(...xs)
  const maxX = Math.max(...xs)
  const minY = Math.min(...ys)
  const maxY = Math.max(...ys)
  const spanX = maxX - minX || 1
  const spanY = maxY - minY || 1
  const left = 10 + ((p.lng - minX) / spanX) * 80
  const top = 10 + (1 - (p.lat - minY) / spanY) * 80
  return { left: left + '%', top: top + '%' }
}

function avgText(p) {
  // 出售均价按 元/平 展示，租赁均价按 元/月 展示
  return type.value === 'sell' ? `${p.avgPrice} 元/平` : `${p.avgPrice} 元/月`
}

function goList(p) {
  router.push({ path: type.value === 'sell' ? '/sell' : '/rent', query: { bizcircleId: p.bizcircleId } })
}

onMounted(fetchPoints)
</script>

<style scoped>
.map-toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 14px; }
.map-tabs { display: inline-flex; background: #fff; border: 1px solid var(--border); border-radius: 4px; overflow: hidden; }
.map-tabs span { padding: 8px 24px; cursor: pointer; color: var(--text-sub); }
.map-tabs span.on { background: var(--green); color: #fff; }
.map-tip { color: var(--text-light); font-size: 12px; }
.map-layout { display: flex; gap: 16px; }
.map-list { width: 300px; flex: none; background: #fff; border-radius: 6px; max-height: 640px; overflow: auto; }
.map-item { display: flex; align-items: center; gap: 10px; padding: 14px 16px; border-bottom: 1px solid #f4f4f4; cursor: pointer; }
.map-item:last-child { border-bottom: none; }
.map-item:hover, .map-item.on { background: var(--green-light); }
.m-name { font-weight: 600; }
.m-meta { color: var(--text-sub); font-size: 12px; flex: none; }
.m-price { margin-left: auto; color: var(--price-red); font-weight: 600; font-size: 13px; flex: none; }
.map-canvas {
  position: relative; flex: 1; height: 640px; border-radius: 6px; overflow: hidden;
  border: 1px solid var(--border); background-color: #e9f2ec;
  background-image: linear-gradient(#dce8e0 1px, transparent 1px), linear-gradient(90deg, #dce8e0 1px, transparent 1px);
  background-size: 40px 40px;
}
.map-bubble { position: absolute; transform: translate(-50%, -50%); display: flex; flex-direction: column; align-items: center; cursor: pointer; z-index: 1; }
.map-bubble .b-count { min-width: 44px; height: 44px; padding: 0 8px; border-radius: 22px; background: var(--green); color: #fff; font-weight: 700; display: flex; align-items: center; justify-content: center; box-shadow: 0 2px 8px rgba(0,174,102,.4); transition: transform .15s; }
.map-bubble .b-name { margin-top: 4px; background: #fff; border-radius: 3px; padding: 1px 8px; font-size: 12px; color: var(--text-sub); box-shadow: 0 1px 4px rgba(0,0,0,.12); white-space: nowrap; }
.map-bubble.on { z-index: 2; }
.map-bubble.on .b-count { background: #008f54; transform: scale(1.15); }
</style>
