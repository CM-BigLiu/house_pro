<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-logo">
        <div class="mark">H</div>
        <div class="title">代老大的房产 · 经纪人工作台</div>
        <div class="sub">房产交易平台 · 经纪人 / 管理后台</div>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="submit">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名">
            <template #prefix>
              <el-icon><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="密码">
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="login-btn" :loading="loading" @click="submit">
            登 录
          </el-button>
        </el-form-item>
      </el-form>

      <div class="demo-accounts">
        <span class="label">演示账号：</span>
        <el-button size="small" text type="primary" @click="fill('admin')">管理员 admin/123456</el-button>
        <el-button size="small" text type="primary" @click="fill('agent01')">经纪人 agent01/123456</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { login } from '../../api/index.js'
import { setToken, setAdminInfo } from '../../utils/auth.js'

const route = useRoute()
const router = useRouter()

const formRef = ref()
const loading = ref(false)
// 演示环境预填管理员账号
const form = reactive({ username: 'admin', password: '123456' })

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

function fill(username) {
  form.username = username
  form.password = '123456'
}

async function submit() {
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  loading.value = true
  try {
    // POST /api/admin/login -> {token, adminInfo}
    const data = await login({ username: form.username, password: form.password })
    setToken(data.token)
    setAdminInfo(data.adminInfo || {})
    ElMessage.success('登录成功')
    router.replace(typeof route.query.redirect === 'string' ? route.query.redirect : '/dashboard')
  } finally {
    loading.value = false
  }
}
</script>

<style lang="less" scoped>
.login-page {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(180deg, var(--pj-primary-light) 0%, var(--pj-bg-page) 60%);
}

.login-card {
  width: 400px;
  background: var(--pj-bg-card);
  border-radius: var(--pj-radius);
  border: 1px solid var(--pj-border-color);
  box-shadow: 0 8px 24px rgba(25, 187, 255, 0.12);
  padding: 40px 40px 24px;
}

.login-logo {
  text-align: center;
  margin-bottom: 28px;

  .mark {
    width: 48px;
    height: 48px;
    margin: 0 auto 12px;
    border-radius: var(--pj-radius);
    background: var(--pj-primary);
    color: #fff;
    font-size: 26px;
    font-weight: 600;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .title {
    font-size: 20px;
    font-weight: 600;
    color: var(--pj-text-title);
  }

  .sub {
    margin-top: 6px;
    font-size: 13px;
    color: var(--pj-text-aux);
  }
}

.login-btn {
  width: 100%;
}

.demo-accounts {
  text-align: center;
  font-size: 12px;
  color: var(--pj-text-aux);

  .label {
    margin-right: 4px;
  }
}
</style>
