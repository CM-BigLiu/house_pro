<template>
  <!-- 出售房源编辑弹窗：薄壳，表单逻辑在 SellFormBody（列表页"编辑"用；新增填报走独立页面 SellFill） -->
  <el-dialog
    v-model="dialogVisible"
    :title="isEdit ? '编辑出售房源' : '新增出售房源'"
    width="760px"
    :close-on-click-modal="false"
    destroy-on-close
  >
    <sell-form-body :house="house" @saved="onSaved" @cancel="dialogVisible = false" />
  </el-dialog>
</template>

<script setup>
import { computed } from 'vue'
import SellFormBody from './SellFormBody.vue'

const props = defineProps({
  visible: { type: Boolean, default: false },
  house: { type: Object, default: null }
})
const emit = defineEmits(['update:visible', 'saved'])

const dialogVisible = computed({
  get: () => props.visible,
  set: (v) => emit('update:visible', v)
})
const isEdit = computed(() => !!(props.house && props.house.id))

function onSaved() {
  dialogVisible.value = false
  emit('saved')
}
</script>
