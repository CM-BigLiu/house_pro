<template>
  <div class="page-wrap">
    <div class="page-card">
      <div class="table-toolbar">
        <div class="filters">
          <el-input
            v-model="query.keyword"
            placeholder="小区名称关键词"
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
          <el-icon><Plus /></el-icon>新增小区
        </el-button>
      </div>

      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="小区名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="address" label="地址" min-width="200" show-overflow-tooltip />
        <el-table-column label="建成年代" width="100">
          <template #default="{ row }">{{ row.buildYear || row.build_year || '-' }}</template>
        </el-table-column>
        <el-table-column label="参考均价" width="120">
          <template #default="{ row }">
            {{ (row.avgPrice ?? row.avg_price) != null ? `${Number(row.avgPrice ?? row.avg_price).toLocaleString('zh-CN')} 元/㎡` : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="经纬度" width="180">
          <template #default="{ row }">
            <span v-if="row.lng != null && row.lat != null">{{ row.lng }}, {{ row.lat }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="160">
          <template #default="{ row }">{{ row.createTime || row.create_time || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openDetail(row)">详情</el-button>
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

    <!-- 新增 / 编辑小区弹窗 -->
    <el-dialog
      v-model="formVisible"
      :title="isEdit ? '编辑小区' : '新增小区'"
      width="560px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
        <el-form-item label="所属商圈" prop="bizcircleId">
          <el-cascader
            v-model="form.bizcircleId"
            :options="cityTree"
            :props="cascaderProps"
            placeholder="城市 / 区域 / 商圈"
            style="width: 100%"
            :loading="dictLoading"
          />
        </el-form-item>
        <el-form-item label="小区名称" prop="name">
          <el-input v-model="form.name" maxlength="64" placeholder="如：阳光花园" />
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="form.address" maxlength="128" placeholder="如：朝阳区建国路 88 号" />
        </el-form-item>
        <el-form-item label="建成年代">
          <el-input v-model="form.buildYear" maxlength="16" placeholder="如：2008" />
        </el-form-item>
        <el-form-item label="参考均价">
          <el-input-number v-model="form.avgPrice" :min="0" :step="1000" controls-position="right" style="width: 100%" placeholder="元/㎡" />
        </el-form-item>
        <el-form-item label="经度">
          <el-input-number v-model="form.lng" :precision="6" :step="0.000001" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="纬度">
          <el-input-number v-model="form.lat" :precision="6" :step="0.000001" controls-position="right" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取 消</el-button>
        <el-button type="primary" :loading="saving" @click="saveCommunity">保 存</el-button>
      </template>
    </el-dialog>

    <!-- 小区详情：楼栋户室维护 -->
    <el-dialog
      v-model="detailVisible"
      title="小区详情 / 楼栋户室维护"
      width="820px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <div v-if="currentCommunity" class="detail-header">
        <h3>{{ currentCommunity.name }}</h3>
        <p>{{ currentCommunity.address || '-' }}</p>
      </div>
      <div class="detail-actions">
        <el-button type="primary" size="small" @click="openBuildingForm()">
          <el-icon><Plus /></el-icon>新增楼栋
        </el-button>
      </div>
      <el-skeleton :rows="5" animated v-if="detailLoading" />
      <div v-else>
        <el-card v-for="b in buildings" :key="b.id" class="building-card" shadow="never">
          <div class="building-header">
            <div>
              <b>{{ b.buildingNo || b.building_no }}栋</b>
              <span v-if="b.totalFloor">（{{ b.totalFloor }} 层）</span>
            </div>
            <div>
              <el-button type="primary" link size="small" @click="openBuildingForm(b)">编辑</el-button>
              <el-button type="danger" link size="small" @click="deleteBuilding(b)">删除</el-button>
              <el-button type="primary" link size="small" @click="openUnitForm(b)">新增户室</el-button>
            </div>
          </div>
           <el-table v-if="b.units && b.units.length" :data="b.units" size="small" border>
             <el-table-column prop="unit" label="单元" width="100">
               <template #default="{ row }">{{ row.unit || '-' }}</template>
             </el-table-column>
             <el-table-column prop="unitNo" label="户室号" width="130">
              <template #default="{ row }">{{ row.unitNo || row.unit_no || '-' }}</template>
            </el-table-column>
            <el-table-column label="面积(㎡)" width="100">
              <template #default="{ row }">{{ row.area ?? '-' }}</template>
            </el-table-column>
            <el-table-column prop="layout" label="户型" width="130" />
            <el-table-column label="操作" width="140">
              <template #default="{ row: u }">
                <el-button type="primary" link size="small" @click="openUnitForm(b, u)">编辑</el-button>
                <el-button type="danger" link size="small" @click="deleteUnit(u)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-else description="暂无户室" :image-size="60" />
        </el-card>
        <el-empty v-if="!buildings.length" description="暂无楼栋，请先新增楼栋" :image-size="80" />
      </div>
    </el-dialog>

    <!-- 楼栋表单 -->
    <el-dialog
      v-model="buildingFormVisible"
      :title="isEditBuilding ? '编辑楼栋' : '新增楼栋'"
      width="420px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form ref="buildingFormRef" :model="buildingForm" :rules="buildingRules" label-width="80px">
        <el-form-item label="楼栋号" prop="buildingNo">
          <el-input v-model="buildingForm.buildingNo" maxlength="16" placeholder="如：1" />
        </el-form-item>
        <el-form-item label="总楼层">
          <el-input-number v-model="buildingForm.totalFloor" :min="1" controls-position="right" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="buildingFormVisible = false">取 消</el-button>
        <el-button type="primary" :loading="buildingSaving" @click="saveBuilding">保 存</el-button>
      </template>
    </el-dialog>

    <!-- 户室表单 -->
    <el-dialog
      v-model="unitFormVisible"
      :title="isEditUnit ? '编辑户室' : '新增户室'"
      width="420px"
      :close-on-click-modal="false"
      destroy-on-close
    >
     <el-form ref="unitFormRef" :model="unitForm" :rules="unitRules" label-width="80px">
        <el-form-item label="单元">
          <el-input v-model="unitForm.unit" maxlength="16" placeholder="如：1单元" />
        </el-form-item>
       <el-form-item label="户室号" prop="unitNo">
          <el-input v-model="unitForm.unitNo" maxlength="32" placeholder="如：1-101" />
        </el-form-item>
        <el-form-item label="面积(㎡)">
          <el-input-number v-model="unitForm.area" :min="0" :precision="2" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="户型">
          <el-input v-model="unitForm.layout" maxlength="32" placeholder="如：3室2厅" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="unitFormVisible = false">取 消</el-button>
        <el-button type="primary" :loading="unitSaving" @click="saveUnit">保 存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import {
  getCommunityList,
  createCommunity,
  updateCommunity,
  deleteCommunity,
  getCommunityDetail,
  getCommunityBuildings,
  createBuilding,
  updateBuilding,
  deleteBuilding as deleteBuildingApi,
  getBuildingUnits,
  createUnit,
  updateUnit,
  deleteUnit as deleteUnitApi,
  getDictCities
} from '../../api/index.js'
import { unwrapPage } from '../../utils/format.js'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10, keyword: '' })

const formVisible = ref(false)
const saving = ref(false)
const dictLoading = ref(false)
const cityTree = ref([])
const formRef = ref()
const isEdit = ref(false)
const editingId = ref(null)
const form = reactive({
  bizcircleId: null,
  name: '',
  address: '',
  buildYear: '',
  avgPrice: undefined,
  lng: undefined,
  lat: undefined
})
const cascaderProps = {
  value: 'value',
  label: 'label',
  children: 'children',
  emitPath: false
}
const rules = {
  bizcircleId: [{ required: true, message: '请选择所属商圈', trigger: 'change' }],
  name: [{ required: true, message: '请输入小区名称', trigger: 'blur' }],
  address: [{ required: true, message: '请输入地址', trigger: 'blur' }]
}

const detailVisible = ref(false)
const currentCommunity = ref(null)
const detailLoading = ref(false)
const buildings = ref([])

const buildingFormVisible = ref(false)
const buildingSaving = ref(false)
const isEditBuilding = ref(false)
const editingBuildingId = ref(null)
const buildingFormRef = ref()
const buildingForm = reactive({ buildingNo: '', totalFloor: undefined })
const buildingRules = {
  buildingNo: [{ required: true, message: '请输入楼栋号', trigger: 'blur' }]
}

const unitFormVisible = ref(false)
const unitSaving = ref(false)
const isEditUnit = ref(false)
const editingUnitId = ref(null)
const currentBuilding = ref(null)
const unitFormRef = ref()
const unitForm = reactive({ unit: '', unitNo: '', area: undefined, layout: '' })
const unitRules = {
  unitNo: [{ required: true, message: '请输入户室号', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    const params = { page: query.page, size: query.size }
    if (query.keyword) params.keyword = query.keyword
    const data = await getCommunityList(params)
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
  query.keyword = ''
  query.page = 1
  load()
}

async function loadDict() {
  if (cityTree.value.length) return
  dictLoading.value = true
  try {
    const data = await getDictCities()
    const cities = Array.isArray(data) ? data : (data && data.list) || []
    cityTree.value = cities.map((c) => ({
      value: c.id,
      label: c.name,
      children: (c.districts || c.children || []).map((d) => ({
        value: d.id,
        label: d.name,
        children: (d.bizcircles || d.children || []).map((b) => ({ value: b.id, label: b.name }))
      }))
    }))
  } finally {
    dictLoading.value = false
  }
}

function resetForm() {
  Object.assign(form, {
    bizcircleId: null,
    name: '',
    address: '',
    buildYear: '',
    avgPrice: undefined,
    lng: undefined,
    lat: undefined
  })
}

function openCreate() {
  isEdit.value = false
  editingId.value = null
  resetForm()
  formVisible.value = true
  loadDict()
}

function openEdit(row) {
  isEdit.value = true
  editingId.value = row.id
  resetForm()
  Object.assign(form, {
    bizcircleId: row.bizcircleId ?? row.bizcircle_id ?? null,
    name: row.name || '',
    address: row.address || '',
    buildYear: row.buildYear || row.build_year || '',
    avgPrice: row.avgPrice ?? row.avg_price ?? undefined,
    lng: row.lng ?? undefined,
    lat: row.lat ?? undefined
  })
  formVisible.value = true
  loadDict()
}

async function saveCommunity() {
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  saving.value = true
  try {
    const payload = {
      bizcircleId: form.bizcircleId,
      name: form.name,
      address: form.address,
      buildYear: form.buildYear,
      avgPrice: form.avgPrice,
      lng: form.lng,
      lat: form.lat
    }
    if (isEdit.value) {
      await updateCommunity(editingId.value, payload)
      ElMessage.success('修改成功')
    } else {
      await createCommunity(payload)
      ElMessage.success('新增成功')
    }
    formVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function onDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除小区“${row.name}”吗？关联楼栋户室将一并删除。`, '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  await deleteCommunity(row.id)
  ElMessage.success('删除成功')
  load()
}

async function openDetail(row) {
  currentCommunity.value = row
  detailVisible.value = true
  await loadBuildings()
}

async function loadBuildings() {
  if (!currentCommunity.value) return
  detailLoading.value = true
  try {
    const data = await getCommunityBuildings(currentCommunity.value.id)
    buildings.value = Array.isArray(data) ? data : []
    for (const b of buildings.value) {
      try {
        const units = await getBuildingUnits(b.id)
        b.units = Array.isArray(units) ? units : []
      } catch (e) {
        b.units = []
      }
    }
  } finally {
    detailLoading.value = false
  }
}

function openBuildingForm(building = null) {
  isEditBuilding.value = !!building
  editingBuildingId.value = building ? building.id : null
  buildingForm.buildingNo = building ? (building.buildingNo || building.building_no || '') : ''
  buildingForm.totalFloor = building ? (building.totalFloor ?? undefined) : undefined
  buildingFormVisible.value = true
}

async function saveBuilding() {
  try {
    await buildingFormRef.value.validate()
  } catch (e) {
    return
  }
  buildingSaving.value = true
  try {
    const payload = {
      buildingNo: buildingForm.buildingNo,
      totalFloor: buildingForm.totalFloor
    }
    if (isEditBuilding.value) {
      await updateBuilding(editingBuildingId.value, payload)
      ElMessage.success('楼栋修改成功')
    } else {
      await createBuilding(currentCommunity.value.id, payload)
      ElMessage.success('楼栋新增成功')
    }
    buildingFormVisible.value = false
    await loadBuildings()
  } finally {
    buildingSaving.value = false
  }
}

async function deleteBuilding(building) {
  try {
    await ElMessageBox.confirm(`确定删除楼栋“${building.buildingNo || building.building_no}栋”吗？关联户室将一并删除。`, '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  await deleteBuildingApi(building.id)
  ElMessage.success('删除成功')
  await loadBuildings()
}

function openUnitForm(building, unit = null) {
  currentBuilding.value = building
  isEditUnit.value = !!unit
  editingUnitId.value = unit ? unit.id : null
  unitForm.unit = unit ? (unit.unit || '') : ''
  unitForm.unitNo = unit ? (unit.unitNo || unit.unit_no || '') : ''
  unitForm.area = unit ? (unit.area ?? undefined) : undefined
  unitForm.layout = unit ? (unit.layout || '') : ''
  unitFormVisible.value = true
}

async function saveUnit() {
  try {
    await unitFormRef.value.validate()
  } catch (e) {
    return
  }
  unitSaving.value = true
  try {
   const payload = {
      unit: unitForm.unit,
     unitNo: unitForm.unitNo,
     area: unitForm.area,
      layout: unitForm.layout
    }
    if (isEditUnit.value) {
      await updateUnit(editingUnitId.value, payload)
      ElMessage.success('户室修改成功')
    } else {
      await createUnit(currentBuilding.value.id, payload)
      ElMessage.success('户室新增成功')
    }
    unitFormVisible.value = false
    await loadBuildings()
  } finally {
    unitSaving.value = false
  }
}

async function deleteUnit(unit) {
  try {
    await ElMessageBox.confirm(`确定删除户室“${unit.unitNo || unit.unit_no}”吗？`, '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  await deleteUnitApi(unit.id)
  ElMessage.success('删除成功')
  await loadBuildings()
}

onMounted(load)
</script>

<style lang="less" scoped>
.detail-header {
  margin-bottom: 12px;
  h3 {
    margin: 0 0 4px;
  }
  p {
    margin: 0;
    color: var(--pj-text-secondary);
  }
}
.detail-actions {
  margin-bottom: 12px;
}
.building-card {
  margin-bottom: 12px;
  :deep(.el-card__body) {
    padding: 12px;
  }
}
.building-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}
</style>
