<script setup>
import { ref, onMounted } from 'vue'
import { listMyWindows } from '@/api/employee'
import { useToastStore } from '@/stores/toast'

const toast = useToastStore()

const windows = ref([])
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    windows.value = await listMyWindows()
  } catch (e) {
    toast.error(e.message || '加载窗口失败')
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<template>
  <section>
    <div class="toolbar">
      <h2 class="sec-title">我负责的取餐窗口</h2>
      <button class="btn" @click="load">刷新</button>
    </div>

    <div v-if="windows.length" class="window-grid">
      <div v-for="w in windows" :key="w.windowId" class="window-card">
        <span class="window-icon" aria-hidden="true">🪟</span>
        <strong>{{ w.windowId }} 号窗口</strong>
        <span class="window-hint">负责员工编号：{{ w.employeeId }}</span>
      </div>
    </div>
    <div v-else-if="!loading" class="card">
      <div class="empty">你还没有负责的取餐窗口，请联系管理员分配</div>
    </div>
  </section>
</template>

<style scoped>
.sec-title {
  margin: 0;
  font-size: 16px;
  color: #1f2937;
}

.window-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
}

.window-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 28px 16px;
  background: #fff;
  border: 1px solid #f0f0f0;
  border-radius: 14px;
}

.window-icon {
  font-size: 34px;
}

.window-card strong {
  font-size: 16px;
  color: #1f2937;
}

.window-hint {
  font-size: 12px;
  color: #9ca3af;
}
</style>
