<template>
  <div class="container user-page">
    <!-- 左侧菜单 -->
    <aside class="user-side">
      <div class="u-info">
        <div class="u-avatar">{{ avatarText }}</div>
        <div class="u-nick">{{ nickname }}</div>
        <div class="u-phone" v-if="store.user && store.user.phone">{{ store.user.phone }}</div>
      </div>
      <div class="u-menu">
        <div :class="{ on: tab === 'fav' }" @click="switchTab('fav')">我的收藏</div>
        <div :class="{ on: tab === 'appt' }" @click="switchTab('appt')">我的预约</div>
        <div :class="{ on: tab === 'entrust' }" @click="switchTab('entrust')">我要卖房 / 出租</div>
      </div>
    </aside>

    <main class="user-main">
      <!-- 我的收藏 -->
      <div v-show="tab === 'fav'" v-loading="favLoading">
        <div class="um-head">我的收藏（{{ favorites.length }}）</div>
        <div class="fav-item" v-for="f in favorites" :key="f.key">
          <HouseCard :house="f.house" :type="f.houseType === 2 ? 'rent' : 'sell'" />
          <el-button class="fav-cancel" size="small" @click.stop="onUnfav(f)">取消收藏</el-button>
        </div>
        <div v-if="!favLoading && !favorites.length" class="empty">
          还没有收藏房源，<router-link to="/sell" class="link-green">去看看二手房</router-link>
        </div>
      </div>

      <!-- 我的预约 -->
      <div v-show="tab === 'appt'" v-loading="apptLoading">
        <div class="um-head">我的预约（{{ appointments.length }}）</div>
        <div v-if="appointments.length">
          <div class="appt-item" v-for="a in appointments" :key="a.id">
            <div class="appt-main">
              <div class="appt-title" @click="goHouse(a)">{{ a.title }}</div>
              <div class="appt-meta">
                看房时间：{{ a.appointTime || '待定' }}
                <template v-if="a.agentName"> · 经纪人：{{ a.agentName }}</template>
              </div>
              <div class="appt-remark" v-if="a.remark">备注：{{ a.remark }}</div>
            </div>
            <div class="appt-side">
              <el-tag :type="apptStatusType(a.status)" disable-transitions>{{ apptStatusText(a.status) }}</el-tag>
              <el-button v-if="Number(a.status) === 0 || Number(a.status) === 1" size="small" @click="onCancelAppt(a)">取消预约</el-button>
            </div>
          </div>
        </div>
        <div v-if="!apptLoading && !appointments.length" class="empty">暂无预约记录</div>
      </div>

      <!-- 我要卖房 / 我要出租（委托表单） -->
      <div v-show="tab === 'entrust'">
        <div class="um-head">我要卖房 / 我要出租</div>
        <el-form
          ref="entrustFormRef"
          :model="entrustForm"
          :rules="entrustRules"
          label-width="90px"
          style="max-width: 560px; margin-top: 16px;"
        >
          <el-form-item label="委托类型">
            <el-radio-group v-model="entrustForm.entrustType">
              <el-radio :value="1">我要卖房</el-radio>
              <el-radio :value="2">我要出租</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="小区名称" prop="communityName">
            <el-input v-model="entrustForm.communityName" placeholder="如：阳光花园" maxlength="50" />
          </el-form-item>
          <el-form-item label="户型" prop="layout">
            <el-input v-model="entrustForm.layout" placeholder="如：3室2厅" maxlength="20" />
          </el-form-item>
          <el-form-item label="面积" prop="area">
            <el-input v-model.number="entrustForm.area" type="number" placeholder="建筑面积">
              <template #append>㎡</template>
            </el-input>
          </el-form-item>
          <el-form-item label="期望价格" prop="expectPrice">
            <el-input v-model.number="entrustForm.expectPrice" type="number" placeholder="期望价格">
              <template #append>{{ entrustForm.entrustType === 1 ? '万元' : '元/月' }}</template>
            </el-input>
          </el-form-item>
          <el-form-item label="联系电话" prop="contactPhone">
            <el-input v-model="entrustForm.contactPhone" maxlength="11" placeholder="方便经纪人联系您的手机号" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="entrustSubmitting" @click="submitEntrust">提交委托</el-button>
            <span class="form-tip">提交后将有专属经纪人与您联系</span>
          </el-form-item>
        </el-form>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import HouseCard from '@/components/HouseCard.vue'
import { getMyFavorites, toggleFavorite, getMyAppointments, cancelAppointment, createEntrust } from '@/api'
import { store } from '@/store'
import { pick, normalizeHouse, apptStatusText, apptStatusType } from '@/utils'

const route = useRoute()
const router = useRouter()

