<template>
  <div class="auth-page">
    <!-- 动态背景 -->
    <div class="auth-bg">
      <div class="bg-shapes">
        <div class="shape shape-1"></div>
        <div class="shape shape-2"></div>
        <div class="shape shape-3"></div>
        <div class="shape shape-4"></div>
        <div class="shape shape-5"></div>
      </div>
      <div class="bg-overlay"></div>
    </div>

    <!-- 主容器 -->
    <div class="auth-container">
      <!-- 左侧品牌展示 -->
      <div class="brand-section">
        <div class="brand-content">
          <div class="brand-logo">
            <span class="logo-icon">🌊</span>
          </div>
          <h1 class="brand-title">广西旅游</h1>
          <p class="brand-slogan">探索壮美山水，感受民族风情</p>
          <div class="brand-features">
            <div class="feature-item">
              <span class="feature-icon">🏞️</span>
              <span class="feature-text">100+ 精选景点</span>
            </div>
            <div class="feature-item">
              <span class="feature-icon">🌤️</span>
              <span class="feature-text">智能天气推荐</span>
            </div>
            <div class="feature-item">
              <span class="feature-icon">🗺️</span>
              <span class="feature-text">交互式地图</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧表单区域 -->
      <div class="form-section">
        <div class="auth-card">
          <!-- 切换标签 -->
          <div class="auth-tabs">
            <button
              class="tab-btn"
              :class="{ active: activeTab === 'login' }"
              @click="activeTab = 'login'"
            >
              登录
            </button>
            <button
              class="tab-btn"
              :class="{ active: activeTab === 'register' }"
              @click="activeTab = 'register'"
            >
              注册
            </button>
            <div class="tab-indicator" :style="indicatorStyle"></div>
          </div>

          <!-- 登录表单 -->
          <transition name="fade-slide" mode="out-in">
            <div v-if="activeTab === 'login'" key="login" class="auth-form-wrapper">
              <form @submit.prevent="handleLogin" class="auth-form">
                <div class="form-group">
                  <label class="form-label">
                    <svg class="label-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
                      <circle cx="12" cy="7" r="4"/>
                    </svg>
                    用户名
                  </label>
                  <div class="input-wrapper">
                    <input
                      v-model="loginForm.username"
                      type="text"
                      placeholder="请输入用户名"
                      class="auth-input"
                      :class="{ 'error': errors.loginUsername }"
                      @blur="validateLoginUsername"
                    />
                    <span v-if="errors.loginUsername" class="error-msg">{{ errors.loginUsername }}</span>
                  </div>
                </div>

                <div class="form-group">
                  <label class="form-label">
                    <svg class="label-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                      <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
                    </svg>
                    密码
                  </label>
                  <div class="input-wrapper">
                    <input
                      v-model="loginForm.password"
                      :type="showPassword ? 'text' : 'password'"
                      placeholder="请输入密码"
                      class="auth-input"
                      :class="{ 'error': errors.loginPassword }"
                      @blur="validateLoginPassword"
                      @keyup.enter="handleLogin"
                    />
                    <button
                      type="button"
                      class="toggle-password"
                      @click="showPassword = !showPassword"
                    >
                      <svg v-if="!showPassword" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                        <circle cx="12" cy="12" r="3"/>
                      </svg>
                      <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19m-6.72-1.07a3 3 0 1 1-4.24-4.24"/>
                        <line x1="1" y1="1" x2="23" y2="23"/>
                      </svg>
                    </button>
                  </div>
                </div>

                <div class="form-options">
                  <label class="checkbox-wrapper">
                    <input type="checkbox" v-model="rememberMe" />
                    <span class="checkmark"></span>
                    <span class="checkbox-label">记住我</span>
                  </label>
                  <a href="#" class="forgot-link">忘记密码？</a>
                </div>

                <button
                  type="submit"
                  class="submit-btn glass-btn glass-btn-primary glass-btn-round"
                  :disabled="loading || !isLoginFormValid"
                  :class="{ 'loading': loading }"
                >
                  <span v-if="!loading" class="btn-text">登 录</span>
                  <span v-else class="btn-loading">
                    <svg class="spinner" viewBox="0 0 50 50">
                      <circle class="path" cx="25" cy="25" r="20" fill="none" stroke-width="5"/>
                    </svg>
                    登录中...
                  </span>
                </button>

                <div class="divider">
                  <span>或使用以下方式登录</span>
                </div>

                <div class="social-login">
                  <button type="button" class="social-btn wechat glass-btn glass-btn-secondary glass-btn-round">
                    <svg viewBox="0 0 24 24" fill="currentColor">
                      <path d="M8.5 11a1 1 0 1 0 0-2 1 1 0 0 0 0 2zm-3 0a1 1 0 1 0 0-2 1 1 0 0 0 0 2zm13.3 2.5c0-2.8-2.7-5-6-5s-6 2.2-6 5 2.7 5 6 5c.7 0 1.4-.1 2-.3l2.2 1.2-.6-2c1.5-1 2.4-2.4 2.4-3.9zM15.5 12a.75.75 0 1 1 0-1.5.75.75 0 0 1 0 1.5zm3 0a.75.75 0 1 1 0-1.5.75.75 0 0 1 0 1.5z"/>
                    </svg>
                    微信登录
                  </button>
                  <button type="button" class="social-btn qq glass-btn glass-btn-secondary glass-btn-round">
                    <svg viewBox="0 0 24 24" fill="currentColor">
                      <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm4.64 13.19c-.18.54-.54 1.01-1.01 1.34-.47.33-1.01.51-1.55.51-.36 0-.72-.09-1.08-.27-.54-.27-1.08-.63-1.62-1.08-.36-.27-.72-.45-1.08-.45-.36 0-.72.18-1.08.45-.54.45-1.08.81-1.62 1.08-.36.18-.72.27-1.08.27-.54 0-1.08-.18-1.55-.51-.47-.33-.83-.8-1.01-1.34-.18-.54-.18-1.08 0-1.62.18-.54.54-1.01 1.01-1.34.47-.33 1.01-.51 1.55-.51.36 0 .72.09 1.08.27.54.27 1.08.63 1.62 1.08.36.27.72.45 1.08.45.36 0 .72-.18 1.08-.45.54-.45 1.08-.81 1.62-1.08.36-.18.72-.27 1.08-.27.54 0 1.08.18 1.55.51.47.33.83.8 1.01 1.34.18.54.18 1.08 0 1.62z"/>
                    </svg>
                    QQ登录
                  </button>
                </div>
              </form>
            </div>

            <!-- 注册表单 -->
            <div v-else key="register" class="auth-form-wrapper">
              <form @submit.prevent="handleRegister" class="auth-form">
                <div class="form-group">
                  <label class="form-label">
                    <svg class="label-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
                      <circle cx="12" cy="7" r="4"/>
                    </svg>
                    用户名
                  </label>
                  <div class="input-wrapper">
                    <input
                      v-model="registerForm.username"
                      type="text"
                      placeholder="请输入用户名（4-20位字母数字）"
                      class="auth-input"
                      :class="{ 'error': errors.registerUsername }"
                      @blur="validateRegisterUsername"
                    />
                    <span v-if="errors.registerUsername" class="error-msg">{{ errors.registerUsername }}</span>
                  </div>
                </div>

                <div class="form-group">
                  <label class="form-label">
                    <svg class="label-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
                      <circle cx="12" cy="7" r="4"/>
                    </svg>
                    昵称
                  </label>
                  <div class="input-wrapper">
                    <input
                      v-model="registerForm.nickname"
                      type="text"
                      placeholder="请输入昵称（选填）"
                      class="auth-input"
                    />
                  </div>
                </div>

                <div class="form-group">
                  <label class="form-label">
                    <svg class="label-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                      <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
                    </svg>
                    密码
                  </label>
                  <div class="input-wrapper">
                    <input
                      v-model="registerForm.password"
                      :type="showRegPassword ? 'text' : 'password'"
                      placeholder="请输入密码（至少6位）"
                      class="auth-input"
                      :class="{ 'error': errors.registerPassword }"
                      @blur="validateRegisterPassword"
                    />
                    <button
                      type="button"
                      class="toggle-password"
                      @click="showRegPassword = !showRegPassword"
                    >
                      <svg v-if="!showRegPassword" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                        <circle cx="12" cy="12" r="3"/>
                      </svg>
                      <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19m-6.72-1.07a3 3 0 1 1-4.24-4.24"/>
                        <line x1="1" y1="1" x2="23" y2="23"/>
                      </svg>
                    </button>
                  </div>
                  <div v-if="registerForm.password" class="password-strength">
                    <div class="strength-bar">
                      <div class="strength-fill" :class="passwordStrength"></div>
                    </div>
                    <span class="strength-text">{{ strengthText }}</span>
                  </div>
                </div>

                <div class="form-group">
                  <label class="form-label">
                    <svg class="label-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                      <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
                    </svg>
                    确认密码
                  </label>
                  <div class="input-wrapper">
                    <input
                      v-model="registerForm.confirmPassword"
                      type="password"
                      placeholder="请再次输入密码"
                      class="auth-input"
                      :class="{ 'error': errors.confirmPassword }"
                      @blur="validateConfirmPassword"
                    />
                    <span v-if="errors.confirmPassword" class="error-msg">{{ errors.confirmPassword }}</span>
                  </div>
                </div>

                <div class="form-options">
                  <label class="checkbox-wrapper">
                    <input type="checkbox" v-model="agreeTerms" />
                    <span class="checkmark"></span>
                    <span class="checkbox-label">我已阅读并同意 <a href="#" class="link">用户协议</a> 和 <a href="#" class="link">隐私政策</a></span>
                  </label>
                </div>

                <button
                  type="submit"
                  class="submit-btn register-btn glass-btn glass-btn-primary glass-btn-round"
                  :disabled="loading || !isRegisterFormValid"
                  :class="{ 'loading': loading }"
                >
                  <span v-if="!loading" class="btn-text">注 册</span>
                  <span v-else class="btn-loading">
                    <svg class="spinner" viewBox="0 0 50 50">
                      <circle class="path" cx="25" cy="25" r="20" fill="none" stroke-width="5"/>
                    </svg>
                    注册中...
                  </span>
                </button>

                <div class="divider">
                  <span>或使用以下方式注册</span>
                </div>

                <div class="social-login">
                  <button type="button" class="social-btn wechat glass-btn glass-btn-secondary glass-btn-round">
                    <svg viewBox="0 0 24 24" fill="currentColor">
                      <path d="M8.5 11a1 1 0 1 0 0-2 1 1 0 0 0 0 2zm-3 0a1 1 0 1 0 0-2 1 1 0 0 0 0 2zm13.3 2.5c0-2.8-2.7-5-6-5s-6 2.2-6 5 2.7 5 6 5c.7 0 1.4-.1 2-.3l2.2 1.2-.6-2c1.5-1 2.4-2.4 2.4-3.9zM15.5 12a.75.75 0 1 1 0-1.5.75.75 0 0 1 0 1.5zm3 0a.75.75 0 1 1 0-1.5.75.75 0 0 1 0 1.5z"/>
                    </svg>
                    微信注册
                  </button>
                  <button type="button" class="social-btn qq glass-btn glass-btn-secondary glass-btn-round">
                    <svg viewBox="0 0 24 24" fill="currentColor">
                      <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm4.64 13.19c-.18.54-.54 1.01-1.01 1.34-.47.33-1.01.51-1.55.51-.36 0-.72-.09-1.08-.27-.54-.27-1.08-.63-1.62-1.08-.36-.27-.72-.45-1.08-.45-.36 0-.72.18-1.08.45-.54.45-1.08.81-1.62 1.08-.36.18-.72.27-1.08.27-.54 0-1.08-.18-1.55-.51-.47-.33-.83-.8-1.01-1.34-.18-.54-.18-1.08 0-1.62.18-.54.54-1.01 1.01-1.34.47-.33 1.01-.51 1.55-.51.36 0 .72.09 1.08.27.54.27 1.08.63 1.62 1.08.36.27.72.45 1.08.45.36 0 .72-.18 1.08-.45.54-.45 1.08-.81 1.62-1.08.36-.18.72-.27 1.08-.27.54 0 1.08.18 1.55.51.47.33.83.8 1.01 1.34.18.54.18 1.08 0 1.62z"/>
                    </svg>
                    QQ注册
                  </button>
                </div>
              </form>
            </div>
          </transition>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { setAuth } from '../utils/auth'

