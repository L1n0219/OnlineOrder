<script setup>
import { computed } from 'vue'

const props = defineProps({
  page: { type: Number, default: 1 },
  size: { type: Number, default: 10 },
  total: { type: Number, default: 0 }
})

const emit = defineEmits(['change'])

const totalPages = computed(() => Math.max(1, Math.ceil(props.total / props.size)))

function go(p) {
  if (p < 1 || p > totalPages.value || p === props.page) return
  emit('change', p, props.size)
}

function onSize(e) {
  emit('change', 1, Number(e.target.value))
}
</script>

<template>
  <div class="pagination">
    <span class="total">共 {{ total }} 条</span>
    <div class="pager">
      <button class="pg-btn" :disabled="page <= 1" @click="go(page - 1)">‹</button>
      <span class="pg-info">{{ page }} / {{ totalPages }}</span>
      <button class="pg-btn" :disabled="page >= totalPages" @click="go(page + 1)">›</button>
    </div>
    <select class="pg-size" :value="size" @change="onSize">
      <option :value="10">10 条/页</option>
      <option :value="20">20 条/页</option>
      <option :value="50">50 条/页</option>
    </select>
  </div>
</template>

<style scoped>
.pagination {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 16px;
  padding: 16px 4px 0;
}

.total {
  font-size: 13px;
  color: #9ca3af;
}

.pager {
  display: flex;
  align-items: center;
  gap: 10px;
}

.pg-btn {
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid var(--border);
  border-radius: 8px;
  background: #fff;
  color: #374151;
  font-size: 16px;
  cursor: pointer;
}

.pg-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.pg-info {
  font-size: 13px;
  color: #6b7280;
  font-variant-numeric: tabular-nums;
}

.pg-size {
  padding: 6px 8px;
  border: 1px solid var(--border);
  border-radius: 8px;
  font-size: 13px;
  color: #374151;
  outline: none;
  background: #fff;
}
</style>
