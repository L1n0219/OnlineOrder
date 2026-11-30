<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { employeeLogin } from '@/api/auth'
import { useUserStore } from '@/stores/user'
import { homePathForRole } from '@/constants/roles'

const router = useRouter()
const userStore = useUserStore()

const form = ref({ username: '', password: '' })
const remember = ref(false)
const showPassword = ref(false)
const loading = ref(false)
const error = ref('')

onMounted(() => {
  const saved = localStorage.getItem('login_username')
  if (saved) {
    form.value.username = saved
    remember.value = true
  }
})

function clearError() {
  error.value = ''
}

async function handleLogin() {
  clearError()
  const username = form.value.username.trim()
  const password = form.value.password

  if (!username) {
    error.value = '请输入登录账号'
    return
  }
  if (!password) {
    error.value = '请输入密码'
    return
  }

  loading.value = true
  try {
    const data = await employeeLogin({ username, password })

    // 记住账号：只保存账号，不保存密码
    if (remember.value) {
      localStorage.setItem('login_username', username)
    } else {
      localStorage.removeItem('login_username')
    }

    userStore.setLogin(data)
    // 按角色分流：员工 → /employee，管理员 → /admin
    router.push(homePathForRole(data.role))
  } catch (e) {
    error.value = e.message || '登录失败，请稍后重试'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <!-- 左侧品牌区 -->
    <section class="brand-panel">
      <div class="brand-inner">
        <div class="logo-badge" aria-hidden="true">🍜</div>
        <h1 class="brand-title">软件园食堂线上点单系统</h1>
        <p class="brand-slogan">让每一位员工都能轻松、快速地吃上热乎饭</p>

        <ul class="feature-list">
          <li>
            <span class="feature-icon">✓</span>
            <div>
              <strong>在线点单</strong>
              <span>提前下单，到店即取，告别排队</span>
            </div>
          </li>
          <li>
            <span class="feature-icon">✓</span>
            <div>
              <strong>订单管理</strong>
              <span>实时跟踪订单状态，接单出餐更高效</span>
            </div>
          </li>
          <li>
            <span class="feature-icon">✓</span>
            <div>
              <strong>数据看板</strong>
              <span>经营数据一目了然，助力精细化运营</span>
            </div>
          </li>
        </ul>
      </div>

      <p class="brand-footer">© 2026 软件园食堂 · 员工端</p>
    </section>

    <!-- 右侧登录表单 -->
    <section class="form-panel">
      <div class="form-card">
        <span class="form-badge">员工端 / 管理员端</span>
        <h2 class="form-title">欢迎回来</h2>
        <p class="form-subtitle">请使用您的工号与密码登录系统</p>

        <form class="form" @submit.prevent="handleLogin">
          <div class="field">
            <label for="username">登录账号</label>
            <div class="input-wrap">
              <svg class="input-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" />
                <circle cx="12" cy="7" r="4" />
              </svg>
              <input
                id="username"
                v-model="form.username"
                type="text"
                placeholder="请输入工号 / 登录账号"
                autocomplete="username"
                @input="clearError"
                @keyup.enter="handleLogin"
              />
            </div>
          </div>

          <div class="field">
            <label for="password">密码</label>
            <div class="input-wrap">
              <svg class="input-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <rect x="3" y="11" width="18" height="11" rx="2" ry="2" />
                <path d="M7 11V7a5 5 0 0 1 10 0v4" />
              </svg>
              <input
                id="password"
                v-model="form.password"
                :type="showPassword ? 'text' : 'password'"
                placeholder="请输入密码"
                autocomplete="current-password"
                @input="clearError"
                @keyup.enter="handleLogin"
              />
              <button
                type="button"
                class="toggle-btn"
                :aria-label="showPassword ? '隐藏密码' : '显示密码'"
                @click="showPassword = !showPassword"
              >
                <svg v-if="showPassword" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                  <path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94" />
                  <path d="M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19" />
                  <path d="M14.12 14.12a3 3 0 1 1-4.24-4.24" />
                  <line x1="1" y1="1" x2="23" y2="23" />
                </svg>
                <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                  <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" />
                  <circle cx="12" cy="12" r="3" />
                </svg>
              </button>
            </div>
          </div>

          <div class="form-options">
            <label class="checkbox">
              <input v-model="remember" type="checkbox" />
              <span class="checkmark"></span>
              <span>记住账号</span>
            </label>
            <a class="forgot" href="javascript:;" title="请联系管理员重置密码">忘记密码？</a>
          </div>

          <transition name="fade">
            <div v-if="error" class="alert" role="alert">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <circle cx="12" cy="12" r="10" />
                <line x1="12" y1="8" x2="12" y2="12" />
                <line x1="12" y1="16" x2="12.01" y2="16" />
              </svg>
              <span>{{ error }}</span>
              <button type="button" class="alert-close" aria-label="关闭提示" @click="clearError">×</button>
            </div>
          </transition>

          <button class="submit-btn" type="submit" :disabled="loading">
            <span v-if="loading" class="spinner" aria-hidden="true"></span>
            {{ loading ? '登录中…' : '登 录' }}
          </button>
        </form>

        <p class="form-footer">还没有账号？请联系系统管理员为您开通</p>
        <router-link class="customer-entry" to="/customer/login">我是顾客，去点餐 →</router-link>
      </div>
    </section>
  </div>
</template>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1.1fr 1fr;
  background: #fff;
}

/* ---------- 左侧品牌区 ---------- */
.brand-panel {
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 64px 56px 40px;
  color: #fff;
  background: linear-gradient(150deg, #ff8a3d 0%, #ff5f2e 48%, #f43f5e 100%);
  overflow: hidden;
}

/* 装饰光斑 */
.brand-panel::before,
.brand-panel::after {
  content: '';
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.14);
  filter: blur(2px);
}

.brand-panel::before {
  width: 420px;
  height: 420px;
  top: -140px;
  right: -120px;
}

.brand-panel::after {
  width: 320px;
  height: 320px;
  bottom: -120px;
  left: -100px;
}

.brand-inner {
  position: relative;
  z-index: 1;
  max-width: 460px;
}

.logo-badge {
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 28px;
  font-size: 30px;
  background: rgba(255, 255, 255, 0.18);
  border: 1px solid rgba(255, 255, 255, 0.28);
  border-radius: 16px;
  backdrop-filter: blur(4px);
}

.brand-title {
  margin: 0 0 14px;
  font-size: 30px;
  font-weight: 700;
  line-height: 1.35;
  letter-spacing: 1px;
}

.brand-slogan {
  margin: 0 0 40px;
  font-size: 15px;
  color: rgba(255, 255, 255, 0.85);
}

.feature-list {
  list-style: none;
  margin: 0;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.feature-list li {
  display: flex;
  gap: 14px;
  align-items: flex-start;
}

.feature-icon {
  flex: none;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 2px;
  font-size: 13px;
  font-weight: 700;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.22);
}

.feature-list strong {
  display: block;
  margin-bottom: 2px;
  font-size: 15px;
}

.feature-list span:not(.feature-icon) {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.8);
}

