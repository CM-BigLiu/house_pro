<template>
  <div class="filter-row">
    <span class="filter-label">{{ label }}</span>
    <div class="filter-options">
      <span class="opt" :class="{ on: modelValue === null || modelValue === undefined || modelValue === '' }" @click="select({ value: null })">不限</span>
      <span
        v-for="o in options"
        :key="o.label"
        class="opt"
        :class="{ on: isOn(o) }"
        @click="select(o)"
      >{{ o.label }}</span>
      <slot />
    </div>
  </div>
</template>

<script setup>
// 通用筛选行：「不限 + 选项平铺」，选项值支持简单对象（如 {min,max}），用 JSON 比较判断选中态
const props = defineProps({
  label: { type: String, required: true },
  options: { type: Array, default: () => [] },
  modelValue: { default: null }
})
const emit = defineEmits(['update:modelValue', 'change'])

function isOn(o) {
  return JSON.stringify(o.value ?? null) === JSON.stringify(props.modelValue ?? null)
}
function select(o) {
  emit('update:modelValue', o.value ?? null)
  emit('change', o.value ?? null)
}
</script>
