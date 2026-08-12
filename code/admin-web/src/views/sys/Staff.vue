<template>
  <div class="page-wrap">
    <div class="page-card">
      <div class="table-toolbar">
        <div class="filters">
          <el-input v-model="query.keyword" placeholder="姓名 / 电话" clearable style="width: 200px"
                    @keyup.enter="onSearch" />
          <el-button type="primary" @click="onSearch">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="onReset">重置</el-button>
        </div>
        <el-button type="primary" @click="openForm()">
          <el-icon><Plus /></el-icon>新增员工
        </el-button>
      </div>

      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="姓名" width="110" />
        <el-table-column prop="phone" label="电话" width="130">
          <template #default="{ row }">{{ row.phone || '-' }}</template>
        </el-table-column>
        <el-table-column prop="storeName" label="门店" min-width="140">
          <template #default="{ row }">{{ row.storeName || '-' }}</template>
        </el-table-column>
        <el-table-column prop="title" label="职级" width="120">
          <template #default="{ row }">{{ row.title || '-' }}</template>
        </el-table-column>
        <el-table-column label="在职状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '在职' : '离职' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="登录账号" width="120">
          <template #default="{ row }">{{ row.username || '未开通' }}</template>
        </el-table-column>
        <el-table-column label="角色" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.role" :type="row.role === 'admin' ? 'danger' : 'primary'" size="small" effect="light">
              {{ roleNameOf(row.role) }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openForm(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="onDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination background layout="total, sizes, prev, pager, next, jumper"
                       :total="total" v-model:current-page="query.page" v-model:page-size="query.size"
                       :page-sizes="[10, 20, 50]" @size-change="load" @current-change="load" />
      </div>
    </div>

    <el-dialog v-model="formVisible" :title="form.id ? '编辑员工' : '新增员工'" width="600px" destroy-on-close>
      <el-form :model="form" label-width="90px">
        <el-form-item label="姓名" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="门店">
          <el-input v-model="form.storeName" />
        </el-form-item>
        <el-form-item label="职级">
          <el-input v-model="form.title" placeholder="如：资深经纪人" />
        </el-form-item>
        <el-form-item v-if="form.id" label="在职状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">在职</el-radio>
            <el-radio :value="0">离职</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-divider content-position="left">登录账号</el-divider>
        <el-alert v-if="form.id && form.hasAccount" type="info" :closable="false"
                  title="该员工已有账号：角色修改立即生效；密码留空则不修改。" style="margin-bottom: 12px" />
        <el-alert v-else-if="form.id" type="info" :closable="false"
                  title="该员工未开通账号，填写用户名即可开通。" style="margin-bottom: 12px" />
        <el-form-item label="用户名" :required="!form.id">
          <el-input v-model="form.username" :disabled="form.id && form.hasAccount"
                    placeholder="开通账号时必填" />
        </el-form-item>
        <el-form-item :label="form.id && form.hasAccount ? '重置密码' : '初始密码'">
          <el-input v-model="form.password" type="password" show-password
                    :placeholder="form.id && form.hasAccount ? '留空不修改' : '默认 123456'" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" style="width: 100%">
            <el-option v-for="r in roleOptions" :key="r.code" :label="r.name" :value="r.code" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="onSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { getStaffList, createStaff, updateStaff, deleteStaff, getRoleList } from '../../api/index.js'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const total = ref(0)
const roleOptions = ref([])
const query = reactive({ keyword: '', page: 1, size: 10 })
const formVisible = ref(false)
const form = reactive({
  id: null, name: '', phone: '', storeName: '', title: '', status: 1,
  username: '', password: '', role: 'sales', hasAccount: false
})

const roleNameOf = (code) => {
  const r = roleOptions.value.find((x) => x.code === code)
  if (r) return r.name
  const map = { admin: '管理员', store_manager: '店长', sales: '业务员' }
  return map[code] || code
}

async function load() {
  loading.value = true
  try {
    const data = await getStaffList({ ...query })
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

async function loadRoles() {
  roleOptions.value = await getRoleList()
}

function onSearch() {
  query.page = 1
  load()
}

function onReset() {
  query.keyword = ''
  query.page = 1
  load()
}

function openForm(row) {
  if (row) {
    Object.assign(form, {
      id: row.id, name: row.name, phone: row.phone || '', storeName: row.storeName || '',
      title: row.title || '', status: row.status,
      username: row.username || '', password: '', role: row.role || 'sales',
      hasAccount: !!row.username
    })
  } else {
    Object.assign(form, {
      id: null, name: '', phone: '', storeName: '', title: '', status: 1,
      username: '', password: '', role: 'sales', hasAccount: false
    })
  }
  formVisible.value = true
}

async function onSave() {
  if (!form.name.trim()) {
    ElMessage.warning('请填写姓名')
    return
  }
  if (!form.id && !form.username.trim()) {
    ElMessage.warning('请填写登录用户名')
    return
  }
  saving.value = true
  try {
    const data = {
      name: form.name, phone: form.phone, storeName: form.storeName, title: form.title,
      status: form.status, role: form.role
    }
    if (form.id) {
      if (!form.hasAccount && form.username) data.username = form.username
      if (form.password) data.password = form.password
      await updateStaff(form.id, data)
    } else {
      data.username = form.username
      if (form.password) data.password = form.password
      await createStaff(data)
    }
    ElMessage.success('已保存')
    formVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function onDelete(row) {
  try {
    await ElMessageBox.confirm(`确认删除员工「${row.name}」？有关联账号将一并删除。`, '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  await deleteStaff(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(() => {
  load()
  loadRoles()
})
</script>
