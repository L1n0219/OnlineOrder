<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { customerWxLogin } from '@/api/customer'
import { useCustomerStore } from '@/stores/customer'

const router = useRouter()
const customerStore = useCustomerStore()

const code = ref('')
const loading = ref(false)
const error = ref('')

const demoOpenids = [
  'oX6tN0p1q2r3s4t5u6v7w8x9y0z1a2b',
  'oX6tN1a2b3c4d5e6f7g8h9i0j1k2l3m'
]

async function handleLogin() {
  error.value = ''
  if (!code.value.trim()) {
    error.value = '请输入微信登录凭证（openid）'
    return
  }
  loading.value = true
  try {
    const data = await customerWxLogin({ code: code.value.trim() })
    customerStore.setLogin(data)
    router.push('/customer/menu')
  } catch (e) {
    error.value = e.message || '登录失败'
  } finally {
    loading.value = false
  }
}

function useDemo(openid) {
  code.value = openid
}
</script>

<template>
  <div class="login-page">
    <div class="login-card">
      <div class="logo" aria-hidden="true">🍜</div>
      <h1>食堂点单</h1>
      <p class="subtitle">微信一键登录，开启美好一餐</p>

      <div class="field">
        <label for="code">微信登录凭证（openid）</label>
        <input
          id="code"
          v-model="code"
          type="text"
          placeholder="请输入 openid / code"
          @keyup.enter="handleLogin"
        />
      </div>

      <p v-if="error" class="error">{{ error }}</p>

      <button class="login-btn" :disabled="loading" @click="handleLogin">
        {{ loading ? '登录中…' : '微信登录' }}
      </button>

      <router-link class="staff-btn" to="/login">我是员工</router-link>

      <div class="demo">
        <span>演示账号：</span>
        <button v-for="o in demoOpenids" :key="o" class="demo-chip" @click="useDemo(o)">
          {{ o.slice(0, 12) }}…
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  background: linear-gradient(135deg, #ff8a3d 0%, #ff5f2e 100%);
}

.login-card {
  width: 360px;
  max-width: 100%;
  padding: 40px 32px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 20px 50px rgba(0, 0, 0, 0.18);
}

.logo {
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
  font-size: 30px;
  background: #fff1ec;
  border-radius: 16px;
}

h1 {
  margin: 0 0 6px;
  font-size: 22px;
  text-align: center;
  color: #1f2937;
}

.subtitle {
  margin: 0 0 28px;
  text-align: center;
  font-size: 13px;
  color: #9ca3af;
}

.field {
  margin-bottom: 16px;
}

.field label {
  display: block;
  margin-bottom: 6px;
  font-size: 13px;
  font-weight: 600;
  color: #374151;
}

.field input {
  width: 100%;
  padding: 11px 12px;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  font-size: 14px;
  outline: none;
  transition: border-color 0.2s, box-shadow 0.2s;
}

.field input:focus {
  border-color: #ff5f2e;
  box-shadow: 0 0 0 3px rgba(255, 95, 46, 0.12);
}

.error {
  margin: 0 0 14px;
  font-size: 13px;
  color: #ef4444;
}

.login-btn {
  width: 100%;
  padding: 12px;
  border: none;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 600;
  color: #fff;
  background: linear-gradient(135deg, #ff8a3d 0%, #ff5f2e 100%);
  cursor: pointer;
  box-shadow: 0 8px 20px rgba(255, 95, 46, 0.28);
}

.login-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.staff-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 12px;
  padding: 11px;
  border: 1px solid #ff5f2e;
  border-radius: 10px;
  font-size: 14px;
  color: #ff5f2e;
  text-decoration: none;
  transition: background 0.15s;
}

.staff-btn:hover {
  background: #fff1ec;
}

.demo {
  margin-top: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  font-size: 12px;
  color: #9ca3af;
}

.demo-chip {
  padding: 4px 8px;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  background: #f9fafb;
  color: #6b7280;
  font-size: 12px;
  cursor: pointer;
}

.demo-chip:hover {
  border-color: #ff5f2e;
  color: #ff5f2e;
}
</style>
