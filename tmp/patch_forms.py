from pathlib import Path

base = Path(r'D:\\04-profile\\test\\house_pro\\code\\admin-web\\src\\views\\house\\components')

sell_content = """<template>
  <!-- 出售房源表单主体：被 SellForm（弹窗，编辑用）与 SellFill（独立页面，填报用）复用 -->
  <div class="sell-form-body">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
      <el-divider content-position="left">户室选择</el-divider>
      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="所属小区" prop="communityId">
            <el-select
              v-model="form.communityId"
              filterable
              placeholder="请选择小区"
              style="width: 100%"
              :loading="communityLoading"
              @change="onCommunityChange"
            >
              <el-option v-for="c in communityList" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="楼栋户室" prop="unitId">
            <el-tree-select
              v-model="form.unitId"
              :data="unitTree"
              node-key="value"
              :props="treeProps"
              check-strictly
              :render-after-expand="false"
              :loading="unitLoading"
              placeholder="从楼栋户室树选择户室"
              style="width: 100%"
              @change="onUnitChange"
            />
          </el-form-item>
        </el-col>
      </el-row>

      <el-divider content-position="left">基本信息</el-divider>
      <el-row :gutter="16">
        <el-col :span="24">
          <el-form-item label="房源标题" prop="title">
            <el-input v-model="form.title" maxlength="128" show-word-limit placeholder="如：南北通透三居室，近地铁，满五唯一" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="户型" prop="layout">
            <el-input v-model="form.layout" maxlength="32" placeholder="如：3室2厅" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="建筑面积" prop="area">
            <el-input-number v-model="form.area" :min="0" :precision="2" :step="1" controls-position="right" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="朝向">
            <el-select v-model="form.orientation" clearable placeholder="请选择朝向" style="width: 100%">
              <el-option v-for="o in orientationOptions" :key="o" :label="o" :value="o" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="楼层信息">
            <el-input v-model="form.floorInfo" maxlength="16" placeholder="如：中楼层/共18层" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="总价(元)" prop="totalPrice">
            <el-input-number v-model="form.totalPrice" :min="0" :step="10000" controls-position="right" style="width: 100%" />
            <div class="form-tip" v-if="form.totalPrice">约 {{ formatWan(form.totalPrice) }}</div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="装修情况">
            <el-select v-model="form.decoration" clearable placeholder="请选择装修" style="width: 100%">
              <el-option v-for="d in decorationOptions" :key="d" :label="d" :value="d" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="房源标签">
            <el-select
              v-model="form.tags"
              multiple
              filterable
              allow-create
              default-first-option
              :reserve-keyword="false"
              placeholder="选择或输入标签，回车创建"
              style="width: 100%"
            >
              <el-option v-for="t in tagOptions" :key="t" :label="t" :value="t" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <el-divider content-position="left">房源图片</el-divider>
      <ImageUpload v-model="form.images" />
      <div class="form-tip">点击 + 上传图片，支持缩略图预览。</div>

      <div class="form-actions">
        <el-button @click="emit('cancel')">取 消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保 存</el-button>
      </div>
    </el-form>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Delete, Plus } from '@element-plus/icons-vue'
import ImageUpload from '../../../components/ImageUpload.vue'
import {
  getCommunityList,
  getCommunityUnits,
  createSell,
  updateSell,
  getSellDetail
} from '../../../api/index.js'
import { imgTypeMap, unwrapPage, formatWan } from '../../../utils/format.js'

const props = defineProps({
  house: { type: Object, default: null }
})
const emit = defineEmits(['saved', 'cancel'])

const isEdit = computed(() => !!(props.house && props.house.id))

const formRef = ref()
const submitting = ref(false)
const communityLoading = ref(false)
const unitLoading = ref(false)
const communityList = ref([])
const unitTree = ref([])
const unitMap = ref({})

const treeProps = { label: 'label', children: 'children', disabled: 'disabled' }

const orientationOptions = ['东', '南', '西', '北', '东南', '东北', '西南', '西北', '南北通透', '东西通透']
const decorationOptions = ['毛坯', '简装', '精装', '豪装']
const tagOptions = ['满五唯一', '近地铁', '学区房', '随时看房', '南北通透', '电梯房', '带车位', '精装修']

function emptyForm() {
  return {
    communityId: null,
    unitId: null,
    title: '',
    layout: '',
    area: undefined,
    orientation: '',
    floorInfo: '',
    totalPrice: undefined,
    decoration: '',
    tags: [],
    images: []
  }
}

const form = reactive(emptyForm())

const rules = {
  communityId: [{ required: true, message: '请选择小区', trigger: 'change' }],
  unitId: [{ required: true, message: '请选择楼栋户室', trigger: 'change' }],
  title: [{ required: true, message: '请输入房源标题', trigger: 'blur' }],
  layout: [{ required: true, message: '请输入户型', trigger: 'blur' }],
  area: [{ required: true, message: '请输入建筑面积', trigger: 'blur' }],
  totalPrice: [{ required: true, message: '请输入总价', trigger: 'blur' }]
}

async function loadUnits(communityId) {
  unitTree.value = []
  unitMap.value = {}
  if (!communityId) return
  unitLoading.value = true
  try {
    const data = await getCommunityUnits(communityId)
    const list = Array.isArray(data) ? data : (data && data.buildings) || (data && data.list) || []
    const tree = []
    const map = {}
    list.forEach((b) => {
      const buildingNo = b.buildingNo ?? b.building_no ?? b.name ?? b.id
      const units = b.units || b.children || []
      const node = { value: `b_${b.id}`, label: `${buildingNo}栋`, disabled: true, children: [] }
      units.forEach((u) => {
        const unitNo = u.unitNo ?? u.unit_no ?? u.name ?? u.id
        node.children.push({
          value: u.id,
          label: `${unitNo}（${u.area ?? '-'}㎡ ${u.layout || ''}）`,
          area: u.area,
          layout: u.layout
        })
        map[u.id] = u
      })
      tree.push(node)
    })
    unitTree.value = tree
    unitMap.value = map
  } finally {
    unitLoading.value = false
  }
}

function onCommunityChange(val) {
  form.unitId = null
  loadUnits(val)
}

// 选中户室后自动带出面积与户型
function onUnitChange(val) {
  const u = unitMap.value[val]
  if (u) {
    if (u.area !== null && u.area !== undefined) form.area = Number(u.area)
    if (u.layout) form.layout = u.layout
  }
}

// 编辑时回显已有图片（借 C 端公开详情接口，失败则从空开始）
async function loadImages(id) {
  try {
    const data = await getSellDetail(id)
    const imgs = (data && (data.images || data.imageList)) || []
    form.images = imgs.length
      ? imgs.map((i, idx) => ({ url: i.url || '', imgType: Number(i.imgType ?? i.img_type ?? 1), sort: i.sort ?? idx }))
      : []
  } catch (e) {
    form.images = []
  }
}

// 挂载即初始化（弹窗 destroy-on-close 每次打开会重新挂载，页面进入亦如此）
onMounted(async () => {
  communityLoading.value = true
  try {
    const data = await getCommunityList({ page: 1, size: 1000 })
    communityList.value = unwrapPage(data).list
  } finally {
    communityLoading.value = false
  }
  if (isEdit.value) {
    const h = props.house
    Object.assign(form, {
      communityId: h.communityId ?? null,
      unitId: null,
      title: h.title || '',
      layout: h.layout || '',
      area: h.area !== null && h.area !== undefined ? Number(h.area) : undefined,
      orientation: h.orientation || '',
      floorInfo: h.floorInfo || h.floor_info || '',
      totalPrice: h.totalPrice !== null && h.totalPrice !== undefined ? Number(h.totalPrice) : undefined,
      decoration: h.decoration || '',
      tags: h.tags ? String(h.tags).split(',').filter(Boolean) : []
    })
    if (form.communityId) {
      await loadUnits(form.communityId)
      form.unitId = h.unitId ?? h.unit_id ?? null
    }
    await loadImages(h.id)
  }
})

async function submit() {
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  const payload = {
    unitId: form.unitId,
    communityId: form.communityId,
    title: form.title,
    layout: form.layout,
    area: form.area,
    orientation: form.orientation,
    floorInfo: form.floorInfo,
    totalPrice: form.totalPrice,
    decoration: form.decoration,
    tags: (form.tags || []).join(','),
    images: form.images
      .filter((i) => i.url)
      .map((i, idx) => ({ url: i.url, imgType: i.imgType ?? 1, sort: i.sort ?? idx }))
  }
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateSell(props.house.id, payload)
    } else {
      await createSell(payload)
    }
    ElMessage.success('保存成功')
    emit('saved')
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="less" scoped>
.image-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;

  .img-url {
    flex: 1;
  }
}

.form-actions {
  margin-top: 16px;
  text-align: right;
}
</style>
"""

