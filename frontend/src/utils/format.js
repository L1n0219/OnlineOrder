/** 金额：null/空 → "—"，否则 ¥xx.xx */
export function fmtMoney(v) {
  if (v === null || v === undefined || v === '') return '—'
  const n = Number(v)
  if (Number.isNaN(n)) return String(v)
  return '¥' + n.toFixed(2)
}

/** 完成率：0~1 比例 → "85.71%" */
export function fmtPercent(v) {
  if (v === null || v === undefined || v === '') return '—'
  const n = Number(v)
  if (Number.isNaN(n)) return String(v)
  return (n * 100).toFixed(2) + '%'
}

/** 折扣率：实付比例 0.85 → "8.5 折" */
export function fmtDiscount(v) {
  if (v === null || v === undefined || v === '') return '—'
  const n = Number(v)
  if (Number.isNaN(n)) return String(v)
  const zhe = n * 10
  return zhe.toFixed(1).replace(/\.0$/, '') + ' 折'
}

/** 日期时间："2026-01-05T12:00:00" / "2026-01-05 12:00:00" → "YYYY-MM-DD HH:mm:ss" */
export function fmtDateTime(v) {
  if (v === null || v === undefined || v === '') return '—'
  const s = String(v).replace('T', ' ')
  return s.length >= 19 ? s.slice(0, 19) : s
}

/** datetime-local "YYYY-MM-DDTHH:mm" → 后端 LocalDateTime "YYYY-MM-DDTHH:mm:ss"（JSON 用） */
export function toLocalDateTime(v) {
  if (!v) return null
  const s = String(v).trim()
  if (!s) return null
  return s.length === 16 ? s + ':00' : s
}

/** datetime-local "YYYY-MM-DDTHH:mm" → 查询参数 "YYYY-MM-DD HH:mm:ss"（query 用） */
export function toQueryDateTime(v) {
  if (!v) return undefined
  const s = String(v).trim().replace('T', ' ')
  if (!s) return undefined
  return s.length === 16 ? s + ':00' : s
}

/** 后端 LocalDateTime → datetime-local 值 "YYYY-MM-DDTHH:mm"（表单回填用） */
export function toLocalInput(v) {
  if (!v) return ''
  const s = String(v)
  return s.length >= 16 ? s.slice(0, 16) : s
}