const router = useRouter()
const activeTab = ref('login')
const loading = ref(false)
const showPassword = ref(false)
const showRegPassword = ref(false)
const rememberMe = ref(false)
const agreeTerms = ref(false)

const loginForm = ref({
  username: '',
  password: ''
})

const registerForm = ref({
  username: '',
  nickname: '',
  password: '',
  confirmPassword: ''
})

const errors = ref({
  loginUsername: '',
  loginPassword: '',
  registerUsername: '',
  registerPassword: '',
  confirmPassword: ''
})

// 密码强度计算
const passwordStrength = computed(() => {
  const pwd = registerForm.value.password
  if (!pwd) return ''
  if (pwd.length < 6) return 'weak'
  if (pwd.length < 10) return 'medium'
  return 'strong'
})

const strengthText = computed(() => {
  const strength = passwordStrength.value
  if (strength === 'weak') return '弱'
  if (strength === 'medium') return '中等'
  if (strength === 'strong') return '强'
  return ''
})

// 表单验证
const isLoginFormValid = computed(() => {
  return loginForm.value.username && loginForm.value.password && !errors.value.loginUsername && !errors.value.loginPassword
})

const isRegisterFormValid = computed(() => {
  return registerForm.value.username &&
         registerForm.value.password &&
         registerForm.value.confirmPassword &&
         agreeTerms.value &&
         !errors.value.registerUsername &&
         !errors.value.registerPassword &&
         !errors.value.confirmPassword
})

