// 管理端接口集合，路径与 docs/接口与数据约定.md 第 4 节严格一致
import request from './request.js'

// ---------- 登录 ----------
export function login(data) {
  return request.post('/admin/login', data)
}

// ---------- 数据看板 ----------
export function getOverview() {
  return request.get('/admin/stats/overview')
}

// ---------- 出售房源 ----------
export function getSellList(params) {
  return request.get('/admin/house/sell', { params })
}
export function createSell(data) {
  return request.post('/admin/house/sell', data)
}
export function updateSell(id, data) {
  return request.put(`/admin/house/sell/${id}`, data)
}
export function deleteSell(id) {
  return request.delete(`/admin/house/sell/${id}`)
}
export function updateSellStatus(id, status) {
  return request.put(`/admin/house/sell/${id}/status`, { status })
}
export function updateSellPrice(id, totalPrice) {
  return request.put(`/admin/house/sell/${id}/price`, { totalPrice })
}

// ---------- 出租房源（同出售四组） ----------
export function getRentList(params) {
  return request.get('/admin/house/rent', { params })
}
export function createRent(data) {
  return request.post('/admin/house/rent', data)
}
export function updateRent(id, data) {
  return request.put(`/admin/house/rent/${id}`, data)
}
export function deleteRent(id) {
  return request.delete(`/admin/house/rent/${id}`)
}
export function updateRentStatus(id, status) {
  return request.put(`/admin/house/rent/${id}/status`, { status })
}
// 出租调价：与出售同构，字段为租金 rentPrice
export function updateRentPrice(id, rentPrice) {
  return request.put(`/admin/house/rent/${id}/price`, { rentPrice })
}

// ---------- 房屋资源池 ----------
export function getSellPool(params) {
  return request.get('/admin/house/sell/pool', { params })
}
export function getRentPool(params) {
  return request.get('/admin/house/rent/pool', { params })
}

// ---------- 房源下拉选项（实勘/钥匙等） ----------
export function getSellOptions() {
  return request.get('/admin/house/sell/options')
}
export function getRentOptions() {
  return request.get('/admin/house/rent/options')
}

// ---------- 经纪人下拉选项 ----------
export function getAgentOptions() {
  return request.get('/admin/agent/options')
}

// ---------- 预约管理 ----------
export function getAppointmentList(params) {
  return request.get('/admin/appointment/list', { params })
}
export function confirmAppointment(id) {
  return request.put(`/admin/appointment/${id}/confirm`)
}
export function completeAppointment(id) {
  return request.put(`/admin/appointment/${id}/complete`)
}
export function cancelAppointment(id) {
  return request.put(`/admin/appointment/${id}/cancel`)
}

// ---------- 委托管理 ----------
export function getEntrustList(params) {
  return request.get('/admin/entrust/list', { params })
}
export function followEntrust(id, status) {
  return request.put(`/admin/entrust/${id}/follow`, { status })
}

// ---------- 小区管理 ----------
export function getCommunityList(params) {
  return request.get('/admin/community', { params })
}
export function createCommunity(data) {
  return request.post('/admin/community', data)
}
// 小区楼栋户室树（录入房源用）
export function getCommunityUnits(id) {
  return request.get(`/admin/community/${id}/units`)
}

// ---------- 实勘管理 ----------
export function getSurveyList(params) {
  return request.get('/admin/survey', { params })
}
export function createSurvey(data) {
  return request.post('/admin/survey', data)
}
export function auditSurvey(id, status) {
  return request.put(`/admin/survey/${id}/audit`, { status })
}

// ---------- 钥匙管理 ----------
export function getKeyList(params) {
  return request.get('/admin/key', { params })
}
export function createKeyRecord(data) {
  return request.post('/admin/key', data)
}

// ---------- 评价管理 ----------
export function getReviewList(params) {
  return request.get('/admin/review/list', { params })
}

// ---------- 客户管理（V1.1，约定 4.1 节） ----------
export function getCustomerList(params) {
  return request.get('/admin/customer/list', { params })
}
export function createCustomer(data) {
  return request.post('/admin/customer', data)
}
export function updateCustomer(id, data) {
  return request.put(`/admin/customer/${id}`, data)
}
export function deleteCustomer(id) {
  return request.delete(`/admin/customer/${id}`)
}
// 跟进记录（时间倒序，含经纪人姓名）
export function getCustomerFollows(id) {
  return request.get(`/admin/customer/${id}/follows`)
}
// 添加跟进；客户 status 为 0 时后端自动置 1（跟进中）
export function addCustomerFollow(id, content) {
  return request.post(`/admin/customer/${id}/follow`, { content })
}

