<script setup>
import { ref, reactive, onMounted } from 'vue'
import { listDishes, addDish, updateDish, deleteDish, uploadImage } from '@/api/admin'
import { useToastStore } from '@/stores/toast'
import { DISH_STATUS, DISH_STATUS_OPTIONS } from '@/constants/dicts'
import { fmtMoney } from '@/utils/format'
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
const form = reactive({ name: '', category: '', price: '', stock: 0, status: 1, image: '' })

const fileInput = ref(null)
const uploading = ref(false)

const confirm = reactive({ show: false, title: '', text: '', loading: false, action: null })

async function load() {
  loading.value = true
  try {
    const data = await listDishes({ page: page.value, size: size.value })
    list.value = data.records || []
    total.value = data.total || 0
  } catch (e) {
    toast.error(e.message || '加载菜品失败')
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
  Object.assign(form, { name: '', category: '', price: '', stock: 0, status: 1, image: '' })
  formModal.value = true
}

function openEdit(row) {
  editingId.value = row.dishId
  Object.assign(form, {
    name: row.name,
    category: row.category,
    price: row.price,
    stock: row.stock,
    status: row.status,
    image: row.image || ''
  })
  formModal.value = true
}

function triggerUpload() {
  fileInput.value?.click()
}

async function onFileChange(e) {
  const file = e.target.files?.[0]
  e.target.value = ''
  if (!file) return
  uploading.value = true
  try {
    const data = await uploadImage(file)
    form.image = data.url
    toast.success('图片上传成功')
  } catch (err) {
    toast.error(err.message || '图片上传失败')
  } finally {
    uploading.value = false
  }
}

function viewImage(url) {
  window.open(url, '_blank')
}

async function submitForm() {
  if (!form.name || !form.category || form.price === '' || form.price === null) {
    toast.error('请填写菜品名称、分类和价格')
    return
  }
  const payload = {
    name: form.name.trim(),
    category: form.category.trim(),
    price: Number(form.price),
    stock: Number(form.stock) || 0,
    status: Number(form.status),
    // 新增：无图传 null；编辑：空串表示清空图片
    image: editingId.value == null ? form.image || null : form.image
  }
  formLoading.value = true
  try {
    if (editingId.value == null) {
      await addDish(payload)
      toast.success('新增菜品成功')
    } else {
      await updateDish(editingId.value, payload)
      toast.success('修改菜品成功')
    }
    formModal.value = false
    load()
  } catch (e) {
    toast.error(e.message || '保存失败')
  } finally {
    formLoading.value = false
  }
}

async function toggleStatus(row) {
  const next = row.status === 1 ? 0 : 1
  try {
    await updateDish(row.dishId, { status: next })
    toast.success(next === 1 ? '已上架' : '已下架')
    load()
  } catch (e) {
    toast.error(e.message || '操作失败')
  }
}

function askDelete(row) {
  confirm.title = '删除菜品'
  confirm.text = `确定删除「${row.name}」吗？此操作不可恢复。`
  confirm.action = async () => {
    await deleteDish(row.dishId)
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
      <h2 class="sec-title">菜品列表</h2>
      <button class="btn btn-primary" @click="openAdd">＋ 新增菜品</button>
    </div>

    <div class="card table-wrap">
      <table class="table">
        <thead>
          <tr>
            <th>编号</th>
            <th>图片</th>
            <th>名称</th>
            <th>分类</th>
            <th>价格</th>
            <th>库存</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in list" :key="row.dishId">
            <td class="num">{{ row.dishId }}</td>
            <td>
              <img v-if="row.image" class="thumb" :src="row.image" alt="菜品图片" @click="viewImage(row.image)" />
              <span v-else class="no-img">—</span>
            </td>
            <td>{{ row.name }}</td>
            <td>{{ row.category }}</td>
            <td class="num">{{ fmtMoney(row.price) }}</td>
            <td class="num">{{ row.stock }}</td>
            <td>
              <span :class="row.status === 1 ? 'badge badge-success' : 'badge badge-muted'">
                {{ DISH_STATUS[row.status] }}
              </span>
            </td>
            <td>
              <div class="ops">
                <button class="btn btn-sm" @click="toggleStatus(row)">
                  {{ row.status === 1 ? '下架' : '上架' }}
                </button>
                <button class="btn btn-sm" @click="openEdit(row)">编辑</button>
                <button class="btn btn-sm btn-danger" @click="askDelete(row)">删除</button>
              </div>
            </td>
          </tr>
          <tr v-if="!loading && list.length === 0">
            <td colspan="8"><div class="empty">暂无菜品数据</div></td>
          </tr>
        </tbody>
      </table>
    </div>

    <Pagination :page="page" :size="size" :total="total" @change="onPageChange" />

    <!-- 新增 / 编辑 -->
    <Modal v-model="formModal" :title="editingId == null ? '新增菜品' : '编辑菜品'" :loading="formLoading" @confirm="submitForm">
      <div class="form-item">
        <label class="form-label"><span class="req">*</span> 菜品名称</label>
        <input v-model="form.name" class="form-input" placeholder="如：番茄炒蛋" />
      </div>
      <div class="form-row">
        <div class="form-item">
          <label class="form-label"><span class="req">*</span> 分类</label>
          <input v-model="form.category" class="form-input" placeholder="如：热菜 / 主食 / 饮料" />
        </div>
        <div class="form-item">
          <label class="form-label"><span class="req">*</span> 价格（元）</label>
          <input v-model="form.price" class="form-input" type="number" min="0" step="0.01" placeholder="0.00" />
        </div>
      </div>
      <div class="form-row">
        <div class="form-item">
          <label class="form-label">库存</label>
          <input v-model="form.stock" class="form-input" type="number" min="0" step="1" />
        </div>
        <div class="form-item">
          <label class="form-label">状态</label>
          <select v-model="form.status" class="form-select">
            <option v-for="o in DISH_STATUS_OPTIONS" :key="o.value" :value="o.value">{{ o.label }}</option>
          </select>
        </div>
      </div>

      <div class="form-item">
        <label class="form-label">菜品图片</label>
        <div class="upload-row">
          <div class="upload-preview" title="点击上传图片" @click="triggerUpload">
            <img v-if="form.image" :src="form.image" alt="预览" />
            <span v-else class="upload-placeholder">＋</span>
          </div>
          <div class="upload-actions">
            <button type="button" class="btn btn-sm" :disabled="uploading" @click="triggerUpload">
              {{ uploading ? '上传中…' : '上传图片' }}
            </button>
            <button v-if="form.image" type="button" class="btn btn-sm btn-danger" @click="form.image = ''">
              移除
            </button>
          </div>
        </div>
        <p class="form-hint">支持 JPG / PNG 等图片格式，单张最大 5MB。</p>
        <input ref="fileInput" type="file" accept="image/*" hidden @change="onFileChange" />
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

.thumb {
  width: 48px;
  height: 48px;
  object-fit: cover;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  cursor: zoom-in;
  display: block;
}

.no-img {
  color: #c0c4cc;
}

.upload-row {
  display: flex;
  align-items: center;
  gap: 14px;
}

.upload-preview {
  flex: none;
  width: 96px;
  height: 96px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px dashed var(--border);
  border-radius: 10px;
  background: #fafafa;
  cursor: pointer;
  overflow: hidden;
  transition: border-color 0.15s;
}

.upload-preview:hover {
  border-color: var(--primary);
}

.upload-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.upload-placeholder {
  font-size: 28px;
  color: #c0c4cc;
}

.upload-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
</style>