// 标签指示器样式
const indicatorStyle = computed(() => {
  return activeTab.value === 'login'
    ? { left: '0%', width: '50%' }
    : { left: '50%', width: '50%' }
})

// 验证函数
const validateLoginUsername = () => {
  if (!loginForm.value.username) {
    errors.value.loginUsername = '请输入用户名'
  } else {
    errors.value.loginUsername = ''
  }
}

const validateLoginPassword = () => {
  if (!loginForm.value.password) {
    errors.value.loginPassword = '请输入密码'
  } else {
    errors.value.loginPassword = ''
  }
}

const validateRegisterUsername = () => {
  const username = registerForm.value.username
  if (!username) {
    errors.value.registerUsername = '请输入用户名'
  } else if (username.length < 4 || username.length > 20) {
    errors.value.registerUsername = '用户名长度应在4-20位之间'
  } else if (!/^[a-zA-Z0-9_]+$/.test(username)) {
    errors.value.registerUsername = '用户名只能包含字母、数字和下划线'
  } else {
    errors.value.registerUsername = ''
  }
}

const validateRegisterPassword = () => {
  const password = registerForm.value.password
  if (!password) {
    errors.value.registerPassword = '请输入密码'
  } else if (password.length < 6) {
    errors.value.registerPassword = '密码长度至少6位'
  } else {
    errors.value.registerPassword = ''
  }
}

