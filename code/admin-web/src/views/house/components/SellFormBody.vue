<template>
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

      <el-divider content-position="left">户室图片</el-divider>
      <ImageUpload v-model="form.images" />
      <div class="form-tip">点击 + 上传户室相关图片，支持缩略图预览。</div>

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
          label: `${u.unit ? u.unit + ' ' : ''}${unitNo}（${u.area ?? '-'}㎡ ${u.layout || ''}）`,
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
