import customerRequest from './customerRequest'

// ==================== 顾客端接口 ====================

/** 微信登录（演示环境：code 填 wechat_openid） */
export function customerWxLogin(data) {
  return customerRequest.post('/auth/customer/wx-login', data)
}

/** 退出登录 */
export function customerLogout() {
  return customerRequest.post('/auth/logout')
}

/** 菜品列表（仅上架，公开） */
export function listDishes(params) {
  return customerRequest.get('/dishes', { params })
}

/** 取餐窗口列表（公开） */
export function listWindows() {
  return customerRequest.get('/windows')
}

/** 下单 */
export function createOrder(data) {
  return customerRequest.post('/orders', data)
}

/** 支付订单 */
export function payOrder(orderId, payMethod) {
  return customerRequest.post(`/orders/${orderId}/pay`, { payMethod })
}

/** 取消订单 */
export function cancelOrder(orderId) {
  return customerRequest.post(`/orders/${orderId}/cancel`)
}

/** 我的订单列表 */
export function listMyOrders(params) {
  return customerRequest.get('/customer/orders', { params })
}

/** 我的订单详情 */
export function getMyOrder(orderId) {
  return customerRequest.get(`/customer/orders/${orderId}`)
}

/** 我的消费记录（已支付订单） */
export function listMyPaymentRecords(params) {
  return customerRequest.get('/customer/payment-records', { params })
}
