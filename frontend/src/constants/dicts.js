import { ROLE } from './roles'

// 各枚举 code → 中文名（与后端枚举 code 一致）
export const DISH_STATUS = { 0: '下架', 1: '上架' }
export const DISCOUNT_STATUS = { 0: '停用', 1: '启用' }
export const GENDER = { 0: '未知', 1: '男', 2: '女' }
export const ORDER_STATUS = { 0: '待接单', 1: '备餐中', 2: '已出餐', 3: '已完成', 4: '已取消' }
export const PAY_METHOD = { 1: '微信', 2: '支付宝', 3: '其他' }

// 下拉选项
export const DISH_STATUS_OPTIONS = [
  { value: 1, label: '上架' },
  { value: 0, label: '下架' }
]

export const DISCOUNT_STATUS_OPTIONS = [
  { value: 1, label: '启用' },
  { value: 0, label: '停用' }
]

export const GENDER_OPTIONS = [
  { value: 0, label: '未知' },
  { value: 1, label: '男' },
  { value: 2, label: '女' }
]

export const ROLE_OPTIONS = [
  { value: ROLE.EMPLOYEE, label: '员工' },
  { value: ROLE.ADMIN, label: '管理员' }
]
