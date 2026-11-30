<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { listWindows, addWindow, updateWindow, deleteWindow, listEmployees } from '@/api/admin'
import { useToastStore } from '@/stores/toast'
import Modal from '@/components/Modal.vue'
import Pagination from '@/components/Pagination.vue'

const toast = useToastStore()

const list = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const loading = ref(false)

const employees = ref([])
const empMap = computed(() => {
  const m = {}
  employees.value.forEach((e) => {
    m[e.employeeId] = e
  })
  return m
})

const formModal = ref(false)
const formLoading = ref(false)
const editingId = ref(null)
const form = reactive({ empId: '' })

const confirm = reactive({ show: false, title: '', text: '', loading: false, action: null })

function empLabel(id) {
  const e = empMap.value[id]
  return e ? `${e.name}（${e.userName}）` : `编号 ${id}`
}

async function load() {
  loading.value = true
  try {
    const data = await listWindows({ page: page.value, size: size.value })
    list.value = data.records || []
    total.value = data.total || 0
  } catch (e) {
    toast.error(e.message || '加载窗口失败')
  } finally {
    loading.value = false
  }
}

async function loadEmployees() {
  try {
    const data = await listEmployees({ page: 1, size: 100 })
    employees.value = data.records || []
  } catch (e) {
    // 员工列表加载失败不阻塞窗口列表
  }
}

onMounted(() => {
  load()
  loadEmployees()
})

function onPageChange(p, s) {
  page.value = p
  size.value = s
  load()
}

function openAdd() {
  editingId.value = null
  form.empId = ''
  formModal.value = true
}

function openEdit(row) {
  editingId.value = row.windowId
  form.empId = row.employeeId
  formModal.value = true
}

async function submitForm() {
  if (!form.empId) {
    toast.error('请选择负责员工')
    return
  }
  formLoading.value = true
  try {
    if (editingId.value == null) {
      await addWindow({ empId: Number(form.empId) })
      toast.success('新增窗口成功')
    } else {
      await updateWindow(editingId.value, Number(form.empId))
      toast.success('修改负责人成功')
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
  confirm.title = '删除窗口'
  confirm.text = `确定删除 ${row.windowId} 号窗口吗？`
  confirm.action = async () => {
    await deleteWindow(row.windowId)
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
      <h2 class="sec-title">取餐窗口</h2>
      <button class="btn btn-primary" @click="openAdd">＋ 新增窗口</button>
    </div>

    <div class="card table-wrap">
      <table class="table">
        <thead>
          <tr>
            <th>窗口编号</th>
            <th>负责员工</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in list" :key="row.windowId">
            <td class="num">{{ row.windowId }}</td>
            <td>{{ empLabel(row.employeeId) }}</td>
            <td>
              <div class="ops">
                <button class="btn btn-sm" @click="openEdit(row)">修改负责人</button>
                <button class="btn btn-sm btn-danger" @click="askDelete(row)">删除</button>
              </div>
            </td>
          </tr>
          <tr v-if="!loading && list.length === 0">
            <td colspan="3"><div class="empty">暂无窗口数据</div></td>
          </tr>
        </tbody>
      </table>
    </div>

    <Pagination :page="page" :size="size" :total="total" @change="onPageChange" />

    <!-- 新增 / 修改负责人 -->
    <Modal v-model="formModal" :title="editingId == null ? '新增窗口' : '修改负责员工'" :loading="formLoading" @confirm="submitForm">
      <div class="form-item">
        <label class="form-label"><span class="req">*</span> 负责员工</label>
        <select v-model="form.empId" class="form-select">
          <option value="" disabled>请选择员工</option>
          <option v-for="e in employees" :key="e.employeeId" :value="e.employeeId">
            {{ e.name }}（{{ e.userName }}）
          </option>
        </select>
        <p class="form-hint">若列表为空，请先在「员工管理」中添加员工。</p>
      </div>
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

.confirm-text {
  margin: 0;
  color: #374151;
  line-height: 1.6;
}
</style>
