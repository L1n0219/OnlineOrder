import request from './request'

/** 员工 / 管理员登录（接口 1）*/
export function employeeLogin(data) {
  return request.post('/auth/employee/login', data)
}

/** 顾客微信登录（接口 2）*/
export function customerWxLogin(data) {
  return request.post('/auth/customer/wx-login', data)
}

/** 退出登录（接口 3）*/
export function logout() {
  return request.post('/auth/logout')
}
