<template>
  <div class="page-wrap">
    <div class="page-card">
      <div class="table-toolbar">
        <div class="filters">
          <el-select v-model="query.targetType" placeholder="对象类型" clearable style="width: 140px" @change="onSearch">
            <el-option label="经纪人" :value="1" />
            <el-option label="房源" :value="2" />
          </el-select>
          <el-button type="primary" @click="onSearch">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="onReset">重置</el-button>
        </div>
      </div>

      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="评价对象" width="160">
          <template #default="{ row }">
            <el-tag :type="targetOf(row).type" size="small" class="type-tag">{{ targetOf(row).text }}</el-tag>
            #{{ row.targetId ?? row.target_id }}
          </template>
        </el-table-column>
        <el-table-column label="评价用户" width="130">
          <template #default="{ row }">
            {{ row.userNickname || row.nickname || row.userPhone || row.user_phone || row.userId || row.user_id }}
          </template>
        </el-table-column>
        <el-table-column label="星级" width="150">
          <template #default="{ row }">
            <el-rate :model-value="Number(row.star) || 0" disabled />
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容" min-width="240" show-overflow-tooltip>
          <template #default="{ row }">{{ row.content || '-' }}</template>
        </el-table-column>
        <el-table-column label="评价时间" width="160">
          <template #default="{ row }">{{ row.createTime || row.create_time || '-' }}</template>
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
import { Search } from '@element-plus/icons-vue'
import { getReviewList } from '../../api/index.js'
import { reviewTargetMap, unwrapPage } from '../../utils/format.js'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10, targetType: '' })

function targetOf(row) {
  return reviewTargetMap[row.targetType ?? row.target_type] || { text: '对象', type: 'info' }
}

async function load() {
  loading.value = true
  try {
    const params = { page: query.page, size: query.size }
    if (query.targetType !== '' && query.targetType !== null && query.targetType !== undefined) {
      params.targetType = query.targetType
    }
    const data = await getReviewList(params)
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
  query.targetType = ''
  query.page = 1
  load()
}

onMounted(load)
</script>

<style lang="less" scoped>
.type-tag {
  margin-right: 4px;
}
</style>
