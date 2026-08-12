<template>
  <div class="page-wrap">
    <div class="page-card">
      <el-tabs v-if="!typeLocked" v-model="activeType" class="type-tabs" @tab-change="onTabChange">
        <el-tab-pane label="买卖客户" :name="1" />
        <el-tab-pane label="租赁客户" :name="2" />
      </el-tabs>
      <div v-else class="type-locked-hint">{{ lockedTypeText }}</div>

      <div class="table-toolbar">
        <div class="filters">
          <el-select v-model="query.status" placeholder="客户状态" clearable style="width: 130px" @change="onSearch">
            <el-option v-for="(v, k) in customerStatusMap" :key="k" :label="v.text" :value="Number(k)" />
          </el-select>
          <el-input
            v-model="query.keyword"
            placeholder="姓名 / 电话关键词"
            clearable
            style="width: 200px"
            @keyup.enter="onSearch"
            @clear="onSearch"
          />
          <el-button type="primary" @click="onSearch">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="onReset">重置</el-button>
        </div>
        <el-button type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon>新增客户
        </el-button>
      </div>

      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="姓名" width="110" />
        <el-table-column prop="phone" label="电话" width="130" />
        <el-table-column prop="intent" label="意向" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">{{ row.intent || '-' }}</template>
        </el-table-column>
        <el-table-column label="归属经纪人" width="110">
          <template #default="{ row }">{{ row.agentName || row.agent_name || row.agentId || row.agent_id || '-' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusOf(row).type" size="small">{{ statusOf(row).text }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="最近跟进时间" width="160">
          <template #default="{ row }">{{ row.lastFollowTime || row.last_follow_time || '-' }}</template>
        </el-table-column>
        <el-table-column label="创建时间" width="160">
          <template #default="{ row }">{{ row.createTime || row.create_time || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="170" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openFollow(row)">跟进</el-button>
            <el-button type="primary" link size="small" @click="openEdit(row)">编辑</el-button>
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

    <!-- 新增 / 编辑客户弹窗 -->
    <el-dialog
      v-model="formVisible"
      :title="isEdit ? '编辑客户' : '新增客户'"
      width="560px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" maxlength="32" placeholder="客户姓名" />
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="form.phone" maxlength="20" placeholder="联系电话" />
        </el-form-item>
        <el-form-item label="客户类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio :value="1">买卖客户</el-radio>
            <el-radio :value="2">租赁客户</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="意向">
          <el-input
            v-model="form.intent"
            type="textarea"
            :rows="2"
            maxlength="255"
            show-word-limit
            placeholder="如：朝阳公园附近，两居，预算 500 万以内"
          />
        </el-form-item>
        <el-form-item label="归属经纪人">
          <el-select v-model="form.agentId" clearable placeholder="请选择归属经纪人" style="width: 100%">
            <el-option v-for="a in agentOptions" :key="a.id" :label="a.name" :value="a.id" />
          </el-select>
          <div class="form-tip">留空默认归属当前登录经纪人。</div>
        </el-form-item>
        <el-form-item v-if="isEdit" label="客户状态">
          <el-select v-model="form.status" style="width: 100%">
            <el-option v-for="(v, k) in customerStatusMap" :key="k" :label="v.text" :value="Number(k)" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" maxlength="255" placeholder="备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取 消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保 存</el-button>
      </template>
    </el-dialog>

    <!-- 跟进抽屉：时间线 + 提交新跟进 -->
    <el-drawer v-model="drawerVisible" :title="drawerTitle" size="480px">
      <div class="follow-input">
        <el-input
          v-model="followContent"
          type="textarea"
          :rows="3"
          maxlength="500"
          show-word-limit
          placeholder="记录一次跟进：带看反馈、电话沟通、意向变化等"
        />
        <el-button type="primary" :loading="followSaving" :disabled="!followContent.trim()" @click="saveFollow">
          提交跟进
        </el-button>
      </div>
      <el-divider content-position="left">跟进时间线</el-divider>
      <div v-loading="followsLoading" class="follow-list">
        <el-timeline v-if="follows.length">
          <el-timeline-item
            v-for="f in follows"
            :key="f.id"
            :timestamp="f.createTime || f.create_time || ''"
            placement="top"
          >
            <div class="follow-content">{{ f.content }}</div>
            <div class="follow-agent">{{ f.agentName || f.agent_name || `经纪人#${f.agentId ?? f.agent_id}` }}</div>
          </el-timeline-item>
        </el-timeline>
        <el-empty v-else-if="!followsLoading" description="暂无跟进记录" :image-size="80" />
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import {
  getCustomerList,
  getAgentOptions,
  createCustomer,
  updateCustomer,
  deleteCustomer,
  getCustomerFollows,
  addCustomerFollow
} from '../../api/index.js'
import { customerStatusMap, unwrapPage } from '../../utils/format.js'

