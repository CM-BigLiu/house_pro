from pathlib import Path
base = Path(r'D:\\04-profile\\test\\house_pro\\code\\admin-web\\src\\views\\house')

sell_pool = """<template>
  <div class="page-wrap">
    <div class="page-card">
      <div class="table-toolbar">
        <div class="filters">
          <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px" @change="onSearch">
            <el-option label="在售" :value="1" />
            <el-option label="已下架" :value="0" />
            <el-option label="已交定金" :value="2" />
            <el-option label="已出售" :value="3" />
          </el-select>
          <el-input
            v-model="query.keyword"
            placeholder="标题 / 小区关键词"
            clearable
            style="width: 220px"
            @keyup.enter="onSearch"
            @clear="onSearch"
          />
          <el-button type="primary" @click="onSearch">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="onReset">重置</el-button>
        </div>
      </div>

      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="标题" min-width="260" show-overflow-tooltip>
          <template #default="{ row }">
            <span>{{ row.title }}</span>
            <el-tag :type="statusOf(row).type" size="small" style="margin-left: 8px">{{ statusOf(row).text }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="小区" width="130" show-overflow-tooltip>
          <template #default="{ row }">{{ row.communityName || row.community_name || row.communityId }}</template>
        </el-table-column>
        <el-table-column prop="layout" label="户型" width="90" />
        <el-table-column label="面积" width="90">
          <template #default="{ row }">{{ row.area }}㎡</template>
        </el-table-column>
        <el-table-column label="总价" width="110">
          <template #default="{ row }">
            <span class="price-text">{{ formatWan(row.totalPrice ?? row.total_price) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="经纪人" width="110">
          <template #default="{ row }">{{ row.agentName || row.agent_name || row.agentId || '-' }}</template>
        </el-table-column>
        <el-table-column label="创建时间" width="160">
          <template #default="{ row }">{{ row.createTime || row.create_time || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="goDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          v-model:current-page="query.page"
          v-model:page-size="query.size"
          :page-sizes="[10, 20, 50]"
          @size-change="load"
          @current-change="load"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { getSellPool } from '../../api/index.js'
import { formatWan, houseStatusMap, unwrapPage } from '../../utils/format.js'

const router = useRouter()

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10, status: '', keyword: '' })

function statusOf(row) {
  return houseStatusMap[row.status] || { text: `状态${row.status}`, type: 'info' }
}

function goDetail(row) {
  router.push(`/house/sell/${row.id}`)
}

async function load() {
  loading.value = true
  try {
    const params = { page: query.page, size: query.size }
    if (query.status !== '' && query.status !== null && query.status !== undefined) params.status = query.status
    if (query.keyword) params.keyword = query.keyword
    const data = await getSellPool(params)
    const page = unwrapPage(data)
    list.value = page.list
    total.value = page.total
  } finally {
    loading.value = false
  }
}

function onSearch() {
  query.page = 1
  load()
}

function onReset() {
  query.status = ''
  query.keyword = ''
  query.page = 1
  load()
}

onMounted(load)
</script>

<style lang="less" scoped>
.price-text {
  color: var(--pj-error);
  font-weight: 600;
}
</style>
"""

rent_pool = """<template>
  <div class="page-wrap">
    <div class="page-card">
      <div class="table-toolbar">
        <div class="filters">
          <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px" @change="onSearch">
            <el-option label="在租" :value="1" />
            <el-option label="已下架" :value="0" />
            <el-option label="已交定金" :value="2" />
            <el-option label="已出租" :value="3" />
          </el-select>
          <el-input
            v-model="query.keyword"
            placeholder="标题 / 小区关键词"
            clearable
            style="width: 220px"
            @keyup.enter="onSearch"
            @clear="onSearch"
          />
          <el-button type="primary" @click="onSearch">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="onReset">重置</el-button>
        </div>
      </div>

      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="标题" min-width="260" show-overflow-tooltip>
          <template #default="{ row }">
            <span>{{ row.title }}</span>
            <el-tag :type="statusOf(row).type" size="small" style="margin-left: 8px">{{ statusOf(row).text }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="小区" width="130" show-overflow-tooltip>
          <template #default="{ row }">{{ row.communityName || row.community_name || row.communityId }}</template>
        </el-table-column>
        <el-table-column prop="layout" label="户型" width="90" />
        <el-table-column label="面积" width="90">
          <template #default="{ row }">{{ row.area }}㎡</template>
        </el-table-column>
        <el-table-column label="租金" width="120">
          <template #default="{ row }">
            <span class="price-text">{{ formatRent(row.rentPrice ?? row.rent_price) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="租赁方式" width="90">
          <template #default="{ row }">
            <el-tag v-if="rentTypeOf(row)" :type="rentTypeOf(row).type" size="small">{{ rentTypeOf(row).text }}</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="经纪人" width="110">
          <template #default="{ row }">{{ row.agentName || row.agent_name || row.agentId || '-' }}</template>
        </el-table-column>
        <el-table-column label="创建时间" width="160">
          <template #default="{ row }">{{ row.createTime || row.create_time || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="goDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          v-model:current-page="query.page"
          v-model:page-size="query.size"
          :page-sizes="[10, 20, 50]"
          @size-change="load"
          @current-change="load"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { getRentPool } from '../../api/index.js'
import { formatRent, rentStatusMap, rentTypeMap, unwrapPage } from '../../utils/format.js'

const router = useRouter()

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10, status: '', keyword: '' })

function statusOf(row) {
  return rentStatusMap[row.status] || { text: `状态${row.status}`, type: 'info' }
}

function rentTypeOf(row) {
  return rentTypeMap[row.rentType ?? row.rent_type] || null
}

function goDetail(row) {
  router.push(`/house/rent/${row.id}`)
}

async function load() {
  loading.value = true
  try {
    const params = { page: query.page, size: query.size }
    if (query.status !== '' && query.status !== null && query.status !== undefined) params.status = query.status
    if (query.keyword) params.keyword = query.keyword
    const data = await getRentPool(params)
    const page = unwrapPage(data)
    list.value = page.list
    total.value = page.total
  } finally {
    loading.value = false
  }
}

function onSearch() {
  query.page = 1
  load()
}

function onReset() {
  query.status = ''
  query.keyword = ''
  query.page = 1
  load()
}

onMounted(load)
</script>

<style lang="less" scoped>
.price-text {
  color: var(--pj-error);
  font-weight: 600;
}
</style>
"""

(base / 'SellPool.vue').write_text(sell_pool, encoding='utf-8')
(base / 'RentPool.vue').write_text(rent_pool, encoding='utf-8')
print('rewrote SellPool.vue and RentPool.vue')
