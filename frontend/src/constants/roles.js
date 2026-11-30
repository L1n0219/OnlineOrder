// 角色常量：与后端 RoleEnum 的 code 保持一致
// RoleEnum.EMPLOYEE = 1, RoleEnum.ADMIN = 2
export const ROLE = {
  EMPLOYEE: 1,
  ADMIN: 2
}

export const ROLE_LABEL = {
  [ROLE.EMPLOYEE]: '员工',
  [ROLE.ADMIN]: '管理员'
}

// 各角色登录后的首页
export const ROLE_HOME = {
  [ROLE.EMPLOYEE]: '/employee',
  [ROLE.ADMIN]: '/admin'
}

/** 根据后端返回的 role 计算首页路径；未知角色一律按员工处理 */
export function homePathForRole(role) {
  return ROLE_HOME[Number(role)] || '/employee'
}

/** 角色 code → 中文名 */
export function roleLabel(role) {
  return ROLE_LABEL[Number(role)] || '员工'
}
