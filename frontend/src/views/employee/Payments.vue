<script setup>
import { ref, onMounted } from 'vue'
import { listPaymentRecords } from '@/api/employee'
import { useToastStore } from '@/stores/toast'
import { PAY_METHOD } from '@/constants/dicts'
import { fmtMoney, fmtDateTime } from '@/utils/format'

const toast = useToastStore()

const list = ref([])
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    list.value = (await listPaymentRecords()) || []
  } catch (e) {
    toast.error(e.message || '加载消费记录失败')
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<template>
  <section>
    <div class="toolbar">
      <h2 class="sec-title">消费记录</h2>
      <button class="btn" @click="load">刷新</button>
    </div>

    <div class="card table-wrap">
      <table class="table">
        <thead>
          <tr>
            <th>订单号</th>
            <th>支付时间</th>
            <th>支付方式</th>
            <th>实付金额</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in list" :key="row.orderId">
            <td class="num">#{{ row.orderId }}</td>
            <td>{{ fmtDateTime(row.paidAt) }}</td>
            <td>{{ PAY_METHOD[row.payMethod] || '—' }}</td>
            <td class="num">{{ fmtMoney(row.payableAmount) }}</td>
          </tr>
          <tr v-if="!loading && list.length === 0">
            <td colspan="4"><div class="empty">暂无消费记录</div></td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>

<style scoped>
.sec-title {
  margin: 0;
  font-size: 16px;
  color: #1f2937;
}
</style>
