<template>
  <div class="page-wrap">
    <el-tabs v-model="activeTab" class="attendance-tabs">
      <!-- ================= 考勤记录 ================= -->
      <el-tab-pane :label="isAdminRole ? '考勤列表' : '我的考勤'" name="record">
        <!-- 打卡区 -->
        <div class="page-card check-card">
          <div class="check-info">
            <div class="today">{{ todayText }}</div>
            <div class="today-status" v-if="myAgentId">
              <template v-if="todayRecord">
                <el-tag :type="statusOf(todayRecord).type" size="small">{{ statusOf(todayRecord).text }}</el-tag>
                <span>上班 {{ checkInOf(todayRecord) }}</span>
                <span>下班 {{ checkOutOf(todayRecord) }}</span>
              </template>
              <span v-else class="no-record">今日暂未打卡</span>
            </div>
            <div class="today-status" v-else>
              <span class="no-record">当前账号未关联经纪人，无法打卡</span>
            </div>
          </div>
          <div class="check-actions" v-if="myAgentId">
            <el-button
              type="primary"
              size="large"
              :loading="checkingIn"
              :disabled="!!(todayRecord && (todayRecord.checkIn || todayRecord.check_in))"
              @click="doCheckIn"
            >
              <el-icon><Clock /></el-icon>上班卡
            </el-button>
            <el-button
              type="success"
              size="large"
              :loading="checkingOut"
              :disabled="!!(todayRecord && (todayRecord.checkOut || todayRecord.check_out))"
              @click="doCheckOut"
            >
              <el-icon><Clock /></el-icon>下班卡
            </el-button>
          </div>
        </div>

        <!-- 月度统计卡：GET /api/admin/attendance/stats -->
        <div class="stat-row" v-loading="statsLoading">
          <div v-for="c in statCards" :key="c.key" class="stat-card">
            <div class="stat-value" :style="{ color: c.color }">{{ stats[c.key] ?? 0 }}</div>
            <div class="stat-label">{{ c.label }}</div>
          </div>
        </div>

        <!-- 考勤列表 -->
        <div class="page-card">
          <div class="table-toolbar">
            <div class="filters">
              <el-date-picker
                v-model="query.month"
                type="month"
                value-format="YYYY-MM"
                :clearable="false"
                placeholder="选择月份"
                style="width: 140px"
                @change="onMonthChange"
              />
              <template v-if="isAdminRole">
                <el-input-number
                  v-model="query.agentId"
                  :min="1"
                  controls-position="right"
                  placeholder="经纪人 ID（留空查全部）"
                  style="width: 200px"
                  @change="onSearch"
                />
              </template>
              <el-button type="primary" @click="onSearch">
                <el-icon><Search /></el-icon>查询
              </el-button>
            </div>
          </div>

          <el-table :data="list" v-loading="loading" border stripe>
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column v-if="isAdminRole" label="经纪人" width="110">
              <template #default="{ row }">{{ row.agentName || row.agent_name || row.agentId || row.agent_id }}</template>
            </el-table-column>
            <el-table-column label="日期" width="120">
              <template #default="{ row }">{{ row.workDate || row.work_date || '-' }}</template>
            </el-table-column>
            <el-table-column label="上班打卡" width="160">
              <template #default="{ row }">{{ checkInOf(row) }}</template>
            </el-table-column>
            <el-table-column label="下班打卡" width="160">
              <template #default="{ row }">{{ checkOutOf(row) }}</template>
            </el-table-column>
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="statusOf(row).type" size="small">{{ statusOf(row).text }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" min-width="140" show-overflow-tooltip>
              <template #default="{ row }">{{ row.remark || '-' }}</template>
            </el-table-column>
            <el-table-column v-if="isAdminRole" label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="openMark(row)">标记</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pager">
            <el-pagination
              background
              layout="total, prev, pager, next"
              :total="total"
              v-model:current-page="query.page"
              v-model:page-size="query.size"
              @current-change="load"
            />
          </div>
        </div>
      </el-tab-pane>

      <!-- ================= 请假管理 ================= -->
      <el-tab-pane label="请假管理" name="leave">
        <div class="page-card">
          <div class="table-toolbar">
            <div class="filters">
              <el-select v-model="leaveQuery.status" placeholder="审批状态" clearable style="width: 130px" @change="onLeaveSearch">
                <el-option v-for="(v, k) in leaveStatusMap" :key="k" :label="v.text" :value="Number(k)" />
              </el-select>
              <el-button type="primary" @click="onLeaveSearch">
                <el-icon><Search /></el-icon>查询
              </el-button>
              <el-button @click="onLeaveReset">重置</el-button>
            </div>
            <el-button type="primary" @click="openLeaveCreate">
              <el-icon><Plus /></el-icon>申请请假
            </el-button>
          </div>

          <el-table :data="leaveList" v-loading="leaveLoading" border stripe>
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column label="申请人" width="110">
              <template #default="{ row }">{{ row.agentName || row.agent_name || row.agentId || row.agent_id }}</template>
            </el-table-column>
            <el-table-column label="类型" width="90">
              <template #default="{ row }">{{ row.leaveType || row.leave_type || '-' }}</template>
            </el-table-column>
            <el-table-column label="开始时间" width="160">
              <template #default="{ row }">{{ row.startTime || row.start_time || '-' }}</template>
            </el-table-column>
            <el-table-column label="结束时间" width="160">
              <template #default="{ row }">{{ row.endTime || row.end_time || '-' }}</template>
            </el-table-column>
            <el-table-column prop="reason" label="事由" min-width="160" show-overflow-tooltip>
              <template #default="{ row }">{{ row.reason || '-' }}</template>
            </el-table-column>
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="leaveStatusOf(row).type" size="small">{{ leaveStatusOf(row).text }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="审批人" width="100">
              <template #default="{ row }">{{ row.auditor || '-' }}</template>
            </el-table-column>
            <el-table-column v-if="isAdminRole" label="操作" width="130" fixed="right">
              <template #default="{ row }">
                <template v-if="row.status === 0">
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
              :total="leaveTotal"
              v-model:current-page="leaveQuery.page"
              v-model:page-size="leaveQuery.size"
              :page-sizes="[10, 20, 50]"
              @size-change="loadLeave"
              @current-change="loadLeave"
            />
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 管理员标记弹窗：PUT /api/admin/attendance/{id}/status -->
    <el-dialog v-model="markVisible" title="标记考勤状态" width="420px" :close-on-click-modal="false">
      <el-radio-group v-model="markForm.status">
        <el-radio :value="0">正常</el-radio>
        <el-radio :value="3">旷工</el-radio>
        <el-radio :value="5">休息</el-radio>
      </el-radio-group>
      <el-input v-model="markForm.remark" maxlength="255" placeholder="备注（可选）" style="margin-top: 16px" />
      <template #footer>
        <el-button @click="markVisible = false">取 消</el-button>
        <el-button type="primary" :loading="markSaving" @click="saveMark">确 定</el-button>
      </template>
    </el-dialog>

    <!-- 申请请假弹窗：POST /api/admin/leave -->
    <el-dialog v-model="leaveFormVisible" title="申请请假" width="520px" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="leaveFormRef" :model="leaveForm" :rules="leaveRules" label-width="96px">
        <el-form-item label="请假类型" prop="leaveType">
          <el-select v-model="leaveForm.leaveType" placeholder="请选择类型" style="width: 100%">
            <el-option v-for="t in leaveTypeOptions" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="起止时间" prop="range">
          <el-date-picker
            v-model="leaveForm.range"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="事由" prop="reason">
          <el-input v-model="leaveForm.reason" type="textarea" :rows="3" maxlength="255" show-word-limit placeholder="请假事由" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="leaveFormVisible = false">取 消</el-button>
        <el-button type="primary" :loading="leaveSaving" @click="saveLeave">提 交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus, Clock } from '@element-plus/icons-vue'
import {
  attendanceCheckIn,
  attendanceCheckOut,
  getAttendanceList,
  markAttendanceStatus,
  getAttendanceStats,
  getLeaveList,
  createLeave,
  auditLeave
} from '../../api/index.js'
import { attendanceStatusMap, leaveStatusMap, unwrapPage } from '../../utils/format.js'
import { getAdminInfo, isAdmin } from '../../utils/auth.js'

const isAdminRole = isAdmin()
const myAgentId = getAdminInfo().agentId || null

const activeTab = ref('record')

function pad(n) {
  return String(n).padStart(2, '0')
}
function todayStr() {
  const d = new Date()
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
}
function currentMonth() {
  return todayStr().slice(0, 7)
}

const todayText = computed(() => {
  const weeks = ['日', '一', '二', '三', '四', '五', '六']
  const d = new Date()
  return `${todayStr()} 星期${weeks[d.getDay()]}`
})

// ---------- 打卡区 ----------
const todayRecord = ref(null)
const checkingIn = ref(false)
const checkingOut = ref(false)

function checkInOf(row) {
  return row.checkIn || row.check_in || '未打卡'
}
function checkOutOf(row) {
  return row.checkOut || row.check_out || '未打卡'
}

// 今日打卡状态：查本月本人记录，匹配当天
async function loadToday() {
  if (!myAgentId) return
  try {
    const data = await getAttendanceList({ month: currentMonth(), agentId: myAgentId, page: 1, size: 31 })
    const { list } = unwrapPage(data)
    todayRecord.value = list.find((r) => (r.workDate || r.work_date) === todayStr()) || null
  } catch (e) {
    // 今日状态查询失败不阻断页面
  }
}

// POST /api/admin/attendance/check-in（9:30 后后端记 1 迟到；重复打卡返回已有记录）
async function doCheckIn() {
  checkingIn.value = true
  try {
    await attendanceCheckIn()
    ElMessage.success('上班打卡成功')
    await loadToday()
    load()
    loadStats()
  } finally {
    checkingIn.value = false
  }
}

// POST /api/admin/attendance/check-out（17:30 前且正常则后端记 2 早退）
async function doCheckOut() {
  checkingOut.value = true
  try {
    await attendanceCheckOut()
    ElMessage.success('下班打卡成功')
    await loadToday()
    load()
    loadStats()
  } finally {
    checkingOut.value = false
  }
}

// ---------- 月度统计 ----------
const statsLoading = ref(false)
const stats = ref({})
const statCards = [
  { key: 'normal', label: '正常(天)', color: 'var(--pj-success)' },
  { key: 'late', label: '迟到(天)', color: 'var(--pj-warning)' },
  { key: 'early', label: '早退(天)', color: 'var(--pj-warning)' },
  { key: 'leave', label: '请假(天)', color: 'var(--pj-info)' },
  { key: 'rest', label: '休息(天)', color: 'var(--pj-text-aux)' },
  { key: 'absent', label: '旷工(天)', color: 'var(--pj-error)' }
]

async function loadStats() {
  statsLoading.value = true
  try {
    const params = { month: query.month }
    if (isAdminRole && query.agentId) params.agentId = query.agentId
    stats.value = (await getAttendanceStats(params)) || {}
  } finally {
    statsLoading.value = false
  }
}

// ---------- 考勤列表 ----------
const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ month: currentMonth(), agentId: undefined, page: 1, size: 31 })