const tab = ref('fav')
const nickname = computed(() => (store.user && (store.user.nickname || store.user.phone)) || '代老大的房产用户')
const avatarText = computed(() => nickname.value.slice(0, 1))

// —— 我的收藏 ——
const favorites = ref([])
const favLoading = ref(false)

function normalizeFavorite(f) {
  const houseType = Number(pick(f, 'house_type', 'houseType')) || 1
  const houseId = pick(f, 'house_id', 'houseId')
  // 房源摘要可能嵌套在 house 字段，也可能平铺
  const house = normalizeHouse(f.house || f, houseType === 2 ? 'rent' : 'sell')
  if (!house.id) house.id = houseId
  if (!house.title) house.title = `房源 #${houseId}`
  return { key: f.id ?? `${houseType}-${houseId}`, houseType, houseId, house }
}

async function fetchFavorites() {
  favLoading.value = true
  try {
    const data = await getMyFavorites()
    const arr = Array.isArray(data) ? data : (data && data.list) || []
    favorites.value = arr.map(normalizeFavorite)
  } finally {
    favLoading.value = false
  }
}

async function onUnfav(f) {
  await toggleFavorite(f.houseType, f.houseId) // 切换接口：已收藏状态下再调即取消
  ElMessage.success('已取消收藏')
  fetchFavorites()
}

// —— 我的预约 ——
const appointments = ref([])
const apptLoading = ref(false)

function normalizeAppointment(a) {
  const houseType = Number(pick(a, 'house_type', 'houseType')) || 1
  const houseId = pick(a, 'house_id', 'houseId')
  const summary = a.house || a
  return {
    id: a.id,
    houseType,
    houseId,
    appointTime: pick(a, 'appoint_time', 'appointTime') || '',
    status: a.status,
    remark: a.remark || '',
    agentName: pick(a, 'agent_name', 'agentName') || (a.agent && a.agent.name) || '',
    title: summary.title || `房源 #${houseId}`
  }
}

async function fetchAppointments() {
  apptLoading.value = true
  try {
    const data = await getMyAppointments()
    const arr = Array.isArray(data) ? data : (data && data.list) || []
    appointments.value = arr.map(normalizeAppointment)
  } finally {
    apptLoading.value = false
  }
}

async function onCancelAppt(a) {
  try {
    await ElMessageBox.confirm('确定取消该看房预约吗？', '取消预约', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '再想想'
    })
  } catch {
    return // 用户点了「再想想」
  }
  await cancelAppointment(a.id)
  ElMessage.success('已取消预约')
  fetchAppointments()
}

function goHouse(a) {
  router.push(`/${a.houseType === 2 ? 'rent' : 'sell'}/${a.houseId}`)
}

// —— 委托表单 ——
const entrustFormRef = ref()
const entrustSubmitting = ref(false)
const entrustForm = reactive({
  entrustType: 1, // 1 卖房 2 出租（约定 entrust.entrust_type）
  communityName: '',
  layout: '',
  area: null,
  expectPrice: null,
  contactPhone: (store.user && store.user.phone) || ''
})
const entrustRules = {
  communityName: [{ required: true, message: '请输入小区名称', trigger: 'blur' }],
  layout: [{ required: true, message: '请输入户型', trigger: 'blur' }],
  area: [{ required: true, message: '请输入面积', trigger: 'blur' }],
  expectPrice: [{ required: true, message: '请输入期望价格', trigger: 'blur' }],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1\d{10}$/, message: '请输入正确的 11 位手机号', trigger: 'blur' }
  ]
}

async function submitEntrust() {
  try { await entrustFormRef.value.validate() } catch { return }
  entrustSubmitting.value = true
  try {
    await createEntrust({
      entrustType: entrustForm.entrustType,
      communityName: entrustForm.communityName,
      layout: entrustForm.layout,
      area: entrustForm.area,
      // 卖房期望价格单位为万元，接口金额单位为元，提交前换算；出租为元/月直填
      expectPrice: entrustForm.entrustType === 1 ? Math.round(Number(entrustForm.expectPrice) * 10000) : entrustForm.expectPrice,
      contactPhone: entrustForm.contactPhone
    })
    ElMessage.success('委托提交成功，经纪人将尽快与您联系')
    entrustFormRef.value.resetFields()
  } finally {
    entrustSubmitting.value = false
  }
}

function switchTab(t) {
  tab.value = t
  if (t === 'fav') fetchFavorites()
  if (t === 'appt') fetchAppointments()
}

onMounted(() => {
  const q = route.query.tab
  if (q === 'appt' || q === 'entrust' || q === 'fav') tab.value = q
  switchTab(tab.value)
})
</script>
