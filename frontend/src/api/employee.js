import request from './request'

// ==================== 员工端 /api/employee ====================

/** 当前登录员工负责的取餐窗口 */
export function listMyWindows() {
  return request.get('/employee/windows')
}

/** 本窗口订单列表（可按 status 筛选：0~4，不传查全部） */
export function listOrders(params) {
  return request.get('/employee/orders', { params })
}

/** 订单详情（订单主体 + 明细） */
export function getOrderDetail(orderId) {
  return request.get(`/employee/orders/${orderId}`)
}

/** 接单：待接单 → 备餐中 */
export function acceptOrder(orderId) {
  return request.post(`/employee/orders/${orderId}/accept`)
}

/** 出餐：备餐中 → 已出餐 */
export function serveOrder(orderId) {
  return request.post(`/employee/orders/${orderId}/serve`)
}

/** 完成：已出餐 → 已完成 */
export function completeOrder(orderId) {
  return request.post(`/employee/orders/${orderId}/complete`)
}

/** 本窗口消费记录（已支付订单） */
export function listPaymentRecords() {
  return request.get('/employee/payment-records')
}