function statusOf(row) {
  return attendanceStatusMap[row.status] || { text: `状态${row.status}`, type: 'info' }
}

async function load() {
  loading.value = true
  try {
    const params = { month: query.month, page: query.page, size: query.size }
    if (isAdminRole && query.agentId) params.agentId = query.agentId
    const data = await getAttendanceList(params)
    const page = unwrapPage(data)
    list.value = page.list
    total.value = page.total
  } finally {
    loading.value = false
  }
}

function onMonthChange() {
  query.page = 1
  load()
  loadStats()
}

function onSearch() {
  query.page = 1
  load()
  loadStats()
}

// ---------- 管理员标记 ----------
const markVisible = ref(false)
const markSaving = ref(false)
const markRow = ref(null)
const markForm = reactive({ status: 0, remark: '' })

function openMark(row) {
  markRow.value = row
  markForm.status = [0, 3, 5].includes(row.status) ? row.status : 0
  markForm.remark = row.remark || ''
  markVisible.value = true
}

async function saveMark() {
  markSaving.value = true
  try {
    await markAttendanceStatus(markRow.value.id, { status: markForm.status, remark: markForm.remark })
    ElMessage.success('标记成功')
    markVisible.value = false
    load()
    loadStats()
  } finally {
    markSaving.value = false
  }
}

