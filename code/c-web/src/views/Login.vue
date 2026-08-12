<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-logo">代老大的房产</div>
      <el-tabs v-model="mode" stretch>
        <!-- 登录 -->
        <el-tab-pane label="登录" name="login">
          <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" size="large">
            <el-form-item prop="phone">
              <el-input v-model="loginForm.phone" placeholder="手机号" maxlength="11" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="loginForm.password" type="password" placeholder="密码" show-password @keyup.enter="doLogin" />
            </el-form-item>
          </el-form>
          <el-button type="primary" size="large" class="full-btn" :loading="loading" @click="doLogin">登 录</el-button>
        </el-tab-pane>
        <!-- 注册 -->
        <el-tab-pane label="注册" name="register">
          <el-form ref="regFormRef" :model="regForm" :rules="regRules" size="large">
            <el-form-item prop="phone">
              <el-input v-model="regForm.phone" placeholder="手机号" maxlength="11" />
            </el-form-item>
            <el-form-item prop="nickname">
              <el-input v-model="regForm.nickname" placeholder="昵称" maxlength="20" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="regForm.password" type="password" placeholder="密码（至少 6 位）" show-password />
            </el-form-item>
            <el-form-item prop="confirm">
              <el-input v-model="regForm.confirm" type="password" placeholder="确认密码" show-password @keyup.enter="doRegister" />
            </el-form-item>
          </el-form>
          <el-button type="primary" size="large" class="full-btn" :loading="loading" @click="doRegister">注 册</el-button>
        </el-tab-pane>
      </el-tabs>
      <p class="login-tip">代老大的房产 · 演示环境 · 手机号 + 密码登录</p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login as loginApi, register as registerApi } from '@/api'
import { setLogin } from '@/store'
import { pick } from '@/utils'

const route = useRoute()
const router = useRouter()

const mode = ref('login')
const loading = ref(false)
const loginFormRef = ref()
const regFormRef = ref()
const loginForm = reactive({ phone: '', password: '' })
const regForm = reactive({ phone: '', nickname: '', password: '', confirm: '' })

const phoneRule = { pattern: /^1\d{10}$/, message: '请输入正确的 11 位手机号', trigger: 'blur' }
const loginRules = {
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }, phoneRule],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}
const regRules = {
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }, phoneRule],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少 6 位', trigger: 'blur' }
  ],
  confirm: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: (r, v, cb) => (v === regForm.password ? cb() : cb(new Error('两次输入的密码不一致'))), trigger: 'blur' }
  ]
}

onMounted(() => {
  if (route.query.mode === 'register') mode.value = 'register'
})

async function doLogin() {
  try { await loginFormRef.value.validate() } catch { return }
  loading.value = true
  try {
    // 约定返回 {token, userInfo}
    const data = await loginApi({ phone: loginForm.phone, password: loginForm.password })
    const token = pick(data, 'token', 'accessToken') || ''
    const userInfo = pick(data, 'userInfo', 'user') || { phone: loginForm.phone }
    setLogin(token, userInfo)
    ElMessage.success('登录成功')
    router.push(String(route.query.redirect || '/'))
  } finally {
    loading.value = false
  }
}

async function doRegister() {
  try { await regFormRef.value.validate() } catch { return }
  loading.value = true
  try {
    await registerApi({ phone: regForm.phone, password: regForm.password, nickname: regForm.nickname })
    ElMessage.success('注册成功，请登录')
    loginForm.phone = regForm.phone
    mode.value = 'login'
  } finally {
    loading.value = false
  }
}
</script>
