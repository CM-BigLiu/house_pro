<template>
  <div class="page-wrap">
    <div class="page-card">
      <div class="table-toolbar">
        <div class="filters">
          <el-button type="primary" @click="openForm()">
            <el-icon><Plus /></el-icon>新增菜单
          </el-button>
        </div>
      </div>

      <el-table :data="tree" v-loading="loading" row-key="id" border
                :tree-props="{ children: 'children' }" default-expand-all>
        <el-table-column prop="title" label="菜单标题" min-width="180" />
        <el-table-column prop="path" label="路由路径" min-width="180">
          <template #default="{ row }">{{ row.path || '（分组）' }}</template>
        </el-table-column>
        <el-table-column prop="icon" label="图标" width="140">
          <template #default="{ row }">
            <template v-if="row.icon">
              <el-icon><component :is="iconOf(row.icon)" /></el-icon>
              <span style="margin-left: 6px">{{ row.icon }}</span>
            </template>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openForm(row)">编辑</el-button>
            <el-button v-if="row.parentId === 0" type="primary" link size="small" @click="openForm(null, row.id)">
              添加子菜单
            </el-button>
            <el-button type="danger" link size="small" @click="onDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="formVisible" :title="form.id ? '编辑菜单' : '新增菜单'" width="600px" destroy-on-close>
      <el-form :model="form" label-width="90px">
        <el-form-item label="父菜单">
          <el-tree-select v-model="form.parentId" :data="parentOptions" check-strictly
                          :render-after-expand="false" :props="{ label: 'title', value: 'id', children: 'children' }"
                          placeholder="不选则为顶级菜单" clearable style="width: 100%" />
        </el-form-item>
        <el-form-item label="菜单标题" required>
          <el-input v-model="form.title" placeholder="如：房屋数据列表" />
        </el-form-item>
        <el-form-item label="路由路径">
          <el-input v-model="form.path" placeholder="如：/house/sell（分组可留空）" />
        </el-form-item>
        <el-form-item label="图标">
          <el-select v-model="form.icon" placeholder="选择图标" clearable style="width: 100%">
            <el-option v-for="name in iconNames" :key="name" :label="name" :value="name">
              <el-icon><component :is="iconOf(name)" /></el-icon>
              <span style="margin-left: 8px">{{ name }}</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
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
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  DataAnalysis, House, OfficeBuilding, Calendar, Document, DocumentAdd,
  MapLocation, Camera, Key, Star, User, UserFilled, Clock, List,
  Menu as IconMenu, Setting, Lock
} from '@element-plus/icons-vue'
import { getMenuTree, createMenu, updateMenu, deleteMenu } from '../../api/index.js'

const iconMap = {
  DataAnalysis, House, OfficeBuilding, Calendar, Document, DocumentAdd,
  MapLocation, Camera, Key, Star, User, UserFilled, Clock, List,
  Menu: IconMenu, Setting, Lock
}
const iconNames = Object.keys(iconMap)
const iconOf = (name) => iconMap[name] || Document

const loading = ref(false)
const saving = ref(false)
const tree = ref([])
const formVisible = ref(false)
const form = reactive({ id: null, parentId: 0, title: '', path: '', icon: '', sort: 0, status: 1 })

// 父菜单候选：顶级 + 分组（排除自身）
const parentOptions = computed(() => {
  const walk = (nodes) => nodes
    .filter((n) => n.id !== form.id)
    .map((n) => ({ id: n.id, title: n.title, children: n.children && n.children.length ? walk(n.children) : [] }))
  return walk(tree.value)
})

async function load() {
  loading.value = true
  try {
    tree.value = await getMenuTree()
  } finally {
    loading.value = false
  }
}

function openForm(row, parentId) {
  if (row) {
    Object.assign(form, {
      id: row.id, parentId: row.parentId, title: row.title,
      path: row.path || '', icon: row.icon || '', sort: row.sort, status: row.status
    })
  } else {
    Object.assign(form, { id: null, parentId: parentId || 0, title: '', path: '', icon: '', sort: 0, status: 1 })
  }
  formVisible.value = true
}

async function onSave() {
  if (!form.title.trim()) {
    ElMessage.warning('请填写菜单标题')
    return
  }
  saving.value = true
  try {
    const data = { ...form, parentId: form.parentId || 0 }
    if (form.id) {
      await updateMenu(form.id, data)
    } else {
      await createMenu(data)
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
    await ElMessageBox.confirm(`确认删除菜单「${row.title}」？`, '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  await deleteMenu(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>