// ---------- 请假管理 ----------
const leaveLoading = ref(false)
const leaveList = ref([])
const leaveTotal = ref(0)
const leaveQuery = reactive({ page: 1, size: 10, status: '' })
const leaveTypeOptions = ['事假', '病假', '年假', '其他']

function leaveStatusOf(row) {
  return leaveStatusMap[row.status] || { text: `状态${row.status}`, type: 'info' }
}

async function loadLeave() {
  leaveLoading.value = true
  try {
    const params = { page: leaveQuery.page, size: leaveQuery.size }
    if (leaveQuery.status !== '' && leaveQuery.status !== null && leaveQuery.status !== undefined) {
      params.status = leaveQuery.status
    }
    const data = await getLeaveList(params)
    const page = unwrapPage(data)
    leaveList.value = page.list
    leaveTotal.value = page.total
  } finally {
    leaveLoading.value = false
  }
}

function onLeaveSearch() {
  leaveQuery.page = 1
  loadLeave()
}

function onLeaveReset() {
  leaveQuery.status = ''
  leaveQuery.page = 1
  loadLeave()
}

// 申请请假
const leaveFormVisible = ref(false)
const leaveSaving = ref(false)
const leaveFormRef = ref()
const leaveForm = reactive({ leaveType: '', range: null, reason: '' })