// ---------- 员工考勤（V1.1，约定 4.2 节） ----------
export function attendanceCheckIn() {
  return request.post('/admin/attendance/check-in')
}
export function attendanceCheckOut() {
  return request.post('/admin/attendance/check-out')
}
export function getAttendanceList(params) {
  return request.get('/admin/attendance/list', { params })
}
// 管理员标记：{status, remark?}（3 旷工 / 5 休息 / 0 正常）
export function markAttendanceStatus(id, data) {
  return request.put(`/admin/attendance/${id}/status`, data)
}
// 月度统计 {normal, late, early, absent, leave, rest}
export function getAttendanceStats(params) {
  return request.get('/admin/attendance/stats', { params })
}

// ---------- 请假管理（V1.1，约定 4.2 节） ----------
export function getLeaveList(params) {
  return request.get('/admin/leave/list', { params })
}
export function createLeave(data) {
  return request.post('/admin/leave', data)
}
// 审批 {status}（admin）；批准时后端将覆盖日期范围的考勤置为 4 请假
export function auditLeave(id, status) {
  return request.put(`/admin/leave/${id}/audit`, { status })
}

// ---------- 房源详情（管理端聚合视图，V1.1，约定 4.3 节） ----------
export function getSellAdminDetail(id) {
  return request.get(`/admin/house/sell/${id}`)
}
export function getRentAdminDetail(id) {
  return request.get(`/admin/house/rent/${id}`)
}

// ---------- C 端公开接口（后台借用，无需登录，见约定第 3 节 ★） ----------
// 城市→区域→商圈树（新增小区选择商圈用）
export function getDictCities() {
  return request.get('/dict/cities')
}
// 房源详情（编辑房源时回显图片列表用）
export function getSellDetail(id) {
  return request.get(`/house/sell/${id}`)
}
export function getRentDetail(id) {
  return request.get(`/house/rent/${id}`)
}

// ---------- 系统管理（V2.2，约定 4.4 节） ----------
// 当前用户可见菜单树（按角色授权过滤）
export function getMyMenus() {
  return request.get('/admin/menu/my')
}
// 全量菜单树（含停用，admin）
export function getMenuTree() {
  return request.get('/admin/menu/tree')
}
export function createMenu(data) {
  return request.post('/admin/menu', data)
}
export function updateMenu(id, data) {
  return request.put(`/admin/menu/${id}`, data)
}
export function deleteMenu(id) {
  return request.delete(`/admin/menu/${id}`)
}

// 角色与授权（admin）
export function getRoleList() {
  return request.get('/admin/role/list')
}
export function createRole(data) {
  return request.post('/admin/role', data)
}
export function updateRole(id, data) {
  return request.put(`/admin/role/${id}`, data)
}
export function deleteRole(id) {
  return request.delete(`/admin/role/${id}`)
}
// 角色菜单授权（整体覆盖）：{menuIds: []}
export function assignRoleMenus(id, menuIds) {
  return request.put(`/admin/role/${id}/menus`, { menuIds })
}

// 员工管理（admin）
export function getStaffList(params) {
  return request.get('/admin/staff/list', { params })
}
export function createStaff(data) {
  return request.post('/admin/staff', data)
}
export function updateStaff(id, data) {
  return request.put(`/admin/staff/${id}`, data)
}
export function deleteStaff(id) {
  return request.delete(`/admin/staff/${id}`)
}

// ---------- 小区楼栋户室维护 ----------
export function getCommunityDetail(id) {
  return request.get(`/admin/community/${id}`)
}
export function updateCommunity(id, data) {
  return request.put(`/admin/community/${id}`, data)
}
export function deleteCommunity(id) {
  return request.delete(`/admin/community/${id}`)
}
export function getCommunityBuildings(id) {
  return request.get(`/admin/community/${id}/buildings`)
}
export function createBuilding(id, data) {
  return request.post(`/admin/community/${id}/buildings`, null, { params: data })
}
export function updateBuilding(buildingId, data) {
  return request.put(`/admin/community/buildings/${buildingId}`, null, { params: data })
}
export function deleteBuilding(buildingId) {
  return request.delete(`/admin/community/buildings/${buildingId}`)
}
export function getBuildingUnits(buildingId) {
  return request.get(`/admin/community/buildings/${buildingId}/units`)
}
export function createUnit(buildingId, data) {
  return request.post(`/admin/community/buildings/${buildingId}/units`, null, { params: data })
}
export function updateUnit(unitId, data) {
  return request.put(`/admin/community/units/${unitId}`, null, { params: data })
}
export function deleteUnit(unitId) {
  return request.delete(`/admin/community/units/${unitId}`)
}
