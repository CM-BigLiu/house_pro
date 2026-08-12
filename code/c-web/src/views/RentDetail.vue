<template>
  <div class="container" v-loading="loading">
    <div class="breadcrumb">
      <router-link to="/">首页</router-link><span class="sep">/</span>
      <router-link to="/rent">租房</router-link><span class="sep">/</span>
      <span>{{ house.title || '房源详情' }}</span>
    </div>

    <div class="detail-main" v-if="house.id">
      <!-- 图片画廊 -->
      <div class="gallery">
        <div class="big">
          <img :src="currentImage" :alt="house.title" @error="onImgError" />
        </div>
        <div class="thumbs" v-if="images.length > 1">
          <img
            v-for="(img, i) in images"
            :key="i"
            :src="img"
            :class="{ on: i === imgIndex }"
            @click="imgIndex = i"
            @error="onImgError"
          />
        </div>
      </div>

      <!-- 右侧：价格 / 核心信息 / 操作 / 经纪人 -->
      <div class="detail-side">
        <h1>{{ house.title }}</h1>
        <div>
          <span v-if="house.rentType" class="tag rent-type">{{ house.rentType === 2 ? '合租' : '整租' }}</span>
          <span v-for="t in house.tags" :key="t" class="tag">{{ t }}</span>
        </div>
        <div class="price-box">
          <div class="total">{{ house.rentPrice ?? '-' }}<i>元/月</i></div>
          <div class="unit" v-if="house.deposit">押金：{{ house.deposit }}</div>
        </div>
        <ul class="core-list">
          <li><label>户型</label>{{ house.layout || '-' }}</li>
          <li><label>建筑面积</label>{{ house.area ? house.area + '㎡' : '-' }}</li>
          <li><label>朝向</label>{{ house.orientation || '-' }}</li>
          <li><label>楼层</label>{{ house.floorInfo || '-' }}</li>
          <li><label>装修</label>{{ house.decoration || '-' }}</li>
          <li><label>租赁方式</label>{{ house.rentType ? (house.rentType === 2 ? '合租' : '整租') : '-' }}</li>
        </ul>
        <div class="actions">
          <el-button type="primary" size="large" @click="apptVisible = true">预约看房</el-button>
          <el-button size="large" :type="favored ? 'warning' : 'default'" :loading="favLoading" @click="onFavorite">
            {{ favored ? '已收藏' : '收藏' }}
          </el-button>
          <span class="report" @click="reportVisible = true">举报</span>
        </div>
        <!-- 维护经纪人卡片 -->
        <div class="agent-card" v-if="agent">
          <div class="avatar">{{ agent.name ? agent.name.slice(0, 1) : '经' }}</div>
          <div class="a-info">
            <div class="a-name">
              {{ agent.name }}<span class="a-title" v-if="agent.title">{{ agent.title }}</span>
            </div>
            <div class="a-store" v-if="agent.storeName">{{ agent.storeName }}</div>
            <div class="a-score" v-if="agent.score != null">信用评分 {{ agent.score }} 分</div>
          </div>
          <div class="a-phone" v-if="agent.phone">{{ agent.phone }}</div>
        </div>
      </div>
    </div>

    <!-- 核心属性表格 -->
    <div class="section" v-if="house.id">
      <h2>房屋信息</h2>
      <table class="attr-table">
        <tbody>
          <tr><td class="k">房源标题</td><td colspan="3">{{ house.title }}</td></tr>
          <tr>
            <td class="k">户型</td><td>{{ house.layout || '-' }}</td>
            <td class="k">建筑面积</td><td>{{ house.area ? house.area + '㎡' : '-' }}</td>
          </tr>
          <tr>
            <td class="k">朝向</td><td>{{ house.orientation || '-' }}</td>
            <td class="k">楼层</td><td>{{ house.floorInfo || '-' }}</td>
          </tr>
          <tr>
            <td class="k">装修</td><td>{{ house.decoration || '-' }}</td>
            <td class="k">租赁方式</td><td>{{ house.rentType ? (house.rentType === 2 ? '合租' : '整租') : '-' }}</td>
          </tr>
          <tr>
            <td class="k">租金</td><td class="price-red">{{ house.rentPrice ? house.rentPrice + ' 元/月' : '-' }}</td>
            <td class="k">押金</td><td>{{ house.deposit || '-' }}</td>
          </tr>
          <tr>
            <td class="k">所在小区</td>
            <td>
              <a v-if="community" class="link-green" @click="goCommunity">{{ community.name }}</a>
              <span v-else>{{ house.communityName || '-' }}</span>
            </td>
            <td class="k">房源编号</td><td>{{ house.id }}</td>
          </tr>
          <tr>
            <td class="k">挂牌时间</td><td colspan="3">{{ house.createTime || '-' }}</td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 调价历史 -->
    <div class="section" v-if="priceLogs.length">
      <h2>调价历史</h2>
      <div class="timeline">
        <div class="tl-item" v-for="(log, i) in priceLogs" :key="i">
          <div class="tl-price">
            {{ log.oldPrice }}元/月 → {{ log.newPrice }}元/月
            <span :class="Number(log.newPrice) >= Number(log.oldPrice) ? 'up' : 'down'">
              {{ Number(log.newPrice) >= Number(log.oldPrice) ? '涨价' : '降价' }}
            </span>
          </div>
          <div class="tl-time">
            {{ log.time }}<template v-if="log.createdBy"> · 操作人：{{ log.createdBy }}</template>
          </div>
        </div>
      </div>
    </div>

    <!-- 小区信息 -->
    <div class="section" v-if="community">
      <h2>小区信息</h2>
      <div class="community-card">
        <div>
          <div class="c-name">{{ community.name }}</div>
          <div class="c-meta">
            <div v-if="community.address">地址：{{ community.address }}</div>
            <div v-if="community.buildYear">建成年代：{{ community.buildYear }}</div>
          </div>
          <el-button style="margin-top: 10px;" size="small" @click="goCommunity">查看小区详情</el-button>
        </div>
        <div class="c-price" v-if="community.avgPrice">
          <div class="num">{{ community.avgPrice }}</div>
          <div class="lab">参考均价（元/平）</div>
        </div>
      </div>
    </div>

    <!-- 同小区在租 -->
    <div class="section" v-if="related.length">
      <h2>同小区在租</h2>
      <div class="rel-grid">
        <div class="rel-card" v-for="r in related" :key="r.id" @click="goHouse(r.id)">
          <img :src="r.cover || PLACEHOLDER_IMG" :alt="r.title" @error="onImgError" />
          <div class="r-info">
            <div class="r-title">{{ r.title }}</div>
            <div class="r-meta">{{ r.layout }}<template v-if="r.area"> · {{ r.area }}㎡</template></div>
            <div class="r-price">{{ r.rentPrice ?? '-' }}元/月</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 预约看房弹窗（houseType=2 出租） -->
    <AppointmentDialog v-model:visible="apptVisible" :house-type="2" :house-id="house.id || 0" :house-title="house.title" />

    <!-- 举报入口（占位） -->
    <el-dialog v-model="reportVisible" title="举报房源" width="440px">
      <p style="line-height: 2;">如发现该房源存在信息虚假、价格不实、图片失真、房源已租等问题，欢迎举报。</p>
      <p style="line-height: 2; color: var(--text-sub);">客服热线：400-000-0000（占位）<br />举报邮箱：report@housepro.demo（占位）</p>
      <p style="color: var(--text-light); font-size: 12px;">在线举报功能即将上线，敬请期待。</p>
      <template #footer>
        <el-button type="primary" @click="reportVisible = false">我知道了</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getRentDetail, toggleFavorite } from '@/api'