rent_content = """<template>
  <!-- 出租房源表单主体：被 RentForm（弹窗，编辑用）与 RentFill（独立页面，填报用）复用 -->
  <div class="rent-form-body">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
      <el-divider content-position="left">租赁方式</el-divider>
      <el-row :gutter="16">
        <el-col :span="24">
          <el-form-item label="租赁方式" prop="rentType">
            <el-radio-group v-model="form.rentType">
              <el-radio :value="1">整租</el-radio>
              <el-radio :value="2">合租</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
      </el-row>

      <template v-if="form.rentType === 2">
        <el-divider content-position="left">房间信息</el-divider>
        <div v-for="(room, idx) in form.rooms" :key="idx" class="room-row">
          <el-row :gutter="12">
            <el-col :span="6">
              <el-form-item :label="`房间${idx + 1}`" label-width="60px">
                <el-input v-model="room.name" maxlength="32" placeholder="如：主卧" />
              </el-form-item>
            </el-col>
            <el-col :span="5">
              <el-form-item label="面积" label-width="50px">
                <el-input-number v-model="room.area" :min="0" :precision="2" :step="1" controls-position="right" style="width: 100%" />
              </el-form-item>
            </el-col>
            <el-col :span="5">
              <el-form-item label="租金" label-width="50px">
                <el-input-number v-model="room.rent" :min="0" :step="100" controls-position="right" style="width: 100%" />
              </el-form-item>
            </el-col>
            <el-col :span="5">
              <el-form-item label="押金" label-width="50px">
                <el-select v-model="room.deposit" clearable placeholder="押金" style="width: 100%">
                  <el-option v-for="d in depositOptions" :key="d" :label="d" :value="d" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="3" style="text-align: right">
              <el-button type="danger" link @click="removeRoom(idx)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </el-col>
          </el-row>
          <el-row :gutter="12">
            <el-col :span="8">
              <el-form-item label="朝向" label-width="60px">
                <el-select v-model="room.orientation" clearable placeholder="朝向" style="width: 100%">
                  <el-option v-for="o in orientationOptions" :key="o" :label="o" :value="o" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="16">
              <el-form-item label="设施/标签" label-width="60px">
                <el-input v-model="room.tags" maxlength="128" placeholder="如：独立卫浴、朝南、带阳台" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="12">
            <el-col :span="24">
              <el-form-item label="房间图片" label-width="60px">
                <ImageUpload v-model="room.images" />
              </el-form-item>
            </el-col>
          </el-row>
        </div>
        <el-button type="primary" plain size="small" @click="addRoom">
          <el-icon><Plus /></el-icon>添加房间
        </el-button>
      </template>

      <el-divider content-position="left">户室选择</el-divider>
      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="所属小区" prop="communityId">
            <el-select
              v-model="form.communityId"
              filterable
              placeholder="请选择小区"
              style="width: 100%"
              :loading="communityLoading"
              @change="onCommunityChange"
            >
              <el-option v-for="c in communityList" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="楼栋户室" prop="unitId">
            <el-tree-select
              v-model="form.unitId"
              :data="unitTree"
              node-key="value"
              :props="treeProps"
              check-strictly
              :render-after-expand="false"
              :loading="unitLoading"
              placeholder="从楼栋户室树选择户室"
              style="width: 100%"
              @change="onUnitChange"
            />
          </el-form-item>
        </el-col>
      </el-row>

      <el-divider content-position="left">基本信息</el-divider>
      <el-row :gutter="16">
        <el-col :span="24">
          <el-form-item label="房源标题" prop="title">
            <el-input v-model="form.title" maxlength="128" show-word-limit placeholder="如：精装两居室，拎包入住，近地铁" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="户型" prop="layout">
            <el-input v-model="form.layout" maxlength="32" placeholder="如：2室1厅" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="建筑面积" prop="area">
            <el-input-number v-model="form.area" :min="0" :precision="2" :step="1" controls-position="right" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="朝向">
            <el-select v-model="form.orientation" clearable placeholder="请选择朝向" style="width: 100%">
              <el-option v-for="o in orientationOptions" :key="o" :label="o" :value="o" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="楼层信息">
            <el-input v-model="form.floorInfo" maxlength="16" placeholder="如：高楼层/共28层" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="租金(元/月)" prop="rentPrice">
            <el-input-number v-model="form.rentPrice" :min="0" :step="100" controls-position="right" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12" v-if="form.rentType === 1">
          <el-form-item label="押金方式">
            <el-select v-model="form.deposit" filterable allow-create default-first-option clearable placeholder="如：押一付三" style="width: 100%">
              <el-option v-for="d in depositOptions" :key="d" :label="d" :value="d" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="装修情况">
            <el-select v-model="form.decoration" clearable placeholder="请选择装修" style="width: 100%">
              <el-option v-for="d in decorationOptions" :key="d" :label="d" :value="d" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="房源标签">
            <el-select
              v-model="form.tags"
              multiple
              filterable
              allow-create
              default-first-option
              :reserve-keyword="false"
              placeholder="选择或输入标签，回车创建"
              style="width: 100%"
            >
              <el-option v-for="t in tagOptions" :key="t" :label="t" :value="t" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <el-divider content-position="left">房源图片</el-divider>
      <ImageUpload v-model="form.images" />
      <div class="form-tip">点击 + 上传图片，支持缩略图预览。</div>

      <div class="form-actions">
        <el-button @click="emit('cancel')">取 消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保 存</el-button>
      </div>
    </el-form>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Delete, Plus } from '@element-plus/icons-vue'
import ImageUpload from '../../../components/ImageUpload.vue'
import {
  getCommunityList,
  getCommunityUnits,
  createRent,
  updateRent,
  getRentDetail
} from '../../../api/index.js'
import { imgTypeMap, unwrapPage } from '../../../utils/format.js'

const props = defineProps({
  house: { type: Object, default: null }
})
const emit = defineEmits(['saved', 'cancel'])

const isEdit = computed(() => !!(props.house && props.house.id))

const formRef = ref()
const submitting = ref(false)
const communityLoading = ref(false)
const unitLoading = ref(false)
const communityList = ref([])
const unitTree = ref([])
const unitMap = ref({})

const treeProps = { label: 'label', children: 'children', disabled: 'disabled' }

const orientationOptions = ['东', '南', '西', '北', '东南', '东北', '西南', '西北', '南北通透', '东西通透']
const decorationOptions = ['毛坯', '简装', '精装', '豪装']
const depositOptions = ['押一付一', '押一付二', '押一付三', '押二付一', '半年付', '年付']
const tagOptions = ['近地铁', '拎包入住', '精装修', '电梯房', '随时看房', '采光好', '可短租', '独立卫浴']

function emptyForm() {
  return {
    communityId: null,
    unitId: null,
    title: '',
    layout: '',
    area: undefined,
    orientation: '',
    floorInfo: '',
    rentPrice: undefined,
    deposit: '',
    rentType: 1,
    decoration: '',
    tags: [],
    rooms: [],
    images: []
  }
}

const form = reactive(emptyForm())

const rules = {
  communityId: [{ required: true, message: '请选择小区', trigger: 'change' }],
  unitId: [{ required: true, message: '请选择楼栋户室', trigger: 'change' }],
  title: [{ required: true, message: '请输入房源标题', trigger: 'blur' }],
  layout: [{ required: true, message: '请输入户型', trigger: 'blur' }],
  area: [{ required: true, message: '请输入建筑面积', trigger: 'blur' }],
  rentPrice: [{ required: true, message: '请输入租金', trigger: 'blur' }],
  rentType: [{ required: true, message: '请选择租赁方式', trigger: 'change' }]
}

function emptyRoom() {
  return { name: '', area: undefined, rent: undefined, deposit: '', orientation: '', tags: '', images: [] }
}

function addRoom() {
  form.rooms.push(emptyRoom())
}

function removeRoom(idx) {
  form.rooms.splice(idx, 1)
}

function parseRooms(rooms) {
  if (!rooms) return []
  try {
    const parsed = typeof rooms === 'string' ? JSON.parse(rooms) : rooms
    return Array.isArray(parsed) ? parsed : []
  } catch (e) {
    return []
  }
}

async function loadUnits(communityId) {
  unitTree.value = []
  unitMap.value = {}
  if (!communityId) return
  unitLoading.value = true
  try {
    const data = await getCommunityUnits(communityId)
    const list = Array.isArray(data) ? data : (data && data.buildings) || (data && data.list) || []
    const tree = []
    const map = {}
    list.forEach((b) => {
      const buildingNo = b.buildingNo ?? b.building_no ?? b.name ?? b.id
      const units = b.units || b.children || []
      const node = { value: `b_${b.id}`, label: `${buildingNo}栋`, disabled: true, children: [] }
      units.forEach((u) => {
        const unitNo = u.unitNo ?? u.unit_no ?? u.name ?? u.id
        node.children.push({
          value: u.id,
          label: `${unitNo}（${u.area ?? '-'}㎡ ${u.layout || ''}）`,
          area: u.area,
          layout: u.layout
        })
        map[u.id] = u
      })
      tree.push(node)
    })
    unitTree.value = tree
    unitMap.value = map
  } finally {
    unitLoading.value = false
  }
}

function onCommunityChange(val) {
  form.unitId = null
  loadUnits(val)
}

function onUnitChange(val) {
  const u = unitMap.value[val]
  if (u) {
    if (u.area !== null && u.area !== undefined) form.area = Number(u.area)
    if (u.layout) form.layout = u.layout
  }
}

async function loadImages(id) {
  try {
    const data = await getRentDetail(id)
    const imgs = (data && (data.images || data.imageList)) || []
    form.images = imgs.length
      ? imgs.map((i, idx) => ({ url: i.url || '', imgType: Number(i.imgType ?? i.img_type ?? 1), sort: i.sort ?? idx }))
      : []
  } catch (e) {
    form.images = []
  }
}

// 挂载即初始化（弹窗 destroy-on-close 每次打开会重新挂载，页面进入亦如此）
onMounted(async () => {
  communityLoading.value = true
  try {
    const data = await getCommunityList({ page: 1, size: 1000 })
    communityList.value = unwrapPage(data).list
  } finally {
    communityLoading.value = false
  }
  if (isEdit.value) {
    const h = props.house
    Object.assign(form, {
      communityId: h.communityId ?? null,
      unitId: null,
      title: h.title || '',
      layout: h.layout || '',
      area: h.area !== null && h.area !== undefined ? Number(h.area) : undefined,
      orientation: h.orientation || '',
      floorInfo: h.floorInfo || h.floor_info || '',
      rentPrice: h.rentPrice !== null && h.rentPrice !== undefined ? Number(h.rentPrice) : undefined,
      deposit: h.deposit || '',
      rentType: h.rentType ?? h.rent_type ?? 1,
      decoration: h.decoration || '',
      tags: h.tags ? String(h.tags).split(',').filter(Boolean) : [],
      rooms: parseRooms(h.rooms)
    })
    if (form.communityId) {
      await loadUnits(form.communityId)
      form.unitId = h.unitId ?? h.unit_id ?? null
    }
    await loadImages(h.id)
  }
})

async function submit() {
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  const rooms = form.rentType === 2 && form.rooms && form.rooms.length
    ? form.rooms
        .filter((r) => r.name || r.area || r.rent || r.deposit || (r.images && r.images.length))
        .map((r, idx) => ({
          name: r.name,
          area: r.area,
          rent: r.rent,
          deposit: r.deposit,
          orientation: r.orientation,
          tags: r.tags,
          images: (r.images || [])
            .filter((img) => (typeof img === 'string' ? img : img.url))
            .map((img, i) => (typeof img === 'string' ? { url: img, imgType: 1, sort: i } : { url: img.url, imgType: img.imgType ?? 1, sort: img.sort ?? i }))
        }))
    : null
  const payload = {
    unitId: form.unitId,
    communityId: form.communityId,
    title: form.title,
    layout: form.layout,
    area: form.area,
    orientation: form.orientation,
    floorInfo: form.floorInfo,
    rentPrice: form.rentPrice,
    deposit: form.deposit,
    rentType: form.rentType,
    decoration: form.decoration,
    tags: (form.tags || []).join(','),
    rooms: rooms ? JSON.stringify(rooms) : null,
    images: form.images
      .filter((i) => i.url)
      .map((i, idx) => ({ url: i.url, imgType: i.imgType ?? 1, sort: i.sort ?? idx }))
  }
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateRent(props.house.id, payload)
    } else {
      await createRent(payload)
    }
    ElMessage.success('保存成功')
    emit('saved')
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="less" scoped>
.image-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;

  .img-url {
    flex: 1;
  }
}

.room-row {
  border: 1px solid var(--pj-border-color);
  border-radius: var(--pj-radius);
  padding: 12px 16px;
  margin-bottom: 12px;
}

.form-actions {
  margin-top: 16px;
  text-align: right;
}
</style>
"""

(base / 'SellFormBody.vue').write_text(sell_content, encoding='utf-8')
(base / 'RentFormBody.vue').write_text(rent_content, encoding='utf-8')
print('rewrote SellFormBody.vue and RentFormBody.vue')
