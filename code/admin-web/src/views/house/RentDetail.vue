<template>
  <div class="page-wrap" v-loading="loading">
    <!-- 顶部：返回 + 标题 + 状态 + 编辑 -->
    <div class="page-card header-card">
      <div class="header-left">
        <el-button link type="primary" @click="goBack">
          <el-icon><Back /></el-icon>返回列表
        </el-button>
        <div class="title-box">
          <span class="title">{{ house.title || `出租房源 #${id}` }}</span>
          <el-tag :type="statusTag.type" size="small">{{ statusTag.text }}</el-tag>
          <el-tag v-if="rentTypeTag" :type="rentTypeTag.type" size="small" effect="plain">{{ rentTypeTag.text }}</el-tag>
          <el-tag v-for="t in splitTags(house.tags)" :key="t" size="small" effect="plain" class="tag-item">{{ t }}</el-tag>
        </div>
      </div>
      <el-button type="primary" @click="formVisible = true">
        <el-icon><Edit /></el-icon>编辑
      </el-button>
    </div>

    <!-- 图片画廊（按 室内/户型图/小区图 分组） -->
    <div class="page-card" v-if="imageGroups.length">
      <div class="card-title">房源图片</div>
      <div v-for="g in imageGroups" :key="g.type" class="img-group">
        <div class="group-name">{{ g.name }}（{{ g.list.length }}）</div>
        <div class="img-list">
          <el-image
            v-for="(url, i) in g.list"
            :key="i"
            :src="url"
            :preview-src-list="g.list"
            :initial-index="i"
            preview-teleported
            fit="cover"
            class="house-img"
          />
        </div>
      </div>
    </div>

    <!-- 合租房间信息 -->
    <div class="page-card" v-if="rooms.length">
      <div class="card-title">房间信息</div>
      <el-row :gutter="16">
        <el-col :span="12" v-for="(room, idx) in rooms" :key="idx">
          <el-card class="room-card" shadow="never">
            <div class="room-title">
              <span>{{ room.name || `房间${idx + 1}` }}</span>
              <span class="room-price" v-if="room.rent != null">{{ formatRent(room.rent) }}</span>
            </div>
            <div class="room-tags">
              <el-tag v-if="room.deposit" size="small" effect="plain">{{ room.deposit }}</el-tag>
              <el-tag v-if="room.orientation" size="small" effect="plain">{{ room.orientation }}</el-tag>
              <el-tag v-for="t in splitTags(room.tags)" :key="t" size="small" effect="plain">{{ t }}</el-tag>
            </div>
            <el-descriptions :column="2" border size="small">
              <el-descriptions-item label="面积">{{ room.area != null ? `${room.area}㎡` : '-' }}</el-descriptions-item>
              <el-descriptions-item label="租金">{{ room.rent != null ? formatRent(room.rent) : '-' }}</el-descriptions-item>
            </el-descriptions>
            <div v-if="roomImages(room).length" class="room-img-list">
              <el-image
                v-for="(url, i) in roomImages(room)"
                :key="i"
                :src="url"
                :preview-src-list="roomImages(room)"
                :initial-index="i"
                preview-teleported
                fit="cover"
                class="room-img"
              />
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <el-row :gutter="24">
      <!-- 左列：核心属性 + 调价历史 + 状态流水 -->
      <el-col :span="16">
        <div class="page-card">
          <div class="card-title">核心属性</div>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="户型">{{ house.layout || '-' }}</el-descriptions-item>
            <el-descriptions-item label="建筑面积">{{ house.area != null ? `${house.area}㎡` : '-' }}</el-descriptions-item>
            <el-descriptions-item label="朝向">{{ house.orientation || '-' }}</el-descriptions-item>
            <el-descriptions-item label="楼层">{{ house.floorInfo || house.floor_info || '-' }}</el-descriptions-item>
            <el-descriptions-item label="租金">
              <span class="price-text">{{ formatRent(house.rentPrice ?? house.rent_price) }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="押金">{{ house.deposit || '-' }}</el-descriptions-item>
            <el-descriptions-item label="租赁方式">{{ rentTypeTag ? rentTypeTag.text : '-' }}</el-descriptions-item>
            <el-descriptions-item label="装修">{{ house.decoration || '-' }}</el-descriptions-item>
            <el-descriptions-item label="户室 ID">{{ house.unitId ?? house.unit_id ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ house.createTime || house.create_time || '-' }}</el-descriptions-item>
            <el-descriptions-item label="更新时间">{{ house.updateTime || house.update_time || '-' }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="page-card">
          <div class="card-title">调价历史</div>
          <el-timeline v-if="priceLogs.length">
            <el-timeline-item
              v-for="log in priceLogs"
              :key="log.id"
              :timestamp="log.createTime || log.create_time || ''"
              placement="top"
              type="warning"
            >
              <span class="price-text">{{ formatRent(log.oldPrice ?? log.old_price) }}</span>
              <el-icon class="arrow-icon"><Right /></el-icon>
              <span class="price-text">{{ formatRent(log.newPrice ?? log.new_price) }}</span>
              <span class="log-meta">操作人：{{ log.createdBy || log.created_by || '-' }}</span>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="暂无调价记录" :image-size="60" />
        </div>

        <div class="page-card">
          <div class="card-title">状态流水</div>
          <el-timeline v-if="statusLogs.length">
            <el-timeline-item
              v-for="log in statusLogs"
              :key="log.id"
              :timestamp="log.createTime || log.create_time || ''"
              placement="top"
            >
              <el-tag size="small" effect="plain">{{ changeTypeText(log.changeType ?? log.change_type) }}</el-tag>
              <span class="log-range">{{ statusText(log.fromStatus ?? log.from_status) }} → {{ statusText(log.toStatus ?? log.to_status) }}</span>
              <span class="log-meta">操作人：{{ log.operator || '-' }}</span>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="暂无状态流水" :image-size="60" />
        </div>
      </el-col>

      <!-- 右列：位置卡 + 小区信息 + 维护经纪人 -->
      <el-col :span="8">
        <div class="page-card">
          <div class="card-title">位置</div>
          <div class="loc-name">{{ community.name || '-' }}</div>
          <div class="loc-addr">{{ community.address || '-' }}</div>
          <div class="loc-lnglat" v-if="community.lng != null && community.lat != null">
            经纬度：{{ community.lng }}, {{ community.lat }}
          </div>
          <!-- 真实地图接入位置：将此占位块替换为高德/腾讯地图静态图 <img> 或地图 JS API 容器 -->
          <div class="map-placeholder">
            <el-icon :size="22"><MapLocation /></el-icon>
            <span v-if="community.lng != null && community.lat != null">地图占位（{{ community.lng }}, {{ community.lat }}）</span>
            <span v-else>地图占位</span>
          </div>
        </div>

        <div class="page-card">
          <div class="card-title">小区信息</div>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="名称">{{ community.name || '-' }}</el-descriptions-item>
            <el-descriptions-item label="地址">{{ community.address || '-' }}</el-descriptions-item>
            <el-descriptions-item label="建成年代">{{ community.buildYear || community.build_year || '-' }}</el-descriptions-item>
            <el-descriptions-item label="参考均价">
              {{ (community.avgPrice ?? community.avg_price) != null ? `${Number(community.avgPrice ?? community.avg_price).toLocaleString('zh-CN')} 元/㎡` : '-' }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="page-card">
          <div class="card-title">维护经纪人</div>
          <template v-if="agent">
            <div class="agent-name">
              {{ agent.name || '-' }}
              <span class="agent-title">{{ agent.title || '' }}</span>
            </div>
            <div class="agent-row">门店：{{ agent.storeName || agent.store_name || '-' }}</div>
            <div class="agent-row">电话：{{ agent.phone || '-' }}</div>
            <div class="agent-row">
              信用分：
              <el-rate :model-value="Number(agent.score) || 0" disabled :max="5" />
            </div>
          </template>
          <el-empty v-else description="暂无维护人信息" :image-size="60" />
        </div>
      </el-col>
    </el-row>

    <!-- 编辑弹窗（复用列表页表单组件，保存后刷新详情） -->
    <rent-form v-model:visible="formVisible" :house="houseForEdit" @saved="load" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Back, Edit, Right, MapLocation } from '@element-plus/icons-vue'
import RentForm from './components/RentForm.vue'
import { getRentAdminDetail } from '../../api/index.js'
import { formatRent, houseStatusMap, rentTypeMap, houseChangeTypeMap } from '../../utils/format.js'

const route = useRoute()
const router = useRouter()
const id = route.params.id

const loading = ref(false)
const house = ref({})
const community = ref({})
const images = ref([])
const priceLogs = ref([])
const statusLogs = ref([])
const agent = ref(null)
const formVisible = ref(false)

const statusTag = computed(() => houseStatusMap[house.value.status] || { text: '未知', type: 'info' })
const rentTypeTag = computed(() => rentTypeMap[house.value.rentType ?? house.value.rent_type] || null)

// 按图片类型分组：1 室内 2 户型图 3 小区图
const imageGroups = computed(() => {
  const groups = [
    { type: 1, name: '室内图', list: [] },
    { type: 2, name: '户型图', list: [] },
    { type: 3, name: '小区图', list: [] }
  ]
  images.value.forEach((img) => {
    const t = Number(img.imgType ?? img.img_type ?? 1)
    const g = groups.find((x) => x.type === t) || groups[0]
    if (img.url) g.list.push(img.url)
  })
  return groups.filter((g) => g.list.length)
})

// 解析 rooms JSON
function parseRooms(v) {
  if (!v) return []
  try {
    const parsed = typeof v === 'string' ? JSON.parse(v) : v
    return Array.isArray(parsed) ? parsed : []
  } catch (e) {
    return []
  }
}

function roomImages(room) {
  return (room.images || []).map((img) => (typeof img === 'string' ? img : img.url)).filter(Boolean)
}

const rooms = computed(() => parseRooms(house.value.rooms))

// 传给编辑表单的对象：统一 camelCase（防御 snake_case 返回）
const houseForEdit = computed(() => {
  const h = house.value
  if (!h || !h.id) return null
  return {
    ...h,
    communityId: h.communityId ?? h.community_id,
    unitId: h.unitId ?? h.unit_id,
    rentPrice: h.rentPrice ?? h.rent_price,
    rentType: h.rentType ?? h.rent_type,
    floorInfo: h.floorInfo ?? h.floor_info
  }
})

function splitTags(tags) {
  return tags ? String(tags).split(',').filter(Boolean) : []
}

function changeTypeText(v) {
  return houseChangeTypeMap[v] || v || '变更'
}

function statusText(v) {
  if (v === null || v === undefined || v === '') return '-'
  const m = houseStatusMap[v]
  return m ? m.text : v
}

// GET /api/admin/house/rent/{id}：房源 + 小区 + 图片 + 调价历史 + 状态流水 + 维护经纪人（聚合结构做兜底解析）
async function load() {
  loading.value = true
  try {
    const data = (await getRentAdminDetail(id)) || {}
    house.value = data.house || data.houseInfo || data
    community.value = data.community || {}
    images.value = data.images || data.imageList || []
    priceLogs.value = data.priceLogs || data.priceLogList || data.price_logs || []
    statusLogs.value = data.statusLogs || data.statusLogList || data.status_logs || []
    agent.value = data.agent || data.agentInfo || null
  } finally {
    loading.value = false
  }
}

function goBack() {
  router.push('/house/rent')
}

onMounted(load)
</script>

<style lang="less" scoped>
.header-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;

  .title {
    font-size: 16px;
    font-weight: 600;
    color: var(--pj-text-title);
    margin-right: 8px;
  }

  .tag-item {
    margin-left: 4px;
  }
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--pj-text-title);
  margin-bottom: 16px;
}

