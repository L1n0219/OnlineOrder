import request from './request'

// ==================== 菜品管理 /api/admin/dishes ====================
export function listDishes(params) {
  return request.get('/admin/dishes', { params })
}

export function addDish(data) {
  return request.post('/admin/dishes', data)
}

export function updateDish(dishId, data) {
  return request.put(`/admin/dishes/${dishId}`, data)
}

export function deleteDish(dishId) {
  return request.delete(`/admin/dishes/${dishId}`)
}

// ==================== 窗口管理 /api/admin/windows ====================
export function listWindows(params) {
  return request.get('/admin/windows', { params })
}

export function addWindow(data) {
  return request.post('/admin/windows', data)
}

export function updateWindow(windowId, empId) {
  return request.put(`/admin/windows/${windowId}`, null, { params: { empId } })
}

export function deleteWindow(windowId) {
  return request.delete(`/admin/windows/${windowId}`)
}

// ==================== 员工管理 /api/admin/employees ====================
export function listEmployees(params) {
  return request.get('/admin/employees', { params })
}

export function addEmployee(data) {
  return request.post('/admin/employees', data)
}

export function updateEmployee(employeeId, data) {
  return request.put(`/admin/employees/${employeeId}`, data)
}

export function resetEmployeePassword(employeeId, newPassword) {
  return request.put(`/admin/employees/${employeeId}/password`, { newPassword })
}

export function deleteEmployee(employeeId) {
  return request.delete(`/admin/employees/${employeeId}`)
}

// ==================== 优惠规则 /api/admin/discount-rules ====================
export function listDiscountRules(params) {
  return request.get('/admin/discount-rules', { params })
}

export function addDiscountRule(data) {
  return request.post('/admin/discount-rules', data)
}

export function updateDiscountRule(ruleId, data) {
  return request.put(`/admin/discount-rules/${ruleId}`, data)
}

export function deleteDiscountRule(ruleId) {
  return request.delete(`/admin/discount-rules/${ruleId}`)
}

// ==================== 数据统计 /api/admin/statistics ====================
export function getStatistics(params) {
  return request.get('/admin/statistics/overview', { params })
}

export function getTopDishes(limit = 10) {
  return request.get('/admin/statistics/top-dishes', { params: { limit } })
}

// ==================== 文件上传 /api/admin/upload ====================
export function uploadImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/admin/upload/image', formData)
}