const validateConfirmPassword = () => {
  if (!registerForm.value.confirmPassword) {
    errors.value.confirmPassword = '请再次输入密码'
  } else if (registerForm.value.password !== registerForm.value.confirmPassword) {
    errors.value.confirmPassword = '两次输入的密码不一致'
  } else {
    errors.value.confirmPassword = ''
  }
}

// 登录处理
const handleLogin = async () => {
  validateLoginUsername()
  validateLoginPassword()

  if (!isLoginFormValid.value) return

  try {
    loading.value = true
    const res = await axios.post('/api/auth/login', loginForm.value)

    console.log('登录响应:', res.data)

    if (res.data && res.data.success && res.data.data) {
      const loginData = res.data.data
      const userInfo = {
        username: loginData.username,
        nickname: loginData.nickname,
        role: loginData.role,
        userId: loginData.userId,
        avatar: loginData.avatar
      }
      
      setAuth(loginData.token, userInfo)

      if (rememberMe.value) {
        localStorage.setItem('rememberedUser', loginForm.value.username)
      }

      axios.defaults.headers.common['Authorization'] = `Bearer ${loginData.token}`

      ElMessage.success('登录成功')

      setTimeout(() => {
        router.push('/')
      }, 500)
    } else {
      ElMessage.error(res.data?.message || '登录失败')
    }
  } catch (e) {
    console.error('登录失败', e)
    const errorMsg = e.response?.data?.message || '登录失败，请检查用户名和密码'
    ElMessage.error(errorMsg)
  } finally {
    loading.value = false
  }
}