.price-text {
  color: var(--pj-error);
  font-weight: 600;
}

.img-group {
  margin-bottom: 16px;

  &:last-child {
    margin-bottom: 0;
  }

  .group-name {
    font-size: 13px;
    color: var(--pj-text-aux);
    margin-bottom: 8px;
  }

  .img-list {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
  }

  .house-img {
    width: 160px;
    height: 110px;
    border-radius: var(--pj-radius);
    border: 1px solid var(--pj-border-color);
  }
}

.loc-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--pj-text-title);
}

.loc-addr {
  margin-top: 6px;
  color: var(--pj-text-body);
  font-size: 13px;
}

.loc-lnglat {
  margin-top: 6px;
  color: var(--pj-text-aux);
  font-size: 12px;
}

.map-placeholder {
  margin-top: 12px;
  height: 160px;
  border-radius: var(--pj-radius);
  border: 1px dashed var(--pj-border-color);
  background: var(--pj-bg-page);
  color: var(--pj-text-aux);
  font-size: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.agent-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--pj-text-title);

  .agent-title {
    margin-left: 8px;
    font-size: 12px;
    font-weight: 400;
    color: var(--pj-text-aux);
  }
}

.agent-row {
  margin-top: 8px;
  font-size: 13px;
  color: var(--pj-text-body);
  display: flex;
  align-items: center;
  gap: 6px;
}

.arrow-icon {
  vertical-align: middle;
  margin: 0 4px;
  color: var(--pj-text-aux);
}

.log-range {
  margin-left: 8px;
  color: var(--pj-text-body);
}

.log-meta {
  margin-left: 12px;
  font-size: 12px;
  color: var(--pj-text-aux);
}
.room-card {
  margin-bottom: 16px;
  :deep(.el-card__body) {
    padding: 16px;
  }
}

.room-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  font-weight: 600;
  color: var(--pj-text-title);
}

.room-title .room-price {
  color: var(--pj-error);
}

.room-tags {
  margin-bottom: 12px;
}

.room-tags .el-tag {
  margin-right: 6px;
  margin-bottom: 6px;
}

.room-img-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 12px;
}

.room-img {
  width: 120px;
  height: 90px;
  border-radius: var(--pj-radius);
  border: 1px solid var(--pj-border-color);
}

</style>
