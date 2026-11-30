<script setup>
import { ref, reactive, onMounted } from 'vue'
import {
  listDiscountRules,
  addDiscountRule,
  updateDiscountRule,
  deleteDiscountRule
} from '@/api/admin'
import { useToastStore } from '@/stores/toast'
import { DISCOUNT_STATUS, DISCOUNT_STATUS_OPTIONS } from '@/constants/dicts'
import { fmtMoney, fmtDiscount, fmtDateTime, toLocalDateTime, toLocalInput } from '@/utils/format'
import Modal from '@/components/Modal.vue'
import Pagination from '@/components/Pagination.vue'

const toast = useToastStore()

const list = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const loading = ref(false)

const formModal = ref(false)
const formLoading = ref(false)
const editingId = ref(null)
const form = reactive({ ruleName: '', threshold: '', discountRate: '', status: 1, startTime: '', endTime: '' })

const confirm = reactive({ show: false, title: '', text: '', loading: false, action: null })

async function load() {
  loading.value = true
  try {
    const data = await listDiscountRules({ page: page.value, size: size.value })
    list.value = data.records || []
    total.value = data.total || 0
  } catch (e) {
    toast.error(e.message || '加载优惠规则失败')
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

function openAdd() {
  editingId.value = null
  Object.assign(form, { ruleName: '', threshold: '', discountRate: '', status: 1, startTime: '', endTime: '' })
  formModal.value = true
}

function openEdit(row) {
  editingId.value = row.ruleId
  Object.assign(form, {
    ruleName: row.ruleName,
    threshold: row.threshold,
    discountRate: row.discountRate,
    status: row.status,
    startTime: toLocalInput(row.startTime),
    endTime: toLocalInput(row.endTime)
  })
  formModal.value = true
}

async function submitForm() {
  if (!form.ruleName || form.threshold === '' || form.discountRate === '') {
    toast.error('请填写规则名、满额阈值和折扣率')
    return
  }
  const rate = Number(form.discountRate)
  if (rate <= 0 || rate > 1) {
    toast.error('折扣率需在 0~1 之间（如 0.85 = 8.5 折）')
    return
  }
  const payload = {
    ruleName: form.ruleName.trim(),
    threshold: Number(form.threshold),
    discountRate: rate,
    status: Number(form.status),
    startTime: toLocalDateTime(form.startTime),
    endTime: toLocalDateTime(form.endTime)
  }
  formLoading.value = true
  try {
    if (editingId.value == null) {
      await addDiscountRule(payload)
      toast.success('新增优惠规则成功')
    } else {
      await updateDiscountRule(editingId.value, payload)
      toast.success('修改优惠规则成功')
    }
    formModal.value = false
    load()
  } catch (e) {
    toast.error(e.message || '保存失败')
  } finally {
    formLoading.value = false
  }
}

function askDelete(row) {
  confirm.title = '删除优惠规则'
  confirm.text = `确定删除「${row.ruleName}」吗？`
  confirm.action = async () => {
    await deleteDiscountRule(row.ruleId)
    toast.success('删除成功')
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
</script>

<template>
  <section>
    <div class="toolbar">
      <h2 class="sec-title">优惠规则</h2>
      <button class="btn btn-primary" @click="openAdd">＋ 新增规则</button>
    </div>

    <div class="card table-wrap">
      <table class="table">
        <thead>
          <tr>
            <th>编号</th>
            <th>规则名</th>
            <th>满额阈值</th>
            <th>折扣率</th>
            <th>状态</th>
            <th>有效期</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in list" :key="row.ruleId">
            <td class="num">{{ row.ruleId }}</td>
            <td>{{ row.ruleName }}</td>
            <td class="num">{{ fmtMoney(row.threshold) }}</td>
            <td class="num">{{ fmtDiscount(row.discountRate) }}</td>
            <td>
              <span :class="row.status === 1 ? 'badge badge-success' : 'badge badge-muted'">
                {{ DISCOUNT_STATUS[row.status] }}
              </span>
            </td>
            <td>
              <span class="valid-range">
                {{ fmtDateTime(row.startTime) }} ~ {{ fmtDateTime(row.endTime) }}
              </span>
            </td>
            <td>
              <div class="ops">
                <button class="btn btn-sm" @click="openEdit(row)">编辑</button>
                <button class="btn btn-sm btn-danger" @click="askDelete(row)">删除</button>
              </div>
            </td>
          </tr>
          <tr v-if="!loading && list.length === 0">
            <td colspan="7"><div class="empty">暂无优惠规则</div></td>
          </tr>
        </tbody>
      </table>
    </div>

    <Pagination :page="page" :size="size" :total="total" @change="onPageChange" />

    <!-- 新增 / 编辑 -->
    <Modal v-model="formModal" :title="editingId == null ? '新增优惠规则' : '编辑优惠规则'" :loading="formLoading" @confirm="submitForm">
      <div class="form-item">
        <label class="form-label"><span class="req">*</span> 规则名</label>
        <input v-model="form.ruleName" class="form-input" placeholder="如：满 20 享 9 折" />
      </div>
      <div class="form-row">
        <div class="form-item">
          <label class="form-label"><span class="req">*</span> 满额阈值（元）</label>
          <input v-model="form.threshold" class="form-input" type="number" min="0" step="0.01" placeholder="如 20.00" />
        </div>
        <div class="form-item">
          <label class="form-label"><span class="req">*</span> 折扣率（实付比例）</label>
          <input v-model="form.discountRate" class="form-input" type="number" min="0" max="1" step="0.001" placeholder="0.85" />
          <p class="form-hint">0.85 = 8.5 折</p>
        </div>
      </div>
      <div class="form-item">
        <label class="form-label">状态</label>
        <select v-model="form.status" class="form-select">
          <option v-for="o in DISCOUNT_STATUS_OPTIONS" :key="o.value" :value="o.value">{{ o.label }}</option>
        </select>
      </div>
      <div class="form-row">
        <div class="form-item">
          <label class="form-label">有效期起</label>
          <input v-model="form.startTime" class="form-input" type="datetime-local" />
        </div>
        <div class="form-item">
          <label class="form-label">有效期止</label>
          <input v-model="form.endTime" class="form-input" type="datetime-local" />
        </div>
      </div>
      <p class="form-hint">有效期可留空表示不限制；修改时留空会清空对应时间。</p>
    </Modal>

    <!-- 删除确认 -->
    <Modal v-model="confirm.show" :title="confirm.title" confirm-text="确认删除" danger :loading="confirm.loading" @confirm="runConfirm">
      <p class="confirm-text">{{ confirm.text }}</p>
    </Modal>
  </section>
</template>

<style scoped>
.sec-title {
  margin: 0;
  font-size: 16px;
  color: #1f2937;
}

.ops {
  display: flex;
  gap: 8px;
}

.valid-range {
  font-size: 12px;
  color: #6b7280;
  white-space: nowrap;
}

.confirm-text {
  margin: 0;
  color: #374151;
  line-height: 1.6;
}
</style>
