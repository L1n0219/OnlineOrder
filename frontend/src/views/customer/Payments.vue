<script setup>
import { ref, onMounted } from 'vue'
import { listMyPaymentRecords } from '@/api/customer'
import { useToastStore } from '@/stores/toast'
import { fmtMoney, fmtDateTime } from '@/utils/format'
import Pagination from '@/components/Pagination.vue'
import OrderDetailModal from '@/components/OrderDetailModal.vue'

const toast = useToastStore()

const list = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const loading = ref(false)

const detailModal = ref(false)
const detailOrder = ref(null)

async function load() {
  loading.value = true
  try {
    const data = await listMyPaymentRecords({ page: page.value, size: size.value })
    list.value = data.records || []
    total.value = data.total || 0
  } catch (e) {
    toast.error(e.message || '加载消费记录失败')
  } finally {
    loading.value = false
  }
}

onMounted(load)

function onPageChange(p, s) {
  page.value = p
  size.value = s
  load()
}

function openDetail(o) {
  detailOrder.value = o
  detailModal.value = true
}
</script>

<template>
  <section>
    <div v-if="list.length" class="record-list">
      <div v-for="o in list" :key="o.orderId" class="record-card">
        <div class="record-main">
          <div class="record-left">
            <strong class="record-no">#{{ o.orderId }}</strong>
            <span class="record-time">{{ fmtDateTime(o.paidTime) }}</span>
          </div>
          <div class="record-right">
            <span class="record-method">{{ o.payMethodDesc || '已支付' }}</span>
            <span class="record-amount">{{ fmtMoney(o.payableAmount) }}</span>
          </div>
        </div>
        <button class="btn btn-sm record-detail" @click="openDetail(o)">详情</button>
      </div>
    </div>
    <div v-else-if="!loading" class="card"><div class="empty">暂无消费记录</div></div>

    <Pagination :page="page" :size="size" :total="total" @change="onPageChange" />

    <OrderDetailModal v-model="detailModal" :order="detailOrder" />
  </section>
</template>

<style scoped>
.record-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.record-card {
  padding: 14px 16px;
  background: #fff;
  border: 1px solid #f0f0f0;
  border-radius: 14px;
}

.record-main {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.record-left {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.record-no {
  font-size: 15px;
  color: #1f2937;
}

.record-time {
  font-size: 12px;
  color: #9ca3af;
}

.record-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
}

.record-method {
  font-size: 12px;
  color: #6b7280;
}

.record-amount {
  font-size: 16px;
  font-weight: 700;
  color: #ff5f2e;
}

.record-detail {
  margin-top: 10px;
}
</style>
