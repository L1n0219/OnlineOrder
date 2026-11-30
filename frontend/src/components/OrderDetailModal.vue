<script setup>
import Modal from '@/components/Modal.vue'
import { ORDER_STATUS, PAY_METHOD } from '@/constants/dicts'
import { fmtMoney, fmtDateTime } from '@/utils/format'

defineProps({
  modelValue: { type: Boolean, default: false },
  order: { type: Object, default: null }
})

const emit = defineEmits(['update:modelValue'])

function isUnpaid(o) {
  return o?.status === 0 && !o?.payMethod
}

function statusText(o) {
  if (isUnpaid(o)) return '待支付'
  return o?.statusDesc || ORDER_STATUS[o?.status] || '—'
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
    }[o?.status] || 'badge badge-muted'
  )
}
</script>

<template>
  <Modal :model-value="modelValue" title="订单详情" hide-footer @update:model-value="emit('update:modelValue', $event)">
    <div v-if="order" class="detail">
      <div class="meta-grid">
        <div class="meta">
          <span>订单号</span>
          <b>#{{ order.orderId }}</b>
        </div>
        <div class="meta">
          <span>状态</span>
          <span :class="statusBadge(order)">{{ statusText(order) }}</span>
        </div>
        <div class="meta">
          <span>取餐方式</span>
          <b>{{ order.tableNo ? `堂食 ${order.tableNo} 桌` : '打包带走' }}</b>
        </div>
        <div class="meta">
          <span>下单时间</span>
          <b>{{ fmtDateTime(order.createTime) }}</b>
        </div>
        <div class="meta">
          <span>原价</span>
          <b>{{ fmtMoney(order.totalAmount) }}</b>
        </div>
        <div class="meta">
          <span>实付</span>
          <b>{{ fmtMoney(order.payableAmount) }}</b>
        </div>
        <div class="meta">
          <span>优惠</span>
          <b>{{ order.discountRuleName || '无' }}</b>
        </div>
        <div class="meta">
          <span>支付方式</span>
          <b>{{ order.payMethodDesc || PAY_METHOD[order.payMethod] || '未支付' }}</b>
        </div>
      </div>

      <table class="table">
        <thead>
          <tr>
            <th>菜品</th>
            <th>数量</th>
            <th>单价</th>
            <th>小计</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="it in order.items" :key="it.dishId">
            <td>{{ it.dishName }}</td>
            <td class="num">{{ it.quantity }}</td>
            <td class="num">{{ fmtMoney(it.unitPrice) }}</td>
            <td class="num">{{ fmtMoney(it.subtotal) }}</td>
          </tr>
          <tr v-if="!order.items || order.items.length === 0">
            <td colspan="4"><div class="empty">无明细</div></td>
          </tr>
        </tbody>
      </table>
    </div>
  </Modal>
</template>

<style scoped>
.meta-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-bottom: 16px;
}

.meta {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.meta span:first-child {
  font-size: 12px;
  color: #9ca3af;
}

.meta b {
  font-size: 14px;
  color: #1f2937;
  font-weight: 600;
}

.table {
  border-top: 1px solid #f0f0f0;
}
</style>
