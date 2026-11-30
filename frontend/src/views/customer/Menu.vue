<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { listDishes, listWindows, createOrder } from '@/api/customer'
import { useToastStore } from '@/stores/toast'
import { fmtMoney } from '@/utils/format'
import Modal from '@/components/Modal.vue'

const toast = useToastStore()

const dishes = ref([])
const windows = ref([])
const loading = ref(false)

const activeCategory = ref('')
const cart = reactive({})

const orderModal = ref(false)
const orderLoading = ref(false)
const orderForm = reactive({ windowId: '', tableNo: '' })

const dishMap = computed(() => {
  const m = {}
  dishes.value.forEach((d) => (m[d.dishId] = d))
  return m
})

const categories = computed(() => [...new Set(dishes.value.map((d) => d.category))])

const filteredDishes = computed(() => {
  if (!activeCategory.value) return dishes.value
  return dishes.value.filter((d) => d.category === activeCategory.value)
})

const cartItems = computed(() =>
  Object.entries(cart)
    .map(([dishId, quantity]) => ({ dish: dishMap.value[dishId], quantity }))
    .filter((it) => it.dish && it.quantity > 0)
)

const cartCount = computed(() => cartItems.value.reduce((s, it) => s + it.quantity, 0))
const cartTotal = computed(() => cartItems.value.reduce((s, it) => s + Number(it.dish.price) * it.quantity, 0))

async function loadDishes() {
  loading.value = true
  try {
    const data = await listDishes({ page: 1, size: 100 })
    dishes.value = data.records || []
  } catch (e) {
    toast.error(e.message || '加载菜品失败')
  } finally {
    loading.value = false
  }
}

async function loadWindows() {
  try {
    windows.value = (await listWindows()) || []
  } catch (e) {
    // 窗口加载失败不阻塞点餐
  }
}

onMounted(() => {
  loadDishes()
  loadWindows()
})

function qty(dishId) {
  return cart[dishId] || 0
}

function add(dish) {
  const cur = cart[dish.dishId] || 0
  if (cur >= dish.stock) {
    toast.error('库存不足')
    return
  }
  cart[dish.dishId] = cur + 1
}

function dec(dish) {
  const cur = cart[dish.dishId] || 0
  if (cur <= 1) {
    delete cart[dish.dishId]
  } else {
    cart[dish.dishId] = cur - 1
  }
}

function openOrder() {
  if (cartCount.value === 0) {
    toast.error('请先选择菜品')
    return
  }
  if (windows.value.length === 0) {
    loadWindows()
    toast.error('暂无可选窗口，请稍后重试')
    return
  }
  orderForm.windowId = ''
  orderForm.tableNo = ''
  orderModal.value = true
}

async function submitOrder() {
  if (!orderForm.windowId) {
    toast.error('请选择取餐窗口')
    return
  }
  const items = cartItems.value.map((it) => ({ dishId: it.dish.dishId, quantity: it.quantity }))
  orderLoading.value = true
  try {
    const data = await createOrder({
      windowId: Number(orderForm.windowId),
      tableNo: orderForm.tableNo.trim() || null,
      items
    })
    Object.keys(cart).forEach((k) => delete cart[k])
    orderModal.value = false
    toast.success(`下单成功，实付 ${fmtMoney(data.payableAmount)}${data.discountRuleName ? '（已享优惠）' : ''}`)
  } catch (e) {
    toast.error(e.message || '下单失败')
  } finally {
    orderLoading.value = false
  }
}
</script>