const route = useRoute()
const loading = ref(false)
const list = ref([])
const total = ref(0)
// 菜单「卖房管理/租房管理 → 客户维护」带 ?type=1/2 进入时预选对应分组
const activeType = ref(Number(route.query.type) === 2 ? 2 : 1)
const query = reactive({ page: 1, size: 10, status: '', keyword: '' })
const typeLocked = computed(() => !!route.query.type)
const lockedTypeText = computed(() => (Number(route.query.type) === 2 ? '当前：租赁客户' : '当前：买卖客户'))
const agentOptions = ref([])

const formVisible = ref(false)
const saving = ref(false)
const formRef = ref()
const editing = ref(null)
const form = reactive({ name: '', phone: '', type: 1, intent: '', agentId: undefined, status: 0, remark: '' })

const rules = {
  name: [{ required: true, message: '请输入客户姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  type: [{ required: true, message: '请选择客户类型', trigger: 'change' }]
}

const drawerVisible = ref(false)
const followsLoading = ref(false)
const followSaving = ref(false)
const follows = ref([])
const followContent = ref('')
const currentCustomer = ref(null)

const isEdit = computed(() => !!(editing.value && editing.value.id))
const drawerTitle = computed(() =>
  currentCustomer.value ? `跟进记录 - ${currentCustomer.value.name}` : '跟进记录'
)

function statusOf(row) {
  return customerStatusMap[row.status] || { text: `状态${row.status}`, type: 'info' }
}

async function load() {
  loading.value = true
  try {
    const params = { page: query.page, size: query.size, type: typeLocked.value ? Number(route.query.type) : activeType.value }
    if (query.status !== '' && query.status !== null && query.status !== undefined) params.status = query.status
    if (query.keyword) params.keyword = query.keyword
    const data = await getCustomerList(params)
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

function onTabChange() {
  query.page = 1
  load()
}

function openCreate() {
  editing.value = null
  Object.assign(form, {
    name: '',
    phone: '',
    type: typeLocked.value ? Number(route.query.type) : activeType.value,
    intent: '',
    agentId: undefined,
    status: 0,
    remark: ''
  })
  formVisible.value = true
}

function openEdit(row) {
  editing.value = row
  Object.assign(form, {
    name: row.name || '',
    phone: row.phone || '',
    type: row.type ?? activeType.value,
    intent: row.intent || '',
    agentId: row.agentId ?? row.agent_id ?? undefined,
    status: row.status ?? 0,
    remark: row.remark || ''
  })
  formVisible.value = true
}

// POST /api/admin/customer；PUT /api/admin/customer/{id}（含 status 流转）
async function save() {
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  saving.value = true
  try {
    const payload = {
      name: form.name,
      phone: form.phone,
      type: form.type,
      intent: form.intent,
      remark: form.remark
    }
    if (form.agentId !== null && form.agentId !== undefined) payload.agentId = form.agentId
    if (isEdit.value) {
      payload.status = form.status
      await updateCustomer(editing.value.id, payload)
    } else {
      await createCustomer(payload)
    }
    ElMessage.success('保存成功')
    formVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function onDelete(row) {
  try {
    await ElMessageBox.confirm(`确认删除客户「${row.name}」？将级联删除其跟进记录。`, '警告', {
      type: 'error',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  await deleteCustomer(row.id)
  ElMessage.success('删除成功')
  load()
}

// ---------- 跟进抽屉 ----------
async function loadFollows() {
  followsLoading.value = true
  try {
    const data = await getCustomerFollows(currentCustomer.value.id)
    follows.value = Array.isArray(data) ? data : (data && data.list) || []
  } finally {
    followsLoading.value = false
  }
}

function openFollow(row) {
  currentCustomer.value = row
  followContent.value = ''
  follows.value = []
  drawerVisible.value = true
  loadFollows()
}

// POST /api/admin/customer/{id}/follow {content}；status 0 时后端自动转 1
async function saveFollow() {
  const content = followContent.value.trim()
  if (!content) return
  followSaving.value = true
  try {
    await addCustomerFollow(currentCustomer.value.id, content)
    ElMessage.success('跟进已提交')
    followContent.value = ''
    loadFollows()
    load()
  } finally {
    followSaving.value = false
  }
}

async function loadAgentOptions() {
  try {
    agentOptions.value = (await getAgentOptions()) || []
  } catch (e) {
    agentOptions.value = []
  }
}

onMounted(() => {
  loadAgentOptions()
  load()
})
</script>

<style lang="less" scoped>
.type-tabs {
  margin-bottom: 4px;
}

.type-locked-hint {
  font-size: 14px;
  color: var(--pj-text-body);
  margin-bottom: 12px;
  padding: 8px 12px;
  background: var(--pj-bg-hover);
  border-radius: var(--pj-radius);
}

.follow-input {
  display: flex;
  flex-direction: column;
  gap: 12px;

  .el-button {
    align-self: flex-end;
  }
}

.follow-list {
  min-height: 120px;
}

.follow-content {
  color: var(--pj-text-body);
  line-height: 1.6;
  white-space: pre-wrap;
}

.follow-agent {
  margin-top: 4px;
  font-size: 12px;
  color: var(--pj-text-aux);
}
</style>
