import request from '../utils/request'

// ---------- 认证 ----------
export const login = (data) => request.post('/auth/login', data)
export const register = (data) => request.post('/auth/register', data)
export const getMe = () => request.get('/auth/me')

// ---------- 个人中心 ----------
export const getProfile = () => request.get('/profile')
export const updateProfile = (data) => request.put('/profile', data)
export const changePassword = (data) => request.put('/profile/password', data)

// ---------- 分类 / 实验室 ----------
export const getCategories = () => request.get('/categories')
export const createCategory = (data) => request.post('/admin/categories', data)
export const updateCategory = (id, data) => request.put(`/admin/categories/${id}`, data)
export const deleteCategory = (id) => request.delete(`/admin/categories/${id}`)

export const getLabs = () => request.get('/labs')
export const createLab = (data) => request.post('/admin/labs', data)
export const updateLab = (id, data) => request.put(`/admin/labs/${id}`, data)
export const deleteLab = (id) => request.delete(`/admin/labs/${id}`)

// ---------- 设备 ----------
export const getEquipment = (params) => request.get('/equipment', { params })
export const getAvailability = (id, params) => request.get(`/equipment/${id}/availability`, { params })
export const createEquipment = (data) => request.post('/admin/equipment', data)
export const updateEquipment = (id, data) => request.put(`/admin/equipment/${id}`, data)
export const deleteEquipment = (id) => request.delete(`/admin/equipment/${id}`)

// ---------- 预约 ----------
export const createBooking = (data) => request.post('/bookings', data)
export const getMyBookings = (params) => request.get('/bookings/my', { params })
export const cancelBooking = (id) => request.put(`/bookings/${id}/cancel`)
export const returnBooking = (id) => request.put(`/bookings/${id}/return`)

// ---------- 审批 ----------
export const getApprovals = (params) => request.get('/approvals/bookings', { params })
export const reviewBooking = (id, data) => request.put(`/approvals/bookings/${id}`, data)

// ---------- 用户管理 ----------
export const getUsers = (params) => request.get('/admin/users', { params })
export const createUser = (data) => request.post('/admin/users', data)
export const updateUser = (id, data) => request.put(`/admin/users/${id}`, data)
export const updateUserStatus = (id, status) => request.put(`/admin/users/${id}/status`, { status })
export const resetUserPassword = (id) => request.put(`/admin/users/${id}/reset-password`)
export const deleteUser = (id) => request.delete(`/admin/users/${id}`)

// ---------- 公告 ----------
export const getAnnouncements = (params) => request.get('/announcements', { params })
export const getAnnouncement = (id) => request.get(`/announcements/${id}`)
export const getAdminAnnouncements = (params) => request.get('/admin/announcements', { params })
export const createAnnouncement = (data) => request.post('/admin/announcements', data)
export const updateAnnouncement = (id, data) => request.put(`/admin/announcements/${id}`, data)
export const deleteAnnouncement = (id) => request.delete(`/admin/announcements/${id}`)

// ---------- 统计 ----------
export const getDashboardStats = () => request.get('/dashboard/stats')
export const getAdminOverview = () => request.get('/admin/stats/overview')