<template>
  <section>
    <!-- 分类筛选 -->
    <div class="cats">
      <button class="cat" :class="{ active: activeCategory === '' }" @click="activeCategory = ''">全部</button>
      <button
        v-for="c in categories"
        :key="c"
        class="cat"
        :class="{ active: activeCategory === c }"
        @click="activeCategory = c"
      >
        {{ c }}
      </button>
    </div>

    <!-- 菜品列表 -->
    <div v-if="filteredDishes.length" class="dish-grid">
      <div v-for="d in filteredDishes" :key="d.dishId" class="dish-card">
        <div class="dish-img">
          <img v-if="d.image" :src="d.image" :alt="d.name" />
          <span v-else class="img-placeholder">🍱</span>
        </div>
        <div class="dish-body">
          <strong class="dish-name">{{ d.name }}</strong>
          <span class="dish-stock">库存 {{ d.stock }}</span>
          <div class="dish-foot">
            <span class="dish-price">{{ fmtMoney(d.price) }}</span>
            <div v-if="qty(d.dishId) > 0" class="stepper">
              <button class="step-btn" @click="dec(d)">−</button>
              <span class="step-num">{{ qty(d.dishId) }}</span>
              <button class="step-btn" @click="add(d)">＋</button>
            </div>
            <button v-else class="add-btn" @click="add(d)">加入</button>
          </div>
        </div>
      </div>
    </div>
    <div v-else-if="!loading" class="empty">暂无菜品</div>

    <!-- 底部购物车栏 -->
    <div v-if="cartCount > 0" class="cart-bar">
      <div class="cart-info">
        <span class="cart-icon">🛒</span>
        <span class="cart-count">{{ cartCount }} 件</span>
        <span class="cart-total">{{ fmtMoney(cartTotal) }}</span>
      </div>
      <button class="cart-btn" @click="openOrder">去下单</button>
    </div>

    <!-- 下单弹窗 -->
    <Modal v-model="orderModal" title="确认下单" confirm-text="提交订单" :loading="orderLoading" @confirm="submitOrder">
      <div class="form-item">
        <label class="form-label"><span class="req">*</span> 取餐窗口</label>
        <select v-model="orderForm.windowId" class="form-select">
          <option value="" disabled>请选择窗口</option>
          <option v-for="w in windows" :key="w.windowId" :value="w.windowId">{{ w.windowId }} 号窗口</option>
        </select>
      </div>
      <div class="form-item">
        <label class="form-label">桌号（堂食填，打包留空）</label>
        <input v-model="orderForm.tableNo" class="form-input" placeholder="如 A01" />
      </div>

      <div class="summary">
        <div v-for="it in cartItems" :key="it.dish.dishId" class="summary-item">
          <span>{{ it.dish.name }} × {{ it.quantity }}</span>
          <span>{{ fmtMoney(Number(it.dish.price) * it.quantity) }}</span>
        </div>
        <div class="summary-total">
          <span>合计</span>
          <span>{{ fmtMoney(cartTotal) }}</span>
        </div>
        <p class="form-hint">下单时将自动匹配最优优惠。</p>
      </div>
    </Modal>
  </section>
</template>

<style scoped>
.cats {
  display: flex;
  gap: 8px;
  margin-bottom: 14px;
  overflow-x: auto;
  padding-bottom: 4px;
}

.cat {
  flex: none;
  padding: 6px 14px;
  border: 1px solid var(--border);
  border-radius: 999px;
  background: #fff;
  color: #6b7280;
  font-size: 13px;
  cursor: pointer;
}

.cat.active {
  background: linear-gradient(135deg, #ff8a3d 0%, #ff5f2e 100%);
  border-color: transparent;
  color: #fff;
}

.dish-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
  gap: 14px;
}

.dish-card {
  background: #fff;
  border: 1px solid #f0f0f0;
  border-radius: 14px;
  overflow: hidden;
}

.dish-img {
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff7f2;
}

.dish-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.img-placeholder {
  font-size: 40px;
}

.dish-body {
  padding: 12px;
}

.dish-name {
  display: block;
  font-size: 14px;
  color: #1f2937;
}

.dish-stock {
  display: block;
  margin-top: 2px;
  font-size: 12px;
  color: #9ca3af;
}

.dish-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 10px;
}

.dish-price {
  font-size: 15px;
  font-weight: 700;
  color: #ff5f2e;
}

.add-btn {
  padding: 5px 14px;
  border: none;
  border-radius: 999px;
  font-size: 13px;
  color: #fff;
  background: linear-gradient(135deg, #ff8a3d 0%, #ff5f2e 100%);
  cursor: pointer;
}

.stepper {
  display: flex;
  align-items: center;
  gap: 8px;
}

.step-btn {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #e5e7eb;
  border-radius: 50%;
  background: #fff;
  color: #374151;
  font-size: 15px;
  cursor: pointer;
}

.step-num {
  min-width: 16px;
  text-align: center;
  font-size: 14px;
  color: #1f2937;
}

.cart-bar {
  position: fixed;
  left: 50%;
  transform: translateX(-50%);
  bottom: 64px;
  z-index: 20;
  width: calc(100% - 32px);
  max-width: 648px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background: #1f2937;
  border-radius: 999px;
  box-shadow: 0 10px 24px rgba(0, 0, 0, 0.2);
}

.cart-info {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #fff;
  font-size: 14px;
}

.cart-total {
  font-weight: 700;
  color: #ffb38a;
}

.cart-btn {
  padding: 8px 20px;
  border: none;
  border-radius: 999px;
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  background: linear-gradient(135deg, #ff8a3d 0%, #ff5f2e 100%);
  cursor: pointer;
}

.summary {
  margin-top: 4px;
  border-top: 1px solid #f0f0f0;
  padding-top: 12px;
}

.summary-item {
  display: flex;
  justify-content: space-between;
  padding: 4px 0;
  font-size: 13px;
  color: #6b7280;
}

.summary-total {
  display: flex;
  justify-content: space-between;
  padding-top: 10px;
  margin-top: 6px;
  border-top: 1px dashed #f0f0f0;
  font-size: 14px;
  font-weight: 700;
  color: #1f2937;
}
</style>
