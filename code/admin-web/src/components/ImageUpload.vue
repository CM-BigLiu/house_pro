<template>
  <div class="image-upload">
    <el-upload
      :action="uploadAction"
      :headers="headers"
      :file-list="fileList"
      list-type="picture-card"
      :on-success="handleSuccess"
      :on-remove="handleRemove"
      :on-preview="handlePreview"
      accept="image/*"
    >
      <el-icon><Plus /></el-icon>
    </el-upload>

    <el-dialog v-model="previewVisible" title="预览" width="fit-content">
      <img :src="previewUrl" style="max-width: 100%; max-height: 70vh; display: block;" />
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { getToken } from '../utils/auth.js'

const props = defineProps({
  modelValue: { type: Array, default: () => [] }
})
const emit = defineEmits(['update:modelValue'])

const uploadAction = '/api/admin/upload'
const headers = computed(() => ({ Authorization: `Bearer ${getToken()}` }))

const fileList = computed(() => {
  return (props.modelValue || []).map((it, idx) => {
    if (typeof it === 'string') {
      return { name: `图片${idx + 1}`, url: it, imgType: 1, sort: idx }
    }
    return {
      name: `图片${idx + 1}`,
      url: it.url,
      imgType: it.imgType ?? 1,
      sort: it.sort ?? idx
    }
  })
})

function handleSuccess(response) {
  const url = response && response.url ? response.url : null
  if (!url) return
  const list = [...(props.modelValue || []), { url, imgType: 1, sort: (props.modelValue || []).length }]
  emit('update:modelValue', list)
}

function handleRemove(uploadFile) {
  const list = (props.modelValue || []).filter((it) => {
    const u = typeof it === 'string' ? it : it.url
    return u !== uploadFile.url
  })
  emit('update:modelValue', list)
}

const previewVisible = ref(false)
const previewUrl = ref('')
function handlePreview(file) {
  previewUrl.value = file.url
  previewVisible.value = true
}
</script>

<style lang="less" scoped>
.image-upload {
  :deep(.el-upload-list__item) {
    width: 120px;
    height: 120px;
  }
  :deep(.el-upload--picture-card) {
    width: 120px;
    height: 120px;
  }
}
</style>
