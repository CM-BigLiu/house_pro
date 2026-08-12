<template>
  <el-dialog
    :model-value="visible"
    title="预约看房"
    width="460px"
    :close-on-click-modal="false"
    @update:model-value="onUpdate"
    @closed="reset"
  >
    <div class="appt-house" v-if="houseTitle">预约房源：{{ houseTitle }}</div>
    <el-form label-width="84px" style="margin-top: 12px;">
      <el-form-item label="看房时间" required>
        <el-date-picker
          v-model="form.appointTime"
          type="datetime"
          placeholder="选择看房时间"
          value-format="YYYY-MM-DD HH:mm:ss"
          :disabled-date="disabledDate"
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="备注">
        <el-input
          v-model="form.remark"
          type="textarea"
          :rows="3"
          maxlength="200"
          show-word-limit
          placeholder="选填，如方便的时间段、同行人数等"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="close">取 消</el-button>
      <el-button type="primary" :loading="submitting" @click="submit">提交预约</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createAppointment } from '@/api'
import { isLogin } from '@/store'

const props = defineProps({
  visible: { type: Boolean, default: false },
  houseType: { type: Number, required: true }, // 1 出售 2 出租（约定 house_type）
  houseId: { type: [Number, String], required: true },
  houseTitle: { type: String, default: '' }
})
const emit = defineEmits(['update:visible', 'success'])

const route = useRoute()
const router = useRouter()
const submitting = ref(false)
const form = reactive({ appointTime: '', remark: '' })

// 只能选择今天及以后的时间
const disabledDate = (d) => d.getTime() < Date.now() - 24 * 3600 * 1000

function onUpdate(v) { emit('update:visible', v) }
function close() { emit('update:visible', false) }
function reset() { form.appointTime = ''; form.remark = '' }

async function submit() {
  if (!isLogin.value) {
    ElMessage.warning('请先登录后再预约看房')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  if (!form.appointTime) {
    ElMessage.warning('请选择看房时间')
    return
  }
  submitting.value = true
  try {
    // appoint_time 格式 yyyy-MM-dd HH:mm:ss（约定第 1 节），由 value-format 直接产出
    await createAppointment({
      houseType: props.houseType,
      houseId: Number(props.houseId),
      appointTime: form.appointTime,
      remark: form.remark
    })
    ElMessage.success('预约成功，经纪人将尽快与您联系')
    emit('success')
    close()
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.appt-house { color: var(--text-sub); background: #f7f8f9; border-radius: 4px; padding: 8px 12px; font-size: 13px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
</style>