// 注册处理
const handleRegister = async () => {
  validateRegisterUsername()
  validateRegisterPassword()
  validateConfirmPassword()

  if (!isRegisterFormValid.value) {
    if (!agreeTerms.value) {
      ElMessage.warning('请先阅读并同意用户协议和隐私政策')
    }
    return
  }

  try {
    loading.value = true
    const res = await axios.post('/api/auth/register', {
      username: registerForm.value.username,
      nickname: registerForm.value.nickname || registerForm.value.username,
      password: registerForm.value.password
    })

    if (res.data.success) {
      ElMessage.success('注册成功，请登录')
      activeTab.value = 'login'
      loginForm.value.username = registerForm.value.username
      registerForm.value = {
        username: '',
        nickname: '',
        password: '',
        confirmPassword: ''
      }
    } else {
      ElMessage.error(res.data.message || '注册失败')
    }
  } catch (e) {
    console.error('注册失败', e)
    const errorMsg = e.response?.data?.message || '注册失败，请稍后重试'
    ElMessage.error(errorMsg)
  } finally {
    loading.value = false
  }
}

// 页面加载时恢复记住的用户名
onMounted(() => {
  const rememberedUser = localStorage.getItem('rememberedUser')
  if (rememberedUser) {
    loginForm.value.username = rememberedUser
    rememberMe.value = true
  }
})
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

/* ====== 浅色动态背景 ====== */
.auth-bg {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
  background: linear-gradient(160deg, #eef2ff 0%, #f0f4ff 25%, #f8fafd 50%, #f0f4ff 75%, #e8edf9 100%);
}

.bg-shapes {
  position: absolute;
  width: 100%;
  height: 100%;
}

.shape {
  position: absolute;
  border-radius: 50%;
  filter: blur(100px);
  opacity: 0.45;
  animation: float 20s infinite ease-in-out;
}

.shape-1 {
  width: 520px;
  height: 520px;
  background: radial-gradient(circle, rgba(99, 102, 241, 0.35) 0%, transparent 70%);
  top: -120px;
  right: -80px;
  animation-delay: 0s;
}

.shape-2 {
  width: 400px;
  height: 400px;
  background: radial-gradient(circle, rgba(59, 130, 246, 0.3) 0%, transparent 70%);
  bottom: -80px;
  left: -60px;
  animation-delay: 5s;
}

.shape-3 {
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, rgba(139, 92, 246, 0.25) 0%, transparent 70%);
  top: 45%;
  left: 12%;
  animation-delay: 10s;
}

.shape-4 {
  width: 350px;
  height: 350px;
  background: radial-gradient(circle, rgba(236, 72, 153, 0.18) 0%, transparent 70%);
  top: 50%;
  right: 10%;
  animation-delay: 15s;
}

.shape-5 {
  width: 260px;
  height: 260px;
  background: radial-gradient(circle, rgba(14, 165, 233, 0.22) 0%, transparent 70%);
  top: 18%;
  left: 38%;
  animation-delay: 8s;
}

@keyframes float {
  0%, 100% {
    transform: translate(0, 0) scale(1);
  }
  33% {
    transform: translate(25px, -35px) scale(1.08);
  }
  66% {
    transform: translate(-15px, 20px) scale(0.95);
  }
}

.bg-overlay {
  position: absolute;
  width: 100%;
  height: 100%;
  backdrop-filter: blur(2px);
  -webkit-backdrop-filter: blur(2px);
}