const leaveRules = {
  leaveType: [{ required: true, message: '请选择请假类型', trigger: 'change' }],
  range: [{ required: true, message: '请选择起止时间', trigger: 'change' }],
  reason: [{ required: true, message: '请输入请假事由', trigger: 'blur' }]
}

function openLeaveCreate() {
  Object.assign(leaveForm, { leaveType: '', range: null, reason: '' })
  leaveFormVisible.value = true
}

async function saveLeave() {
  try {
    await leaveFormRef.value.validate()
  } catch (e) {
    return
  }
  leaveSaving.value = true
  try {
    await createLeave({
      leaveType: leaveForm.leaveType,
      startTime: leaveForm.range[0],
      endTime: leaveForm.range[1],
      reason: leaveForm.reason
    })
    ElMessage.success('请假申请已提交')
    leaveFormVisible.value = false
    loadLeave()
  } finally {
    leaveSaving.value = false
  }
}

// PUT /api/admin/leave/{id}/audit {status}（admin）
async function audit(row, status) {
  const text = status === 1 ? '通过' : '驳回'
  try {
    await ElMessageBox.confirm(
      `确认${text}该请假申请（#${row.id}）？${status === 1 ? '批准后对应日期考勤将置为请假。' : ''}`,
      '审批确认',
      { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }
  await auditLeave(row.id, status)
  ElMessage.success(`已${text}`)
  loadLeave()
  load()
  loadStats()
}

onMounted(() => {
  loadToday()
  load()
  loadStats()
  loadLeave()
})
</script>

<style lang="less" scoped>
.attendance-tabs {
  background: var(--pj-bg-card);
  border: 1px solid var(--pj-border-color);
  border-radius: var(--pj-radius);
  padding: 4px var(--pj-card-padding) 0;

  :deep(.el-tabs__content) {
    padding-bottom: var(--pj-card-padding);
  }

  :deep(.el-tabs__header) {
    margin-bottom: 16px;
  }
}

.check-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 16px;
  margin-bottom: 24px;

  .today {
    font-size: 16px;
    font-weight: 600;
    color: var(--pj-text-title);
  }

  .today-status {
    margin-top: 8px;
    display: flex;
    align-items: center;
    gap: 12px;
    color: var(--pj-text-body);
    font-size: 13px;

    .no-record {
      color: var(--pj-text-aux);
    }
  }
}

.stat-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  background: var(--pj-bg-card);
  border: 1px solid var(--pj-border-color);
  border-radius: var(--pj-radius);
  padding: 16px var(--pj-card-padding);
  text-align: center;

  .stat-value {
    font-size: 24px;
    font-weight: 600;
    line-height: 1.2;
  }

  .stat-label {
    margin-top: 6px;
    font-size: 13px;
    color: var(--pj-text-aux);
  }
}
</style>
