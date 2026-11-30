<script setup>
import { ref, reactive, onMounted } from 'vue'
import { listMyOrders, payOrder, cancelOrder } from '@/api/customer'
import { useToastStore } from '@/stores/toast'
import { fmtMoney, fmtDateTime } from '@/utils/format'
import Pagination from '@/components/Pagination.vue'
import Modal from '@/components/Modal.vue'
import OrderDetailModal from '@/components/OrderDetailModal.vue'

const toast = useToastStore()

const list = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const loading = ref(false)

const activeStatus = ref('')
const tabs = [
  { value: '', label: '全部' },
  { value: '0', label: '待接单' },
  { value: '1', label: '备餐中' },
  { value: '2', label: '已出餐' },
  { value: '3', label: '已完成' },
  { value: '4', label: '已取消' }
]

const payModal = ref(false)
const payLoading = ref(false)
const payingOrder = ref(null)
const payMethod = ref(1)
const payOptions = [
  { value: 1, label: '微信支付' },
  { value: 2, label: '支付宝' },
  { value: 3, label: '其他' }
]

const detailModal = ref(false)
const detailOrder = ref(null)

const confirm = reactive({ show: false, text: '', loading: false, action: null })
const actionLoading = ref(null)

function isUnpaid(o) {
  return o.status === 0 && !o.payMethod
}

function statusText(o) {
  return isUnpaid(o) ? '待支付' : o.statusDesc
}

function statusBadge(o) {
  if (isUnpaid(o)) return 'badge badge-danger'
  return (
    {
      0: 'badge badge-warning',
      1: 'badge badge-info',
      2: 'badge badge-success',
      3: 'badge badge-muted',
      4: 'badge badge-danger'
    }[o.status] || 'badge badge-muted'
  )
}

async function load() {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (activeStatus.value !== '') params.status = activeStatus.value
    const data = await listMyOrders(params)
    list.value = data.records || []
    total.value = data.total || 0
  } catch (e) {
    toast.error(e.message || '加载订单失败')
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

function switchTab(v) {
  activeStatus.value = v
  page.value = 1
  load()
}

function openPay(o) {
  payingOrder.value = o
  payMethod.value = 1
  payModal.value = true
}

async function submitPay() {
  payLoading.value = true
  try {
    await payOrder(payingOrder.value.orderId, payMethod.value)
    toast.success('支付成功')
    payModal.value = false
    load()
  } catch (e) {
    toast.error(e.message || '支付失败')
  } finally {
    payLoading.value = false
  }
}

function askCancel(o) {
  confirm.text = `确定取消订单 #${o.orderId} 吗？`
  confirm.action = async () => {
    await cancelOrder(o.orderId)
    toast.success('已取消订单')
    load()
  }
  confirm.show = true
}

async function runConfirm() {
  confirm.loading = true
  try {
    await confirm.action()
    confirm.show = false
  } catch (e) {
    toast.error(e.message || '操作失败')
  } finally {
    confirm.loading = false
  }
}

function openDetail(o) {
  detailOrder.value = o
  detailModal.value = true
}
</script>

<template>
  <section>
    <div class="tabs">
      <button
        v-for="t in tabs"
        :key="t.value"
        class="tab"
        :class="{ active: activeStatus === t.value }"
        @click="switchTab(t.value)"
      >
        {{ t.label }}
      </button>
    </div>

    <div v-if="list.length" class="order-list">
      <div v-for="o in list" :key="o.orderId" class="order-card">
        <div class="order-head">
          <span class="order-no">#{{ o.orderId }}</span>
          <span :class="statusBadge(o)">{{ statusText(o) }}</span>
        </div>
        <div class="order-items">
          <div v-for="it in o.items" :key="it.dishId" class="order-item">
            <span>{{ it.dishName }}</span>
            <span>× {{ it.quantity }}</span>
          </div>
        </div>
        <div class="order-foot">
          <span class="order-time">{{ fmtDateTime(o.createTime) }}</span>
          <span class="order-amount">{{ fmtMoney(o.payableAmount) }}</span>
        </div>
        <div class="order-actions">
          <button class="btn btn-sm" @click="openDetail(o)">详情</button>
          <button
            v-if="isUnpaid(o)"
            class="btn btn-sm btn-primary"
            :disabled="actionLoading === o.orderId"
            @click="openPay(o)"
          >
            支付
          </button>
          <button
            v-if="o.status === 0"
            class="btn btn-sm btn-danger"
            :disabled="actionLoading === o.orderId"
            @click="askCancel(o)"
          >
            取消
          </button>
        </div>
      </div>
    </div>
    <div v-else-if="!loading" class="card"><div class="empty">暂无订单</div></div>

    <Pagination :page="page" :size="size" :total="total" @change="onPageChange" />

    <!-- 支付弹窗 -->
    <Modal v-model="payModal" title="支付订单" :loading="payLoading" @confirm="submitPay">
      <div class="form-item">
        <label class="form-label">支付方式</label>
        <select v-model="payMethod" class="form-select">
          <option v-for="p in payOptions" :key="p.value" :value="p.value">{{ p.label }}</option>
        </select>
      </div>
      <p class="form-hint">
        应付金额：<b>{{ payingOrder ? fmtMoney(payingOrder.payableAmount) : '—' }}</b>
      </p>
    </Modal>

    <!-- 取消确认 -->
    <Modal v-model="confirm.show" title="取消订单" confirm-text="确认取消" danger :loading="confirm.loading" @confirm="runConfirm">
      <p class="confirm-text">{{ confirm.text }}</p>
    </Modal>

    <!-- 订单详情 -->
    <OrderDetailModal v-model="detailModal" :order="detailOrder" />
  </section>
</template>

<style scoped>
.tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 14px;
  overflow-x: auto;
  padding-bottom: 4px;
}

.tab {
  flex: none;
  padding: 6px 14px;
  border: 1px solid var(--border);
  border-radius: 999px;
  background: #fff;
  color: #6b7280;
  font-size: 13px;
  cursor: pointer;
}

.tab.active {
  background: linear-gradient(135deg, #ff8a3d 0%, #ff5f2e 100%);
  border-color: transparent;
  color: #fff;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.order-card {
  padding: 14px 16px;
  background: #fff;
  border: 1px solid #f0f0f0;
  border-radius: 14px;
}

.order-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.order-no {
  font-weight: 700;
  color: #1f2937;
}

.order-items {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 8px 0;
  border-top: 1px solid #f5f5f5;
  border-bottom: 1px solid #f5f5f5;
}

.order-item {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: #6b7280;
}

.order-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 8px;
}

.order-time {
  font-size: 12px;
  color: #9ca3af;
}

.order-amount {
  font-size: 15px;
  font-weight: 700;
  color: #ff5f2e;
}

.order-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 10px;
}

.confirm-text {
  margin: 0;
  color: #374151;
  line-height: 1.6;
}
</style>
