<template>
  <div class="page-wrap">
    <div class="page-card">
      <div class="table-toolbar">
        <div class="filters">
          <el-alert type="info" :closable="false"
                    title="角色决定后台账号可见的菜单。内置 admin（管理员）/ sales（业务员）/ store_manager（店长）不可删除。" />
        </div>
        <el-button type="primary" @click="openForm()">
          <el-icon><Plus /></el-icon>新增角色
        </el-button>
      </div>

      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="code" label="角色编码" width="120" />
        <el-table-column prop="name" label="角色名称" width="140" />
        <el-table-column prop="remark" label="备注" min-width="200">
          <template #default="{ row }">{{ row.remark || '-' }}</template>
        </el-table-column>
        <el-table-column label="已授权菜单数" width="120">
          <template #default="{ row }">{{ (row.menuIds || []).length }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openGrant(row)">菜单授权</el-button>
            <el-button type="primary" link size="small" @click="openForm(row)">编辑</el-button>
            <el-button type="danger" link size="small" :disabled="isBuiltin(row)" @click="onDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 新增/编辑角色 -->
    <el-dialog v-model="formVisible" :title="form.id ? '编辑角色' : '新增角色'" width="600px" destroy-on-close>
      <el-form :model="form" label-width="90px">
        <el-form-item label="角色编码" required>
          <el-input v-model="form.code" :disabled="form.id && form.code === 'admin'"
                    placeholder="如：manager（登录账号的 role 将引用该编码）" />
        </el-form-item>
        <el-form-item label="角色名称" required>
          <el-input v-model="form.name" placeholder="如：店东" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="onSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 菜单授权 -->
    <el-dialog v-model="grantVisible" :title="`菜单授权 - ${grantRole?.name || ''}`" width="600px" destroy-on-close>
      <el-tree ref="grantTreeRef" :data="menuTree" show-checkbox node-key="id"
               :props="{ label: 'title', children: 'children' }" default-expand-all />
      <template #footer>
        <el-button @click="grantVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="onSaveGrant">保存授权</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  getRoleList, createRole, updateRole, deleteRole, assignRoleMenus, getMenuTree
} from '../../api/index.js'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const menuTree = ref([])
const formVisible = ref(false)
const grantVisible = ref(false)
const grantRole = ref(null)
const grantTreeRef = ref(null)
const form = reactive({ id: null, code: '', name: '', remark: '' })

const isBuiltin = (row) => row.code === 'admin' || row.code === 'sales' || row.code === 'store_manager'

async function load() {
  loading.value = true
  try {
    list.value = await getRoleList()
  } finally {
    loading.value = false
  }
}

async function loadMenuTree() {
  menuTree.value = await getMenuTree()
}

function openForm(row) {
  if (row) {
    Object.assign(form, { id: row.id, code: row.code, name: row.name, remark: row.remark || '' })
  } else {
    Object.assign(form, { id: null, code: '', name: '', remark: '' })
  }
  formVisible.value = true
}

async function onSave() {
  if (!form.code.trim() || !form.name.trim()) {
    ElMessage.warning('请填写角色编码和名称')
    return
  }
  saving.value = true
  try {
    if (form.id) {
      await updateRole(form.id, { code: form.code, name: form.name, remark: form.remark })
    } else {
      await createRole({ code: form.code, name: form.name, remark: form.remark })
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
    await ElMessageBox.confirm(`确认删除角色「${row.name}」？`, '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  await deleteRole(row.id)
  ElMessage.success('已删除')
  load()
}

async function openGrant(row) {
  grantRole.value = row
  grantVisible.value = true
  await nextTick()
  // 只回显叶子节点，父节点由 el-tree 半选自动推导
  const leafIds = collectLeafIds(menuTree.value)
  const checked = (row.menuIds || []).filter((id) => leafIds.includes(id))
  grantTreeRef.value && grantTreeRef.value.setCheckedKeys(checked)
}

function collectLeafIds(nodes) {
  const ids = []
  const walk = (list) => {
    for (const n of list) {
      if (n.children && n.children.length) {
        walk(n.children)
      } else {
        ids.push(n.id)
      }
    }
  }
  walk(nodes)
  return ids
}

async function onSaveGrant() {
  if (!grantTreeRef.value) return
  // 半选（父节点）+ 全选（叶子）一起提交，保证父菜单可见
  const ids = [
    ...grantTreeRef.value.getHalfCheckedKeys(),
    ...grantTreeRef.value.getCheckedKeys()
  ]
  saving.value = true
  try {
    await assignRoleMenus(grantRole.value.id, ids)
    ElMessage.success('授权已保存')
    grantVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  load()
  loadMenuTree()
})
</script>