/* ====== 主容器 — 白色玻璃拟态 ====== */
.auth-container {
  position: relative;
  z-index: 1;
  display: flex;
  max-width: 1050px;
  width: 100%;
  background:
    radial-gradient(ellipse 80% 50% at 20% 0%, rgba(255,255,255,0.5) 0%, transparent 100%),
    radial-gradient(ellipse 60% 50% at 80% 100%, rgba(255,255,255,0.35) 0%, transparent 100%),
    rgba(255,255,255,0.45);
  backdrop-filter: blur(24px) saturate(160%);
  -webkit-backdrop-filter: blur(24px) saturate(160%);
  border: 1px solid rgba(255,255,255,0.55);
  border-radius: 32px;
  overflow: hidden;
  box-shadow:
    0 32px 80px rgba(99,102,241,0.12),
    0 8px 24px rgba(0,0,0,0.05),
    inset 0 1px 0 rgba(255,255,255,0.55),
    inset 0 0 0 1px rgba(255,255,255,0.2);
  animation: slideUp 0.7s cubic-bezier(0.4, 0, 0.2, 1);
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(40px) scale(0.98);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

/* ====== 左侧品牌区 — 透过玻璃隐约可见 ====== */
.brand-section {
  flex: 1;
  padding: 60px 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  background:
    radial-gradient(ellipse 120% 80% at 50% 40%, rgba(99,102,241,0.08) 0%, transparent 70%),
    radial-gradient(ellipse 80% 60% at 100% 100%, rgba(59,130,246,0.05) 0%, transparent 60%),
    rgba(255,255,255,0.3);
  border-right: 1px solid rgba(255,255,255,0.35);
}

.brand-section::before {
  content: '';
  position: absolute;
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, rgba(99,102,241,0.06) 0%, transparent 70%);
  border-radius: 50%;
  top: -100px;
  right: -100px;
  pointer-events: none;
}

.brand-content {
  position: relative;
  z-index: 1;
  color: #1e293b;
  text-align: center;
}

.brand-logo {
  margin-bottom: 24px;
}

.logo-icon {
  font-size: 72px;
  display: block;
  filter: drop-shadow(0 4px 12px rgba(99,102,241,0.2));
  animation: wave 3s ease-in-out infinite;
}

@keyframes wave {
  0%, 100% { transform: rotate(0deg); }
  25% { transform: rotate(-10deg); }
  75% { transform: rotate(10deg); }
}

.brand-title {
  font-size: 40px;
  font-weight: 800;
  margin-bottom: 12px;
  letter-spacing: 2px;
  background: linear-gradient(135deg, #1e3a8a 0%, #6366f1 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.brand-slogan {
  font-size: 16px;
  color: #64748b;
  margin-bottom: 40px;
  font-weight: 400;
  letter-spacing: 1px;
}

.brand-features {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 14px;
  background: rgba(255,255,255,0.6);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid rgba(255,255,255,0.6);
  padding: 15px 22px;
  border-radius: 16px;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 2px 8px rgba(0,0,0,0.03);
}

.feature-item:hover {
  background: rgba(255,255,255,0.85);
  border-color: rgba(99,102,241,0.2);
  transform: translateX(6px);
  box-shadow: 0 6px 20px rgba(99,102,241,0.1);
}

.feature-icon {
  font-size: 26px;
}

.feature-text {
  font-size: 15px;
  font-weight: 600;
  color: #334155;
  letter-spacing: 0.3px;
}

/* ====== 右侧表单区 ====== */
.form-section {
  flex: 1;
  padding: 50px 55px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255,255,255,0.2);
}

.auth-card {
  width: 100%;
  max-width: 400px;
}

/* ====== 切换标签 ====== */
.auth-tabs {
  display: flex;
  position: relative;
  background: rgba(0,0,0,0.04);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid rgba(0,0,0,0.04);
  border-radius: 16px;
  padding: 5px;
  margin-bottom: 36px;
}

.tab-btn {
  flex: 1;
  padding: 13px;
  border: none;
  background: transparent;
  font-size: 15px;
  font-weight: 600;
  color: #94a3b8;
  cursor: pointer;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  z-index: 1;
  border-radius: 12px;
  letter-spacing: 1px;
}

.tab-btn.active {
  color: white;
}

.tab-indicator {
  position: absolute;
  top: 5px;
  height: calc(100% - 10px);
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  border-radius: 12px;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow:
    0 4px 16px rgba(99,102,241,0.3),
    inset 0 1px 0 rgba(255,255,255,0.25);
}

