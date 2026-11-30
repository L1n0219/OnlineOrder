<script setup>
import { ref, onMounted } from 'vue'
import { listOrders, getOrderDetail, acceptOrder, serveOrder, completeOrder } from '@/api/employee'
import { useToastStore } from '@/stores/toast'
import { ORDER_STATUS, PAY_METHOD } from '@/constants/dicts'
import { fmtMoney, fmtDateTime } from '@/utils/format'
import Modal from '@/components/Modal.vue'
import Pagination from '@/components/Pagination.vue'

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

const detailModal = ref(false)
const detailLoading = ref(false)
const detail = ref(null)

const actionLoading = ref(null)

function statusBadge(s) {
  return (
    {
      0: 'badge badge-warning',
      1: 'badge badge-info',
      2: 'badge badge-success',
      3: 'badge badge-muted',
      4: 'badge badge-danger'
    }[s] || 'badge badge-muted'
  )
}

async function load() {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (activeStatus.value !== '') params.status = activeStatus.value
    const data = await listOrders(params)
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

async function doAction(orderId, fn, successMsg) {
  actionLoading.value = orderId
  try {
    await fn(orderId)
    toast.success(successMsg)
    load()
  } catch (e) {
    toast.error(e.message || '操作失败')
  } finally {
    actionLoading.value = null
  }
}

async function openDetail(orderId) {
  detailModal.value = true
  detailLoading.value = true
  detail.value = null
  try {
    detail.value = await getOrderDetail(orderId)
  } catch (e) {
    toast.error(e.message || '加载订单详情失败')
  } finally {
    detailLoading.value = false
  }
}
</script>

<template>
  <section>
    <!-- 状态筛选 -->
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

    <div class="card table-wrap">
      <table class="table">
        <thead>
          <tr>
            <th>订单号</th>
            <th>桌号</th>
            <th>实付金额</th>
            <th>状态</th>
            <th>下单时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in list" :key="row.orderId">
            <td class="num">#{{ row.orderId }}</td>
            <td>{{ row.tableNo || '打包' }}</td>
            <td class="num">{{ fmtMoney(row.payableAmount) }}</td>
            <td>
              <span :class="statusBadge(row.status)">{{ ORDER_STATUS[row.status] }}</span>
            </td>
            <td>{{ fmtDateTime(row.createTime) }}</td>
            <td>
              <div class="ops">
                <button class="btn btn-sm" @click="openDetail(row.orderId)">详情</button>
                <button
                  v-if="row.status === 0"
                  class="btn btn-sm btn-primary"
                  :disabled="actionLoading === row.orderId"
                  @click="doAction(row.orderId, acceptOrder, '已接单')"
                >
                  接单
                </button>
                <button
                  v-if="row.status === 1"
                  class="btn btn-sm btn-primary"
                  :disabled="actionLoading === row.orderId"
                  @click="doAction(row.orderId, serveOrder, '已出餐')"
                >
                  出餐
                </button>
                <button
                  v-if="row.status === 2"
                  class="btn btn-sm btn-primary"
                  :disabled="actionLoading === row.orderId"
                  @click="doAction(row.orderId, completeOrder, '已完成')"
                >
                  完成
                </button>
              </div>
            </td>
          </tr>
          <tr v-if="!loading && list.length === 0">
            <td colspan="6"><div class="empty">暂无订单</div></td>
          </tr>
        </tbody>
      </table>
    </div>

    <Pagination :page="page" :size="size" :total="total" @change="onPageChange" />

    <!-- 订单详情 -->
    <Modal v-model="detailModal" title="订单详情" :loading="detailLoading" hide-footer>
      <div v-if="detail && detail.order" class="detail">
        <div class="detail-meta">
          <div class="meta-item">
            <span>订单号</span>
            <b>#{{ detail.order.orderId }}</b>
          </div>
          <div class="meta-item">
            <span>状态</span>
            <b :class="statusBadge(detail.order.status)">{{ ORDER_STATUS[detail.order.status] }}</b>
          </div>
          <div class="meta-item">
            <span>桌号</span>
            <b>{{ detail.order.tableNo || '打包' }}</b>
          </div>
          <div class="meta-item">
            <span>下单时间</span>
            <b>{{ fmtDateTime(detail.order.createTime) }}</b>
          </div>
          <div class="meta-item">
            <span>实付金额</span>
            <b>{{ fmtMoney(detail.order.payableAmount) }}</b>
          </div>
          <div class="meta-item">
            <span>支付方式</span>
            <b>{{ PAY_METHOD[detail.order.payMethod] || '未支付' }}</b>
          </div>
        </div>

        <table class="table items-table">
          <thead>
            <tr>
              <th>菜品</th>
              <th>数量</th>
              <th>单价</th>
              <th>小计</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="it in detail.orderItems" :key="it.dishId">
              <td>{{ it.dishName }}</td>
              <td class="num">{{ it.quantity }}</td>
              <td class="num">{{ fmtMoney(it.unitPrice) }}</td>
              <td class="num">{{ fmtMoney(it.subtotal) }}</td>
            </tr>
            <tr v-if="!detail.orderItems || detail.orderItems.length === 0">
              <td colspan="4"><div class="empty">无明细</div></td>
            </tr>
          </tbody>
        </table>
      </div>
      <div v-else-if="!detailLoading" class="empty">暂无详情</div>
    </Modal>
  </section>
</template>

<style scoped>
.tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.tab {
  padding: 7px 16px;
  border: 1px solid var(--border);
  border-radius: 999px;
  background: #fff;
  color: #6b7280;
  font-size: 13px;
  cursor: pointer;
  transition: 0.15s;
}

.tab:hover {
  border-color: var(--primary);
  color: var(--primary);
}

.tab.active {
  background: linear-gradient(135deg, #ff8a3d 0%, #ff5f2e 100%);
  border-color: transparent;
  color: #fff;
}

.ops {
  display: flex;
  gap: 8px;
}

.detail-meta {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-bottom: 18px;
}

.meta-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.meta-item span {
  font-size: 12px;
  color: #9ca3af;
}

.meta-item b {
  font-size: 14px;
  color: #1f2937;
  font-weight: 600;
}

.items-table {
  border-top: 1px solid #f0f0f0;
}
</style>
