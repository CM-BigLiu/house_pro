<template>
  <div class="page-wrap">
    <div class="page-card">
      <div class="table-toolbar">
        <div class="filters">
          <span class="tip-text">钥匙托管、借出、归还全流程记录</span>
        </div>
        <el-button type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon>登记钥匙
        </el-button>
      </div>

      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="房源" width="130">
          <template #default="{ row }">
            <el-tag :type="houseTypeOf(row).type" size="small" class="type-tag">{{ houseTypeOf(row).text }}</el-tag>
            {{ row.houseTitle || row.house_title || `房源#${row.houseId ?? row.house_id}` }}
          </template>
        </el-table-column>
        <el-table-column label="经手经纪人" width="120">
          <template #default="{ row }">{{ row.agentName || row.agent_name || row.agentId || row.agent_id || '-' }}</template>
        </el-table-column>
        <el-table-column label="动作" width="90">
          <template #default="{ row }">
            <el-tag :type="actionOf(row).type" size="small">{{ actionOf(row).text }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="动作时间" width="160">
          <template #default="{ row }">{{ row.actionTime || row.action_time || '-' }}</template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">{{ row.remark || '-' }}</template>
        </el-table-column>
        <el-table-column label="创建时间" width="160">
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

    <!-- 登记钥匙弹窗 -->
    <el-dialog v-model="formVisible" title="登记钥匙" width="480px" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
        <el-form-item label="房源类型" prop="houseType">
          <el-radio-group v-model="form.houseType">
            <el-radio :value="1">出售</el-radio>
            <el-radio :value="2">出租</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="房源" prop="houseId">
          <el-select v-model="form.houseId" filterable placeholder="请选择房源" style="width: 100%">
            <el-option v-for="h in houseOptions" :key="h.id" :label="`${h.title} (${h.communityName || '-'})`" :value="h.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="动作" prop="action">
          <el-radio-group v-model="form.action">
            <el-radio :value="0">托管</el-radio>
            <el-radio :value="1">借出</el-radio>
            <el-radio :value="2">归还</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" maxlength="255" show-word-limit placeholder="如：业主本人托管两把门禁钥匙" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取 消</el-button>
        <el-button type="primary" :loading="saving" @click="save">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getKeyList, createKeyRecord, getSellOptions, getRentOptions } from '../../api/index.js'
import { keyActionMap, houseTypeMap, unwrapPage } from '../../utils/format.js'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10 })

const formVisible = ref(false)
const saving = ref(false)
const formRef = ref()
const form = reactive({ houseType: 1, houseId: undefined, action: 0, remark: '' })
const houseOptions = ref([])

const rules = {
  houseType: [{ required: true, message: '请选择房源类型', trigger: 'change' }],
  houseId: [{ required: true, message: '请选择房源', trigger: 'change' }],
  action: [{ required: true, message: '请选择动作', trigger: 'change' }]
}

function actionOf(row) {
  return keyActionMap[row.action] || { text: `动作${row.action}`, type: 'info' }
}

function houseTypeOf(row) {
  return houseTypeMap[row.houseType ?? row.house_type] || { text: '房源', type: 'info' }
}

async function load() {
  loading.value = true
  try {
    const data = await getKeyList({ page: query.page, size: query.size })
    const page = unwrapPage(data)
    list.value = page.list
    total.value = page.total
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.assign(form, { houseType: 1, houseId: undefined, action: 0, remark: '' })
  loadHouseOptions()
  formVisible.value = true
}

// POST /api/admin/key {houseType, houseId, action, remark}
async function save() {
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  saving.value = true
  try {
    await createKeyRecord({
      houseType: form.houseType,
      houseId: form.houseId,
      action: form.action,
      remark: form.remark
    })
    ElMessage.success('登记成功')
    formVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

onMounted(load)
async function loadHouseOptions() {
  try {
    houseOptions.value = form.houseType === 1
      ? (await getSellOptions()) || []
      : (await getRentOptions()) || []
  } catch (e) {
    houseOptions.value = []
  }
}

watch(() => form.houseType, () => {
  form.houseId = undefined
  loadHouseOptions()
})

onMounted(() => {
  load()
  loadHouseOptions()
})
</script>

<style lang="less" scoped>
.tip-text {
  color: var(--pj-text-aux);
  font-size: 13px;
}

.type-tag {
  margin-right: 4px;
}
</style>