/* ====== 表单 ====== */
.auth-form-wrapper {
  position: relative;
}

.auth-form {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.form-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  font-weight: 600;
  color: #475569;
  letter-spacing: 0.3px;
}

.label-icon {
  width: 16px;
  height: 16px;
  color: #6366f1;
}

.input-wrapper {
  position: relative;
}

/* 输入框 — 浅色玻璃 */
.auth-input {
  width: 100%;
  padding: 14px 16px;
  border: 1.5px solid rgba(0,0,0,0.06);
  border-radius: 14px;
  font-size: 15px;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  background: rgba(255,255,255,0.55);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  color: #1e293b;
  box-shadow:
    0 1px 3px rgba(0,0,0,0.03),
    inset 0 1px 0 rgba(255,255,255,0.5);
}

.auth-input::placeholder {
  color: #94a3b8;
  font-weight: 400;
}

.auth-input:focus {
  outline: none;
  border-color: rgba(99,102,241,0.4);
  background: rgba(255,255,255,0.85);
  box-shadow:
    0 0 0 4px rgba(99,102,241,0.07),
    0 4px 16px rgba(99,102,241,0.08),
    inset 0 1px 0 rgba(255,255,255,0.7);
}

.auth-input.error {
  border-color: rgba(239,68,68,0.45);
}

.auth-input.error:focus {
  box-shadow:
    0 0 0 4px rgba(239,68,68,0.06),
    0 4px 12px rgba(239,68,68,0.06),
    inset 0 1px 0 rgba(255,255,255,0.5);
}

.error-msg {
  position: absolute;
  bottom: -18px;
  left: 0;
  font-size: 12px;
  color: #ef4444;
  font-weight: 500;
}

.toggle-password {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  cursor: pointer;
  padding: 4px;
  color: #94a3b8;
  transition: all 0.3s ease;
}

.toggle-password:hover {
  color: #6366f1;
}

.toggle-password svg {
  width: 20px;
  height: 20px;
}

/* 密码强度 */
.password-strength {
  margin-top: 8px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.strength-bar {
  flex: 1;
  height: 5px;
  background: #e2e8f0;
  border-radius: 3px;
  overflow: hidden;
}

.strength-fill {
  height: 100%;
  border-radius: 3px;
  transition: all 0.4s ease;
}

.strength-fill.weak {
  background: #ef4444;
  width: 33%;
}

.strength-fill.medium {
  background: #f59e0b;
  width: 66%;
}

.strength-fill.strong {
  background: #10b981;
  width: 100%;
}

.strength-text {
  font-size: 12px;
  font-weight: 600;
  color: #64748b;
  min-width: 36px;
}

/* 表单选项 */
.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
}

.checkbox-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.checkbox-wrapper input[type="checkbox"] {
  display: none;
}

.checkmark {
  width: 18px;
  height: 18px;
  border: 1.5px solid #cbd5e1;
  border-radius: 6px;
  position: relative;
  transition: all 0.3s ease;
  background: rgba(255,255,255,0.6);
}

.checkbox-wrapper input:checked + .checkmark {
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  border-color: #6366f1;
  box-shadow: 0 2px 8px rgba(99,102,241,0.25);
}

.checkbox-wrapper input:checked + .checkmark::after {
  content: '✓';
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  color: white;
  font-size: 12px;
  font-weight: bold;
}

.checkbox-label {
  color: #64748b;
}

.link {
  color: #6366f1;
  text-decoration: none;
  font-weight: 600;
  transition: color 0.3s ease;
}

.link:hover {
  color: #4f46e5;
}

.forgot-link {
  color: #94a3b8;
  text-decoration: none;
  font-weight: 600;
  transition: all 0.3s ease;
}

.forgot-link:hover {
  color: #6366f1;
}

/* ====== 提交按钮 ====== */
.submit-btn {
  width: 100%;
  padding: 16px;
  border: 1px solid rgba(255,255,255,0.4);
  border-radius: 16px;
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  color: white;
  letter-spacing: 4px;
  position: relative;
  overflow: hidden;
  box-shadow:
    0 8px 28px rgba(99,102,241,0.25),
    inset 0 1px 0 rgba(255,255,255,0.25);
}

