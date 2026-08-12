<template>
  <div class="page-wrap">
    <div class="page-card">
      <div class="table-toolbar">
        <div class="filters">
          <el-select v-model="query.status" placeholder="跟进状态" clearable style="width: 140px" @change="onSearch">
            <el-option v-for="(v, k) in entrustStatusMap" :key="k" :label="v.text" :value="Number(k)" />
          </el-select>
          <el-button type="primary" @click="onSearch">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="onReset">重置</el-button>
        </div>
      </div>

      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="委托类型" width="100">
          <template #default="{ row }">
            <el-tag :type="typeOf(row).type" size="small">{{ typeOf(row).text }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="小区" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ row.communityName || row.community_name || '-' }}</template>
        </el-table-column>
        <el-table-column prop="layout" label="户型" width="100">
          <template #default="{ row }">{{ row.layout || '-' }}</template>
        </el-table-column>
        <el-table-column label="面积" width="100">
          <template #default="{ row }">{{ row.area != null ? `${row.area}㎡` : '-' }}</template>
        </el-table-column>
        <el-table-column label="期望价格" width="130">
          <template #default="{ row }">
            <!-- 卖房按万元展示，出租按元/月展示 -->
            <span v-if="(row.entrustType ?? row.entrust_type) === 1">{{ formatWan(row.expectPrice ?? row.expect_price) }}</span>
            <span v-else>{{ formatRent(row.expectPrice ?? row.expect_price) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="联系电话" width="130">
          <template #default="{ row }">{{ row.contactPhone || row.contact_phone || '-' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusOf(row).type" size="small">{{ statusOf(row).text }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="160">
          <template #default="{ row }">{{ row.createTime || row.create_time || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="110" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openFollow(row)">更新跟进</el-button>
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

    <!-- 跟进状态更新弹窗 -->
    <el-dialog v-model="followVisible" title="更新跟进状态" width="420px" :close-on-click-modal="false">
      <div class="follow-target" v-if="currentRow">
        委托单 #{{ currentRow.id }} · {{ typeOf(currentRow).text }} · {{ currentRow.communityName || currentRow.community_name || '-' }}
      </div>
      <el-radio-group v-model="followStatus">
        <el-radio v-for="(v, k) in entrustStatusMap" :key="k" :value="Number(k)">{{ v.text }}</el-radio>
      </el-radio-group>
      <template #footer>
        <el-button @click="followVisible = false">取 消</el-button>
        <el-button type="primary" :loading="followSaving" @click="saveFollow">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { getEntrustList, followEntrust } from '../../api/index.js'
import { entrustStatusMap, entrustTypeMap, formatWan, formatRent, unwrapPage } from '../../utils/format.js'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10, status: '' })

const followVisible = ref(false)
const followSaving = ref(false)
const currentRow = ref(null)
const followStatus = ref(0)

function statusOf(row) {
  return entrustStatusMap[row.status] || { text: `状态${row.status}`, type: 'info' }
}

function typeOf(row) {
  return entrustTypeMap[row.entrustType ?? row.entrust_type] || { text: '委托', type: 'info' }
}

async function load() {
  loading.value = true
  try {
    const params = { page: query.page, size: query.size }
    if (query.status !== '' && query.status !== null && query.status !== undefined) params.status = query.status
    const data = await getEntrustList(params)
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
  query.page = 1
  load()
}

function openFollow(row) {
  currentRow.value = row
  followStatus.value = row.status ?? 0
  followVisible.value = true
}

// PUT /api/admin/entrust/{id}/follow {status}
async function saveFollow() {
  followSaving.value = true
  try {
    await followEntrust(currentRow.value.id, followStatus.value)
    ElMessage.success('跟进状态已更新')
    followVisible.value = false
    load()
  } finally {
    followSaving.value = false
  }
}

onMounted(load)
</script>

<style lang="less" scoped>
.follow-target {
  margin-bottom: 16px;
  color: var(--pj-text-body);
}
</style>
