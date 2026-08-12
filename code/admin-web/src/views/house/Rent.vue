<template>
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
        <el-button type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon>新增房源
        </el-button>
      </div>

      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column label="小区" width="130" show-overflow-tooltip>
          <template #default="{ row }">{{ row.communityName || row.community_name || row.communityId }}</template>
        </el-table-column>
        <el-table-column prop="layout" label="户型" width="90" />
        <el-table-column label="面积" width="90">
          <template #default="{ row }">{{ row.area }}㎡</template>
        </el-table-column>
        <el-table-column prop="orientation" label="朝向" width="80" />
        <el-table-column label="楼层" width="110" show-overflow-tooltip>
          <template #default="{ row }">{{ row.floorInfo || row.floor_info || '-' }}</template>
        </el-table-column>
        <el-table-column label="租金" width="120">
          <template #default="{ row }">
            <span class="price-text">{{ formatRent(row.rentPrice ?? row.rent_price) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="deposit" label="押金" width="100" />
        <el-table-column label="租赁方式" width="90">
          <template #default="{ row }">
            <el-tag v-if="rentTypeOf(row)" :type="rentTypeOf(row).type" size="small">{{ rentTypeOf(row).text }}</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="decoration" label="装修" width="80" />
        <el-table-column label="标签" min-width="150">
          <template #default="{ row }">
            <el-tag v-for="t in splitTags(row.tags)" :key="t" size="small" effect="plain" class="tag-item">{{ t }}</el-tag>
            <span v-if="!splitTags(row.tags).length">-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusOf(row).type" size="small">{{ statusOf(row).text }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="160">
          <template #default="{ row }">{{ row.createTime || row.create_time || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="goDetail(row)">详情</el-button>
            <el-button type="primary" link size="small" @click="openEdit(row)">编辑</el-button>
            <el-button type="primary" link size="small" @click="openPrice(row)">调价</el-button>
            <el-dropdown trigger="click" @command="(s) => changeStatus(row, s)">
              <el-button type="warning" link size="small">
                状态<el-icon><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item v-for="opt in statusOptions(row)" :key="opt.value" :command="opt.value">
                    {{ opt.label }}
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-button type="danger" link size="small" @click="onDelete(row)">删除</el-button>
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

    <!-- 新增 / 编辑弹窗 -->
    <rent-form v-model:visible="formVisible" :house="editing" @saved="onSaved" />

    <!-- 调价弹窗（写 house_price_log） -->
    <el-dialog v-model="priceVisible" title="调整租金" width="420px" :close-on-click-modal="false">
      <div class="price-current">
        当前租金：<b>{{ formatRent(currentRow ? (currentRow.rentPrice ?? currentRow.rent_price) : null) }}</b>
      </div>
      <el-input-number v-model="newPrice" :min="0" :step="100" controls-position="right" style="width: 100%" />
      <div class="form-tip" v-if="newPrice != null">调整后 {{ formatRent(newPrice) }}，提交后写入调价历史。</div>
      <template #footer>
        <el-button @click="priceVisible = false">取 消</el-button>
        <el-button type="primary" :loading="priceSaving" @click="savePrice">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus, ArrowDown } from '@element-plus/icons-vue'
import RentForm from './components/RentForm.vue'
import {
  getRentList,
  deleteRent,
  updateRentStatus,
  updateRentPrice
} from '../../api/index.js'
import { formatRent, rentStatusMap, rentTypeMap, unwrapPage } from '../../utils/format.js'

const router = useRouter()

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10, status: '', keyword: '' })

function goDetail(row) {
  router.push(`/house/rent/${row.id}`)
}

const formVisible = ref(false)
const editing = ref(null)

const priceVisible = ref(false)
const priceSaving = ref(false)
const currentRow = ref(null)
const newPrice = ref(undefined)

function splitTags(tags) {
  return tags ? String(tags).split(',').filter(Boolean) : []
}

function statusOf(row) {
  return rentStatusMap[row.status] || { text: `状态${row.status}`, type: 'info' }
}

function rentTypeOf(row) {
  return rentTypeMap[row.rentType ?? row.rent_type] || null
}

async function load() {
  loading.value = true
  try {
    const params = { page: query.page, size: query.size }
    if (query.status !== '' && query.status !== null && query.status !== undefined) params.status = query.status
    if (query.keyword) params.keyword = query.keyword
    const data = await getRentList(params)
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

function openCreate() {
  // 填报为独立页面；弹窗仅用于编辑
  router.push('/house/rent/fill')
}

function openEdit(row) {
  editing.value = row
  formVisible.value = true
}

function onSaved() {
  load()
}

// 状态流转：0 下架 1 在租 2 已交定金 3 已出租，后端写状态流水
const allStatusOptions = [
  { value: 1, label: '标记在租' },
  { value: 0, label: '下架' },
  { value: 2, label: '已交定金' },
  { value: 3, label: '已出租' }
]

function statusOptions(row) {
  return allStatusOptions.filter((o) => o.value !== row.status)
}

async function changeStatus(row, target) {
  const label = allStatusOptions.find((o) => o.value === target).label
  try {
    await ElMessageBox.confirm(
      `确认将房源「${row.title}」状态改为「${label}」？将记录状态变更流水。`,
      '提示',
      { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }
  await updateRentStatus(row.id, target)
  ElMessage.success('操作成功')
  load()
}

function openPrice(row) {
  currentRow.value = row
  newPrice.value = undefined
  priceVisible.value = true
}

async function savePrice() {
  if (newPrice.value === null || newPrice.value === undefined) {
    ElMessage.warning('请输入新的租金')
    return
  }
  priceSaving.value = true
  try {
    await updateRentPrice(currentRow.value.id, newPrice.value)
    ElMessage.success('调价成功')
    priceVisible.value = false
    load()
  } finally {
    priceSaving.value = false
  }
}

async function onDelete(row) {
  try {
    await ElMessageBox.confirm(`确认删除房源「${row.title}」？该操作不可恢复。`, '警告', {
      type: 'error',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  await deleteRent(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>

<style lang="less" scoped>
.price-text {
  color: var(--pj-error);
  font-weight: 600;
}

.tag-item {
  margin-right: 4px;
}

.price-current {
  margin-bottom: 12px;
  color: var(--pj-text-body);
}
</style>
