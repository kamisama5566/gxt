<template>
  <div class="login-container">
    <div class="login-bg">
      <div class="login-card-wrapper">
        <el-card class="login-card" shadow="always">
          <div class="login-header">
            <div class="login-logo">
              <span class="logo-icon">🌊</span>
            </div>
            <h2 class="login-title">广西旅游管理系统</h2>
            <p class="login-subtitle">Guangxi Tourism Management System</p>
          </div>

          <el-form :model="loginForm" label-position="top" class="login-form">
            <el-form-item label="用户名">
              <el-input
                  v-model="loginForm.username"
                  placeholder="请输入用户名"
                  prefix-icon="User"
                  size="large"
                  @keyup.enter="handleLogin"
              />
            </el-form-item>

            <el-form-item label="密码">
              <el-input
                  v-model="loginForm.password"
                  type="password"
                  placeholder="请输入密码"
                  prefix-icon="Lock"
                  size="large"
                  show-password
                  @keyup.enter="handleLogin"
              />
            </el-form-item>

            <el-form-item>
              <el-button
                  type="primary"
                  size="large"
                  style="width: 100%; margin-top: 10px"
                  :loading="loginLoading"
                  @click="handleLogin"
                  class="login-button"
              >
                登 录
              </el-button>
            </el-form-item>
          </el-form>

          <div class="login-footer">
            <span>默认账号：admin / admin123</span>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { setAuth } from '../../utils/auth'

const router = useRouter()

const loginForm = ref({
  username: '',
  password: ''
})
const loginLoading = ref(false)

const handleLogin = async () => {
  if (!loginForm.value.username || !loginForm.value.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }

  try {
    loginLoading.value = true

    const res = await axios.post('/api/auth/login', loginForm.value)

    if (res.data.token) {
      const userData = {
        username: res.data.username,
        role: res.data.role,
        userId: res.data.userId,
        nickname: res.data.nickname
      }
      
      setAuth(res.data.token, userData)
      axios.defaults.headers.common['Authorization'] = `Bearer ${res.data.token}`
      ElMessage.success('登录成功')
      router.push('/admin')
    }
  } catch (e) {
    console.error('登录失败', e)
    ElMessage.error(e.response?.data?.error || '登录失败，请检查用户名和密码')
  } finally {
    loginLoading.value = false
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.login-container::before {
  content: '';
  position: absolute;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(255,255,255,0.1) 1px, transparent 1px);
  background-size: 50px 50px;
  animation: moveGrid 20s linear infinite;
}

@keyframes moveGrid {
  0% { transform: translate(0, 0); }
  100% { transform: translate(50px, 50px); }
}

.login-bg {
  position: relative;
  z-index: 1;
}

.login-card-wrapper {
  width: 420px;
  padding: 20px;
}

.login-card {
  border-radius: 16px;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.login-logo {
  margin-bottom: 15px;
}

.logo-icon {
  font-size: 48px;
  display: block;
}

.login-title {
  color: #1a365d;
  font-size: 24px;
  font-weight: 600;
  margin: 0 0 8px 0;
}

.login-subtitle {
  color: #718096;
  font-size: 12px;
  margin: 0;
}

.login-form {
  padding: 0 10px;
}

.login-form .el-form-item__label {
  color: #4a5568;
  font-weight: 500;
}

.login-button {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  font-weight: 600;
  letter-spacing: 2px;
}

.login-button:hover {
  background: linear-gradient(135deg, #5a6fd6 0%, #6a4190 100%);
}

.login-footer {
  text-align: center;
  color: #a0aec0;
  font-size: 12px;
  padding-top: 15px;
  border-top: 1px solid #e2e8f0;
  margin-top: 20px;
}
</style>