import request from '@/utils/request'

// 认证
export const login = (data) => request.post('/auth/login', data)

// 用户
export const getUsers = (p) => request.get('/users', { params: p })
export const createUser = (d) => request.post('/users', d)
export const updateUser = (id, d) => request.put(`/users/${id}`, d)
export const deleteUser = (id) => request.delete(`/users/${id}`)
export const updatePassword = (d) => request.put('/users/password', d)
export const getMe = () => request.get('/users/me')

// 货物
export const getGoods = (p) => request.get('/goods', { params: p })
export const getAllGoods = () => request.get('/goods/all')
export const createGoods = (d) => request.post('/goods', d)
export const updateGoods = (id, d) => request.put(`/goods/${id}`, d)
export const deleteGoods = (id) => request.delete(`/goods/${id}`)
export const getCategories = () => request.get('/goods/categories')
export const createCategory = (d) => request.post('/goods/categories', d)
export const updateCategory = (id, d) => request.put(`/goods/categories/${id}`, d)
export const deleteCategory = (id) => request.delete(`/goods/categories/${id}`)

// 库存
export const getInventory = (p) => request.get('/inventory', { params: p })
export const getWarningList = () => request.get('/inventory/warning')
export const getInventoryStats = () => request.get('/inventory/stats')
export const updateWarning = (goodsId, d) => request.put(`/inventory/warning/${goodsId}`, d)

// 入库
export const getInbound = (p) => request.get('/inbound', { params: p })
export const createInbound = (d) => request.post('/inbound', d)
export const approveInbound = (id, d) => request.put(`/inbound/${id}/approve`, d)
export const deleteInbound = (id) => request.delete(`/inbound/${id}`)

// 出库
export const getOutbound = (p) => request.get('/outbound', { params: p })
export const createOutbound = (d) => request.post('/outbound', d)
export const approveOutbound = (id, d) => request.put(`/outbound/${id}/approve`, d)
export const deleteOutbound = (id) => request.delete(`/outbound/${id}`)

// 盘点
export const getStocktakes = (p) => request.get('/stocktake', { params: p })
export const createStocktake = () => request.post('/stocktake')
export const getStocktakeDetails = (id) => request.get(`/stocktake/${id}/details`)
export const submitStocktake = (id, d) => request.put(`/stocktake/${id}/submit`, d)

// 补货
export const getReplenishments = (p) => request.get('/replenishment', { params: p })
export const createReplenishment = (d) => request.post('/replenishment', d)
export const approveReplenishment = (id, d) => request.put(`/replenishment/${id}/approve`, d)
export const deleteReplenishment = (id) => request.delete(`/replenishment/${id}`)

// 大屏
export const getDashboardSummary = () => request.get('/dashboard/summary')
export const getDashboardTrend = () => request.get('/dashboard/trend')
export const getInventoryTop = () => request.get('/dashboard/inventory-top')

// 日志
export const getLogs = (p) => request.get('/logs', { params: p })