.brand-footer {
  position: relative;
  z-index: 1;
  margin: 40px 0 0;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.7);
}

/* ---------- 右侧登录表单 ---------- */
.form-panel {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px 32px;
  background: #fff;
}

.form-card {
  width: 100%;
  max-width: 400px;
}

.form-badge {
  display: inline-block;
  padding: 5px 12px;
  margin-bottom: 22px;
  font-size: 12px;
  font-weight: 600;
  color: #ff5f2e;
  background: #fff1ec;
  border-radius: 999px;
}

.form-title {
  margin: 0 0 8px;
  font-size: 28px;
  font-weight: 700;
  color: #1f2937;
}

.form-subtitle {
  margin: 0 0 32px;
  font-size: 14px;
  color: #9ca3af;
}

.field {
  margin-bottom: 20px;
}

.field label {
  display: block;
  margin-bottom: 8px;
  font-size: 13px;
  font-weight: 600;
  color: #374151;
}

.input-wrap {
  position: relative;
  display: flex;
  align-items: center;
}

.input-icon {
  position: absolute;
  left: 14px;
  width: 18px;
  height: 18px;
  color: #9ca3af;
  pointer-events: none;
}

.input-wrap input {
  width: 100%;
  padding: 12px 44px 12px 42px;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  font-size: 14px;
  color: #1f2937;
  outline: none;
  transition: border-color 0.2s, box-shadow 0.2s;
}

