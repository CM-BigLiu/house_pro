<template>
  <div class="page-wrap">
    <!-- 统计卡片 -->
    <div class="stat-row" v-loading="loading">
      <div v-for="c in cards" :key="c.key" class="stat-card">
        <div class="stat-icon" :style="{ color: c.color, background: c.bg }">
          <el-icon :size="22"><component :is="c.icon" /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ overview[c.key] ?? '-' }}</div>
          <div class="stat-label">{{ c.label }}</div>
        </div>
      </div>
    </div>

    <!-- 快捷入口 -->
    <div class="page-card">
      <div class="card-title">快捷入口</div>
      <div class="quick-links">
        <el-button type="primary" plain @click="go('/house/sell')">
          <el-icon><House /></el-icon>出售房源管理
        </el-button>
        <el-button type="primary" plain @click="go('/house/rent')">
          <el-icon><OfficeBuilding /></el-icon>出租房源管理
        </el-button>
        <el-button type="primary" plain @click="go('/appointment')">
          <el-icon><Calendar /></el-icon>处理预约
        </el-button>
        <el-button type="primary" plain @click="go('/entrust')">
          <el-icon><Document /></el-icon>跟进委托
        </el-button>
        <el-button type="primary" plain @click="go('/survey')">
          <el-icon><Camera /></el-icon>实勘审核
        </el-button>
      </div>
    </div>

    <!-- 当前账号 -->
    <div class="page-card">
      <div class="card-title">当前账号</div>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="用户名">{{ adminInfo.username || '-' }}</el-descriptions-item>
        <el-descriptions-item label="角色">
          <el-tag size="small" :type="isAdminRole ? 'danger' : 'primary'">
            {{ isAdminRole ? '管理员' : '经纪人' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="关联经纪人 ID">{{ adminInfo.agentId ?? '-' }}</el-descriptions-item>
      </el-descriptions>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  House,
  OfficeBuilding,
  Calendar,
  Document,
  MapLocation,
  Camera
} from '@element-plus/icons-vue'
import { getOverview } from '../../api/index.js'
import { getAdminInfo, isAdmin } from '../../utils/auth.js'

const router = useRouter()
const loading = ref(false)
const overview = ref({})

const adminInfo = getAdminInfo()
const isAdminRole = isAdmin()

// 统计卡配置：对应 GET /api/admin/stats/overview 返回字段
const cards = [
  { key: 'sellCount', label: '出售房源数', icon: House, color: 'var(--pj-primary)', bg: 'var(--pj-primary-light)' },
  { key: 'rentCount', label: '出租房源数', icon: OfficeBuilding, color: 'var(--pj-success)', bg: '#eafaf0' },
  { key: 'appointmentToday', label: '今日预约', icon: Calendar, color: 'var(--pj-warning)', bg: '#fff6e6' },
  { key: 'entrustPending', label: '待跟进委托', icon: Document, color: 'var(--pj-error)', bg: '#fff1ee' },
  { key: 'communityCount', label: '小区数', icon: MapLocation, color: 'var(--pj-info)', bg: '#e8f4ff' }
]

function go(path) {
  router.push(path)
}

onMounted(async () => {
  loading.value = true
  try {
    overview.value = (await getOverview()) || {}
  } finally {
    loading.value = false
  }
})
</script>

<style lang="less" scoped>
.stat-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 24px;
  margin-bottom: 24px;
}

.stat-card {
  background: var(--pj-bg-card);
  border: 1px solid var(--pj-border-color);
  border-radius: var(--pj-radius);
  padding: var(--pj-card-padding);
  display: flex;
  align-items: center;
  gap: 16px;

  .stat-icon {
    width: 48px;
    height: 48px;
    border-radius: var(--pj-radius);
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }

  .stat-value {
    font-size: 26px;
    font-weight: 600;
    color: var(--pj-text-title);
    line-height: 1.2;
  }

  .stat-label {
    margin-top: 4px;
    font-size: 13px;
    color: var(--pj-text-aux);
  }
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--pj-text-title);
  margin-bottom: 16px;
}

.quick-links {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;

  .el-button {
    margin-left: 0;
  }
}
</style>
