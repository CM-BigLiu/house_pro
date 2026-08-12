<template>
  <!-- 出租房源填报页（独立页面）：保存成功跳转房屋数据列表 -->
  <div class="page-wrap">
    <div class="page-card">
      <div class="fill-header">
        <span class="fill-title">出租房源填报</span>
        <el-button link type="primary" @click="goList">返回列表</el-button>
      </div>
      <rent-form-body @saved="onSaved" @cancel="goList" />
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import RentFormBody from './components/RentFormBody.vue'

const router = useRouter()

function goList() {
  router.push('/house/rent')
}

function onSaved() {
  router.push('/house/rent')
}
</script>

<style lang="less" scoped>
.fill-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;

  .fill-title {
    font-size: 16px;
    font-weight: 600;
    color: var(--pj-text-title);
  }
}
</style>
