export const ROLE_LABELS = {
  STUDENT: '学生',
  TEACHER: '教师',
  ADMIN: '管理员'
}

export const ROLE_TAG_TYPES = {
  STUDENT: 'info',
  TEACHER: 'primary',
  ADMIN: 'danger'
}

export const BOOKING_STATUS = {
  PENDING: { label: '待审批', type: 'warning' },
  APPROVED: { label: '已通过', type: 'primary' },
  REJECTED: { label: '已驳回', type: 'danger' },
  CANCELLED: { label: '已取消', type: 'info' },
  COMPLETED: { label: '已归还', type: 'success' }
}

export const BOOKING_STATUS_OPTIONS = Object.entries(BOOKING_STATUS).map(([value, item]) => ({
  value,
  label: item.label
}))

export const EQUIPMENT_STATUS = {
  AVAILABLE: { label: '可预约', type: 'success' },
  MAINTENANCE: { label: '维护中', type: 'warning' },
  DISABLED: { label: '已停用', type: 'info' }
}

export const EQUIPMENT_STATUS_OPTIONS = Object.entries(EQUIPMENT_STATUS).map(([value, item]) => ({
  value,
  label: item.label
}))

export const STATUS_COLORS = {
  PENDING: '#f59e0b',
  APPROVED: '#2563eb',
  COMPLETED: '#10b981',
  REJECTED: '#ef4444',
  CANCELLED: '#94a3b8'
}

export function bookingStatusLabel(status) {
  return BOOKING_STATUS[status]?.label || status || '-'
}

export function equipmentStatusLabel(status) {
  return EQUIPMENT_STATUS[status]?.label || status || '-'
}

export function roleLabel(role) {
  return ROLE_LABELS[role] || role || '-'
}

export function formatDateTime(value) {
  if (!value) return '-'
  return String(value).replace('T', ' ').slice(0, 19)
}

export function formatDate(value) {
  if (!value) return '-'
  return String(value).slice(0, 10)
}