.submit-btn::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 0;
  height: 0;
  border-radius: 50%;
  background: rgba(255,255,255,0.2);
  transform: translate(-50%, -50%);
  transition: width 0.6s, height 0.6s;
}

.submit-btn:hover:not(:disabled)::before {
  width: 400px;
  height: 400px;
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  background: linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%);
  border-color: rgba(255,255,255,0.5);
  box-shadow:
    0 12px 40px rgba(99,102,241,0.35),
    inset 0 1px 0 rgba(255,255,255,0.3);
}

.submit-btn:active:not(:disabled) {
  transform: translateY(0);
}

.submit-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.submit-btn.loading {
  pointer-events: none;
}

.btn-text,
.btn-loading {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.spinner {
  width: 20px;
  height: 20px;
  animation: rotate 1s linear infinite;
}

.path {
  stroke: white;
  stroke-linecap: round;
  animation: dash 1.5s ease-in-out infinite;
}

@keyframes rotate {
  100% { transform: rotate(360deg); }
}

@keyframes dash {
  0% {
    stroke-dasharray: 1, 150;
    stroke-dashoffset: 0;
  }
  50% {
    stroke-dasharray: 90, 150;
    stroke-dashoffset: -35;
  }
  100% {
    stroke-dasharray: 90, 150;
    stroke-dashoffset: -124;
  }
}

/* ====== 分割线 ====== */
.divider {
  display: flex;
  align-items: center;
  gap: 16px;
  color: #94a3b8;
  font-size: 13px;
  font-weight: 500;
}

.divider::before,
.divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: #e2e8f0;
}

/* ====== 社交登录 ====== */
.social-login {
  display: flex;
  gap: 12px;
}

.social-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 13px;
  border: 1px solid rgba(0,0,0,0.06);
  border-radius: 14px;
  background: rgba(255,255,255,0.5);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  cursor: pointer;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  font-size: 14px;
  font-weight: 600;
  color: #64748b;
  box-shadow:
    0 2px 8px rgba(0,0,0,0.03),
    inset 0 1px 0 rgba(255,255,255,0.4);
}

.social-btn svg {
  width: 20px;
  height: 20px;
}

.social-btn.wechat:hover {
  border-color: rgba(7,193,96,0.3);
  color: #059669;
  background: rgba(7,193,96,0.08);
  transform: translateY(-2px);
  box-shadow:
    0 8px 24px rgba(7,193,96,0.12),
    inset 0 1px 0 rgba(255,255,255,0.5);
}

.social-btn.qq:hover {
  border-color: rgba(14,165,233,0.3);
  color: #0284c7;
  background: rgba(14,165,233,0.08);
  transform: translateY(-2px);
  box-shadow:
    0 8px 24px rgba(14,165,233,0.12),
    inset 0 1px 0 rgba(255,255,255,0.5);
}

/* ====== 过渡动画 ====== */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateX(30px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateX(-30px);
}

/* ====== 响应式 ====== */
@media (max-width: 968px) {
  .auth-container {
    flex-direction: column;
    max-width: 460px;
  }

  .brand-section {
    padding: 40px 35px;
    border-right: none;
    border-bottom: 1px solid rgba(255,255,255,0.35);
  }

  .brand-title {
    font-size: 30px;
  }

  .brand-slogan {
    font-size: 14px;
  }

  .brand-features {
    flex-direction: row;
    flex-wrap: wrap;
    justify-content: center;
  }

  .feature-item {
    flex: 1;
    min-width: 130px;
  }

  .form-section {
    padding: 40px 35px;
  }
}

@media (max-width: 640px) {
  .auth-page {
    padding: 12px;
  }

  .auth-container {
    border-radius: 24px;
  }

  .brand-section {
    padding: 30px 25px;
  }

  .brand-title {
    font-size: 26px;
  }

  .form-section {
    padding: 30px 24px;
  }

  .brand-features {
    flex-direction: column;
    gap: 10px;
  }

  .social-login {
    flex-direction: column;
  }
}
</style>