import { isLogin } from '@/store'
import { normalizeDetail, onImgError, PLACEHOLDER_IMG } from '@/utils'
import AppointmentDialog from '@/components/AppointmentDialog.vue'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const house = ref({})
const community = ref(null)
const images = ref([])
const priceLogs = ref([])
const agent = ref(null)
const related = ref([])
const imgIndex = ref(0)
const apptVisible = ref(false)
const reportVisible = ref(false)
const favored = ref(false)
const favLoading = ref(false)

const currentImage = computed(() => images.value[imgIndex.value] || PLACEHOLDER_IMG)

async function fetchDetail() {
  if (!route.params.id) return
  loading.value = true
  imgIndex.value = 0
  try {
    const data = await getRentDetail(route.params.id)
    const d = normalizeDetail(data, 'rent')
    house.value = d.house
    community.value = d.community
    images.value = d.images
    priceLogs.value = d.priceLogs
    agent.value = d.agent
    related.value = d.related
    // 是否已收藏：详情接口可能返回该标记，做防御性读取；未返回则默认未收藏
    favored.value = !!(data && (data.favored || data.isFavorite || data.favorite))
  } finally {
    loading.value = false
  }
}

async function onFavorite() {
  if (!isLogin.value) {
    ElMessage.warning('请先登录后再收藏')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  favLoading.value = true
  try {
    // 收藏/取消收藏为切换接口（houseType=2 出租）；返回体可能包含最新状态，做防御处理
    const res = await toggleFavorite(2, house.value.id)
    if (res && typeof res === 'object' && ('favored' in res || 'favorite' in res || 'isFavorite' in res)) {
      favored.value = !!(res.favored ?? res.favorite ?? res.isFavorite)
    } else {
      favored.value = !favored.value
    }
    ElMessage.success(favored.value ? '收藏成功' : '已取消收藏')
  } finally {
    favLoading.value = false
  }
}

function goHouse(id) { router.push(`/rent/${id}`) }
function goCommunity() { if (community.value) router.push(`/community/${community.value.id}`) }

// 同小区推荐点击后路由参数变化，需重新加载详情
watch(() => route.params.id, fetchDetail, { immediate: true })
</script>