.input-wrap input::placeholder {
  color: #c0c4cc;
}

.input-wrap input:focus {
  border-color: #ff5f2e;
  box-shadow: 0 0 0 3px rgba(255, 95, 46, 0.12);
}

.toggle-btn {
  position: absolute;
  right: 8px;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: none;
  background: transparent;
  color: #9ca3af;
  cursor: pointer;
  border-radius: 6px;
}

.toggle-btn:hover {
  color: #ff5f2e;
  background: #fff1ec;
}

.toggle-btn svg {
  width: 18px;
  height: 18px;
}

.form-options {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 4px 0 22px;
}

.checkbox {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #6b7280;
  cursor: pointer;
  user-select: none;
}

.checkbox input {
  display: none;
}

.checkmark {
  width: 16px;
  height: 16px;
  flex: none;
  border: 1.5px solid #d1d5db;
  border-radius: 4px;
  transition: background 0.2s, border-color 0.2s;
}

.checkbox input:checked + .checkmark {
  background: #ff5f2e;
  border-color: #ff5f2e;
  position: relative;
}

.checkbox input:checked + .checkmark::after {
  content: '';
  position: absolute;
  left: 4.5px;
  top: 1px;
  width: 4px;
  height: 8px;
  border: solid #fff;
  border-width: 0 2px 2px 0;
  transform: rotate(45deg);
}

.forgot {
  font-size: 13px;
  color: #ff5f2e;
  text-decoration: none;
}

.forgot:hover {
  text-decoration: underline;
}

.alert {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 18px;
  padding: 10px 12px;
  font-size: 13px;
  color: #b91c1c;
  background: #fef2f2;
  border: 1px solid #fecaca;
  border-radius: 8px;
}

.alert svg {
  width: 16px;
  height: 16px;
  flex: none;
}

.alert span {
  flex: 1;
}

.alert-close {
  border: none;
  background: transparent;
  color: #b91c1c;
  font-size: 18px;
  line-height: 1;
  cursor: pointer;
  padding: 0 2px;
}

.submit-btn {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 13px;
  border: none;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 600;
  color: #fff;
  background: linear-gradient(135deg, #ff8a3d 0%, #ff5f2e 100%);
  cursor: pointer;
  transition: transform 0.1s, box-shadow 0.2s, opacity 0.2s;
  box-shadow: 0 8px 20px rgba(255, 95, 46, 0.28);
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 10px 24px rgba(255, 95, 46, 0.34);
}

.submit-btn:active:not(:disabled) {
  transform: translateY(0);
}

.submit-btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.spinner {
  width: 16px;
  height: 16px;
  border: 2px solid rgba(255, 255, 255, 0.4);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.7s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.form-footer {
  margin: 24px 0 0;
  text-align: center;
  font-size: 13px;
  color: #9ca3af;
}

.customer-entry {
  display: block;
  margin-top: 10px;
  text-align: center;
  font-size: 13px;
  color: #ff5f2e;
  text-decoration: none;
}

.customer-entry:hover {
  text-decoration: underline;
}

/* 错误提示过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s, transform 0.2s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}

/* ---------- 响应式 ---------- */
@media (max-width: 900px) {
  .login-page {
    grid-template-columns: 1fr;
  }

  .brand-panel {
    padding: 40px 28px 32px;
  }

  .brand-title {
    font-size: 24px;
  }

  .feature-list {
    display: none;
  }

  .brand-footer {
    display: none;
  }

  .form-panel {
    padding: 32px 24px 48px;
  }
}
</style>
