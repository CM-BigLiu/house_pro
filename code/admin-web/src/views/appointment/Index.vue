<template>
  <div class="page-wrap">
    <div class="page-card">
      <div class="table-toolbar">
        <div class="filters">
          <el-select v-model="query.status" placeholder="预约状态" clearable style="width: 140px" @change="onSearch">
            <el-option v-for="(v, k) in appointmentStatusMap" :key="k" :label="v.text" :value="Number(k)" />
          </el-select>
          <el-button type="primary" @click="onSearch">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="onReset">重置</el-button>
        </div>
      </div>

      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="房源" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <el-tag :type="houseTypeOf(row).type" size="small" class="type-tag">{{ houseTypeOf(row).text }}</el-tag>
            {{ row.houseTitle || row.house_title || row.title || `#${row.houseId ?? row.house_id}` }}
          </template>
        </el-table-column>
        <el-table-column label="预约用户" width="130">
          <template #default="{ row }">
            {{ row.userNickname || row.nickname || row.userPhone || row.user_phone || row.userId || row.user_id }}
          </template>
        </el-table-column>
        <el-table-column label="经纪人" width="110">
          <template #default="{ row }">{{ row.agentName || row.agent_name || row.agentId || row.agent_id || '-' }}</template>
        </el-table-column>
        <el-table-column label="预约时间" width="160">
          <template #default="{ row }">{{ row.appointTime || row.appoint_time || '-' }}</template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ row.remark || '-' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusOf(row).type" size="small">{{ statusOf(row).text }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="160">
          <template #default="{ row }">{{ row.createTime || row.create_time || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button type="success" link size="small" @click="doAction(row, 'confirm')">确认</el-button>
              <el-button type="danger" link size="small" @click="doAction(row, 'cancel')">取消</el-button>
            </template>
            <template v-else-if="row.status === 1">
              <el-button type="primary" link size="small" @click="doAction(row, 'complete')">完成</el-button>
              <el-button type="danger" link size="small" @click="doAction(row, 'cancel')">取消</el-button>
            </template>
            <span v-else>-</span>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import {
  getAppointmentList,
  confirmAppointment,
  completeAppointment,
  cancelAppointment
} from '../../api/index.js'
import { appointmentStatusMap, houseTypeMap, unwrapPage } from '../../utils/format.js'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10, status: '' })

function statusOf(row) {
  return appointmentStatusMap[row.status] || { text: `状态${row.status}`, type: 'info' }
}

function houseTypeOf(row) {
  return houseTypeMap[row.houseType ?? row.house_type] || { text: '房源', type: 'info' }
}

async function load() {
  loading.value = true
  try {
    const params = { page: query.page, size: query.size }
    if (query.status !== '' && query.status !== null && query.status !== undefined) params.status = query.status
    const data = await getAppointmentList(params)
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

const actionMap = {
  confirm: { text: '确认', fn: confirmAppointment },
  complete: { text: '完成', fn: completeAppointment },
  cancel: { text: '取消', fn: cancelAppointment }
}

// PUT /api/admin/appointment/{id}/confirm|complete|cancel
async function doAction(row, action) {
  const cfg = actionMap[action]
  try {
    await ElMessageBox.confirm(`确认${cfg.text}该预约单（#${row.id}）？`, '提示', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  await cfg.fn(row.id)
  ElMessage.success(`${cfg.text}成功`)
  load()
}

onMounted(load)
</script>

<style lang="less" scoped>
.type-tag {
  margin-right: 6px;
}
</style>
