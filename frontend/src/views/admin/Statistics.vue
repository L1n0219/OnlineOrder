<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getStatistics, getTopDishes } from '@/api/admin'
import { useToastStore } from '@/stores/toast'
import { fmtMoney, fmtPercent, toQueryDateTime } from '@/utils/format'

const toast = useToastStore()

const overview = ref(null)
const topDishes = ref([])
const range = reactive({ start: '', end: '' })
const loading = ref(false)

const maxQty = computed(() => {
  const list = topDishes.value || []
  if (list.length === 0) return 1
  return Math.max(...list.map((d) => Number(d.totalQuantity) || 0), 1)
})

function barWidth(qty) {
  return Math.round(((Number(qty) || 0) / maxQty.value) * 100)
}

async function loadOverview() {
  loading.value = true
  try {
    const params = {}
    if (range.start) params.startTime = toQueryDateTime(range.start)
    if (range.end) params.endTime = toQueryDateTime(range.end)
    overview.value = await getStatistics(params)
  } catch (e) {
    toast.error(e.message || '加载统计失败')
  } finally {
    loading.value = false
  }
}

async function loadTop() {
  try {
    topDishes.value = (await getTopDishes(10)) || []
  } catch (e) {
    // 排行加载失败不阻塞总览
  }
}

function resetRange() {
  range.start = ''
  range.end = ''
  loadOverview()
}

onMounted(() => {
  loadOverview()
  loadTop()
})
</script>

<template>
  <section>
    <!-- 筛选 -->
    <div class="card filter-card">
      <div class="filter-item">
        <label class="form-label">开始时间</label>
        <input v-model="range.start" class="form-input" type="datetime-local" />
      </div>
      <div class="filter-item">
        <label class="form-label">结束时间</label>
        <input v-model="range.end" class="form-input" type="datetime-local" />
      </div>
      <div class="filter-actions">
        <button class="btn btn-primary" :disabled="loading" @click="loadOverview">查询</button>
        <button class="btn" @click="resetRange">重置</button>
      </div>
    </div>

    <!-- 指标卡 -->
    <div class="stat-grid">
      <div class="card stat-card">
        <div class="stat-label">营业额</div>
        <div class="stat-value">{{ fmtMoney(overview?.totalRevenue) }}</div>
      </div>
      <div class="card stat-card">
        <div class="stat-label">订单总数</div>
        <div class="stat-value">{{ overview?.orderCount ?? 0 }}</div>
      </div>
      <div class="card stat-card">
        <div class="stat-label">已完成订单</div>
        <div class="stat-value">{{ overview?.finishedCount ?? 0 }}</div>
      </div>
      <div class="card stat-card">
        <div class="stat-label">完成率</div>
        <div class="stat-value">{{ fmtPercent(overview?.completionRate) }}</div>
      </div>
    </div>

    <!-- 热销排行 -->
    <div class="card rank-card">
      <h3 class="rank-title">热销菜品排行 TOP10</h3>
      <div v-if="topDishes.length" class="rank-list">
        <div v-for="(d, i) in topDishes" :key="d.dishName" class="rank-row">
          <span class="rank-no" :class="i < 3 ? 'rank-top' : ''">{{ i + 1 }}</span>
          <span class="rank-name">{{ d.dishName }}</span>
          <div class="rank-bar-track">
            <div class="rank-bar" :style="{ width: barWidth(d.totalQuantity) + '%' }"></div>
          </div>
          <span class="rank-qty">{{ d.totalQuantity }} 份</span>
        </div>
      </div>
      <div v-else class="empty">暂无销量数据</div>
    </div>
  </section>
</template>

<style scoped>
.filter-card {
  display: flex;
  align-items: flex-end;
  gap: 16px;
  padding: 16px 20px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.filter-item {
  min-width: 200px;
}

.filter-actions {
  display: flex;
  gap: 10px;
  padding-bottom: 1px;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
  margin-bottom: 20px;
}

.stat-card {
  padding: 20px;
}

.stat-label {
  font-size: 13px;
  color: #9ca3af;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #1f2937;
  font-variant-numeric: tabular-nums;
}

.rank-card {
  padding: 20px 22px;
}

.rank-title {
  margin: 0 0 16px;
  font-size: 16px;
  color: #1f2937;
}

.rank-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.rank-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.rank-no {
  flex: none;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
  color: #6b7280;
  background: #f3f4f6;
  border-radius: 6px;
}

.rank-no.rank-top {
  color: #fff;
  background: linear-gradient(135deg, #ff8a3d 0%, #ff5f2e 100%);
}

.rank-name {
  flex: none;
  width: 140px;
  font-size: 14px;
  color: #374151;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.rank-bar-track {
  flex: 1;
  height: 10px;
  background: #f3f4f6;
  border-radius: 999px;
  overflow: hidden;
}

.rank-bar {
  height: 100%;
  background: linear-gradient(90deg, #ff8a3d 0%, #ff5f2e 100%);
  border-radius: 999px;
  transition: width 0.3s;
}

.rank-qty {
  flex: none;
  width: 60px;
  text-align: right;
  font-size: 13px;
  color: #6b7280;
  font-variant-numeric: tabular-nums;
}
</style>
