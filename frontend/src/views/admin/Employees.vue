<script setup>
import { ref, reactive, onMounted } from 'vue'
import {
  listEmployees,
  addEmployee,
  updateEmployee,
  resetEmployeePassword,
  deleteEmployee
} from '@/api/admin'
import { useToastStore } from '@/stores/toast'
import { GENDER, GENDER_OPTIONS, ROLE_OPTIONS } from '@/constants/dicts'
import { ROLE } from '@/constants/roles'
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
const form = reactive({
  username: '',
  password: '',
  name: '',
  role: ROLE.EMPLOYEE,
  gender: 0,
  birthDate: '',
  idCardNum: ''
})

const pwdModal = ref(false)
const pwdLoading = ref(false)
const pwdId = ref(null)
const pwdForm = reactive({ newPassword: '' })

const confirm = reactive({ show: false, title: '', text: '', loading: false, action: null })

async function load() {
  loading.value = true
  try {
    const data = await listEmployees({ page: page.value, size: size.value })
    list.value = data.records || []
    total.value = data.total || 0
  } catch (e) {
    toast.error(e.message || '加载员工失败')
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
  Object.assign(form, {
    username: '',
    password: '',
    name: '',
    role: ROLE.EMPLOYEE,
    gender: 0,
    birthDate: '',
    idCardNum: ''
  })
  formModal.value = true
}

function openEdit(row) {
  editingId.value = row.employeeId
  Object.assign(form, {
    username: row.userName,
    password: '',
    name: row.name,
    role: row.role,
    gender: row.gender,
    birthDate: '',
    idCardNum: ''
  })
  formModal.value = true
}

async function submitForm() {
  formLoading.value = true
  try {
    if (editingId.value == null) {
      if (!form.username || !form.password || !form.name || !form.idCardNum) {
        toast.error('请填写账号、密码、姓名和证件号')
        return
      }
      await addEmployee({
        username: form.username.trim(),
        password: form.password,
        name: form.name.trim(),
        role: Number(form.role),
        gender: Number(form.gender),
        birthDate: form.birthDate || null,
        idCardNum: form.idCardNum.trim()
      })
      toast.success('新增员工成功')
    } else {
      if (!form.name) {
        toast.error('姓名不能为空')
        return
      }
      await updateEmployee(editingId.value, {
        name: form.name.trim(),
        role: Number(form.role),
        gender: Number(form.gender)
      })
      toast.success('修改员工信息成功')
    }
    formModal.value = false
    load()
  } catch (e) {
    toast.error(e.message || '保存失败')
  } finally {
    formLoading.value = false
  }
}

function openResetPwd(row) {
  pwdId.value = row.employeeId
  pwdForm.newPassword = ''
  pwdModal.value = true
}

async function submitResetPwd() {
  if (!pwdForm.newPassword) {
    toast.error('请输入新密码')
    return
  }
  pwdLoading.value = true
  try {
    await resetEmployeePassword(pwdId.value, pwdForm.newPassword)
    toast.success('重置密码成功')
    pwdModal.value = false
  } catch (e) {
    toast.error(e.message || '重置密码失败')
  } finally {
    pwdLoading.value = false
  }
}

function askDelete(row) {
  confirm.title = '删除员工'
  confirm.text = `确定删除员工「${row.name}」吗？`
  confirm.action = async () => {
    await deleteEmployee(row.employeeId)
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
      <h2 class="sec-title">员工列表</h2>
      <button class="btn btn-primary" @click="openAdd">＋ 新增员工</button>
    </div>

    <div class="card table-wrap">
      <table class="table">
        <thead>
          <tr>
            <th>编号</th>
            <th>账号</th>
            <th>姓名</th>
            <th>角色</th>
            <th>性别</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in list" :key="row.employeeId">
            <td class="num">{{ row.employeeId }}</td>
            <td>{{ row.userName }}</td>
            <td>{{ row.name }}</td>
            <td>
              <span :class="row.role === 2 ? 'badge badge-info' : 'badge badge-muted'">
                {{ row.role === 2 ? '管理员' : '员工' }}
              </span>
            </td>
            <td>{{ GENDER[row.gender] ?? '—' }}</td>
            <td>
              <div class="ops">
                <button class="btn btn-sm" @click="openEdit(row)">编辑</button>
                <button class="btn btn-sm" @click="openResetPwd(row)">重置密码</button>
                <button class="btn btn-sm btn-danger" @click="askDelete(row)">删除</button>
              </div>
            </td>
          </tr>
          <tr v-if="!loading && list.length === 0">
            <td colspan="6"><div class="empty">暂无员工数据</div></td>
          </tr>
        </tbody>
      </table>
    </div>

    <Pagination :page="page" :size="size" :total="total" @change="onPageChange" />

    <!-- 新增 / 编辑员工 -->
    <Modal v-model="formModal" :title="editingId == null ? '新增员工' : '编辑员工'" :loading="formLoading" @confirm="submitForm">
      <template v-if="editingId == null">
        <div class="form-row">
          <div class="form-item">
            <label class="form-label"><span class="req">*</span> 登录账号</label>
            <input v-model="form.username" class="form-input" placeholder="员工登录账号" />
          </div>
          <div class="form-item">
            <label class="form-label"><span class="req">*</span> 初始密码</label>
            <input v-model="form.password" class="form-input" type="password" placeholder="至少 6 位" />
          </div>
        </div>
        <div class="form-row">
          <div class="form-item">
            <label class="form-label"><span class="req">*</span> 姓名</label>
            <input v-model="form.name" class="form-input" placeholder="员工姓名" />
          </div>
          <div class="form-item">
            <label class="form-label"><span class="req">*</span> 证件号</label>
            <input v-model="form.idCardNum" class="form-input" placeholder="18 位证件号" maxlength="18" />
          </div>
        </div>
        <div class="form-row">
          <div class="form-item">
            <label class="form-label">角色</label>
            <select v-model="form.role" class="form-select">
              <option v-for="o in ROLE_OPTIONS" :key="o.value" :value="o.value">{{ o.label }}</option>
            </select>
          </div>
          <div class="form-item">
            <label class="form-label">性别</label>
            <select v-model="form.gender" class="form-select">
              <option v-for="o in GENDER_OPTIONS" :key="o.value" :value="o.value">{{ o.label }}</option>
            </select>
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">出生日期</label>
          <input v-model="form.birthDate" class="form-input" type="date" />
        </div>
      </template>

      <template v-else>
        <div class="form-item">
          <label class="form-label">账号（不可修改）</label>
          <input :value="form.username" class="form-input" disabled />
        </div>
        <div class="form-item">
          <label class="form-label"><span class="req">*</span> 姓名</label>
          <input v-model="form.name" class="form-input" />
        </div>
        <div class="form-row">
          <div class="form-item">
            <label class="form-label">角色</label>
            <select v-model="form.role" class="form-select">
              <option v-for="o in ROLE_OPTIONS" :key="o.value" :value="o.value">{{ o.label }}</option>
            </select>
          </div>
          <div class="form-item">
            <label class="form-label">性别</label>
            <select v-model="form.gender" class="form-select">
              <option v-for="o in GENDER_OPTIONS" :key="o.value" :value="o.value">{{ o.label }}</option>
            </select>
          </div>
        </div>
        <p class="form-hint">出生日期、证件号不在列表接口中返回，如无需修改可保持不变。</p>
      </template>
    </Modal>

    <!-- 重置密码 -->
    <Modal v-model="pwdModal" title="重置密码" :loading="pwdLoading" @confirm="submitResetPwd">
      <div class="form-item">
        <label class="form-label"><span class="req">*</span> 新密码</label>
        <input v-model="pwdForm.newPassword" class="form-input" type="password" placeholder="6~64 位" />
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
