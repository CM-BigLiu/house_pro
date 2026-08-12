<template>
  <div class="page-wrap">
    <div class="page-card">
      <div class="table-toolbar">
        <div class="filters">
          <el-select v-model="query.status" placeholder="审核状态" clearable style="width: 140px" @change="onSearch">
            <el-option v-for="(v, k) in surveyStatusMap" :key="k" :label="v.text" :value="Number(k)" />
          </el-select>
          <el-button type="primary" @click="onSearch">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="onReset">重置</el-button>
        </div>
        <el-button type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon>提交实勘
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
        <el-table-column label="实勘人" width="110">
          <template #default="{ row }">{{ row.agentName || row.agent_name || row.agentId || row.agent_id || '-' }}</template>
        </el-table-column>
        <el-table-column label="实勘内容" min-width="220" show-overflow-tooltip>
          <template #default="{ row }">{{ row.content || '-' }}</template>
        </el-table-column>
        <el-table-column label="实拍图" width="110">
          <template #default="{ row }">
            <el-image
              v-if="splitImages(row.images).length"
              :src="splitImages(row.images)[0]"
              :preview-src-list="splitImages(row.images)"
              preview-teleported
              fit="cover"
              style="width: 56px; height: 40px; border-radius: 4px"
            />
            <span v-else>-</span>
            <span v-if="splitImages(row.images).length > 1" class="img-count">共{{ splitImages(row.images).length }}张</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusOf(row).type" size="small">{{ statusOf(row).text }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="提交时间" width="160">
          <template #default="{ row }">{{ row.createTime || row.create_time || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 0 && isAdminRole">
              <el-button type="success" link size="small" @click="audit(row, 1)">通过</el-button>
              <el-button type="danger" link size="small" @click="audit(row, 2)">驳回</el-button>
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

    <!-- 提交实勘弹窗 -->
    <el-dialog v-model="formVisible" title="提交实勘报告" width="600px" :close-on-click-modal="false" destroy-on-close>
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
          <div class="form-tip">请先选择房源类型，再选择对应房源。</div>
        </el-form-item>
        <el-form-item label="实勘内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="4"
            maxlength="500"
            show-word-limit
            placeholder="实测户型、面积、朝向、装修、采光等核验结果"
          />
        </el-form-item>
        <el-form-item label="实拍图片">
          <div class="img-editor">
            <div v-for="(url, idx) in form.imageList" :key="idx" class="image-row">
              <el-input v-model="form.imageList[idx]" maxlength="255" placeholder="图片 URL" class="img-url" />
              <el-button type="danger" link @click="form.imageList.splice(idx, 1)">
                <el-icon><Delete /></el-icon>删除
              </el-button>
            </div>
            <el-button type="primary" plain size="small" @click="form.imageList.push('')">
              <el-icon><Plus /></el-icon>添加图片
            </el-button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取 消</el-button>
        <el-button type="primary" :loading="saving" @click="save">提 交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus, Delete } from '@element-plus/icons-vue'
import { getSurveyList, createSurvey, auditSurvey, getSellOptions, getRentOptions } from '../../api/index.js'
import { surveyStatusMap, houseTypeMap, unwrapPage } from '../../utils/format.js'
import { isAdmin } from '../../utils/auth.js'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10, status: '' })

const formVisible = ref(false)
const saving = ref(false)
const formRef = ref()
const form = reactive({ houseType: 1, houseId: undefined, content: '', imageList: [] })
const houseOptions = ref([])

const rules = {
  houseType: [{ required: true, message: '请选择房源类型', trigger: 'change' }],
  houseId: [{ required: true, message: '请选择房源', trigger: 'change' }],
  content: [{ required: true, message: '请输入实勘内容', trigger: 'blur' }]
}

const isAdminRole = isAdmin()

function statusOf(row) {
  return surveyStatusMap[row.status] || { text: `状态${row.status}`, type: 'info' }
}

function houseTypeOf(row) {
  return houseTypeMap[row.houseType ?? row.house_type] || { text: '房源', type: 'info' }
}

function splitImages(images) {
  return images ? String(images).split(',').filter(Boolean) : []
}

async function load() {
  loading.value = true
  try {
    const params = { page: query.page, size: query.size }
    if (query.status !== '' && query.status !== null && query.status !== undefined) params.status = query.status
    const data = await getSurveyList(params)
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

function openCreate() {
  Object.assign(form, { houseType: 1, houseId: undefined, content: '', imageList: [''] })
  loadHouseOptions()
  formVisible.value = true
}

// POST /api/admin/survey {houseType, houseId, content, images}
async function save() {
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  saving.value = true
  try {
    await createSurvey({
      houseType: form.houseType,
      houseId: form.houseId,
      content: form.content,
      images: form.imageList.filter(Boolean).join(',')
    })
    ElMessage.success('实勘报告已提交，等待管理员审核')
    formVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

// PUT /api/admin/survey/{id}/audit {status}（仅 admin）
async function audit(row, status) {
  const text = status === 1 ? '通过' : '驳回'
  try {
    await ElMessageBox.confirm(`确认${text}实勘报告 #${row.id}？`, '审核确认', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  await auditSurvey(row.id, status)
  ElMessage.success(`已${text}`)
  load()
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
.type-tag {
  margin-right: 4px;
}

.img-count {
  display: inline-block;
  margin-left: 6px;
  font-size: 12px;
  color: var(--pj-text-aux);
}

.img-editor {
  width: 100%;
}

.image-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;

  .img-url {
    flex: 1;
  }
}
</style>
