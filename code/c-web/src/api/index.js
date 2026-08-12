import request from './request'

// C 端接口（见 docs/接口与数据约定.md 第 3 节），baseURL 已含 /api 前缀

// ===== 用户 =====
export const register = (data) => request.post('/user/register', data) // {phone, password, nickname}
export const login = (data) => request.post('/user/login', data) // {phone, password} → {token, userInfo}

// ===== 楼盘字典 =====
export const getCityTree = () => request.get('/dict/cities') // 城市→区域→商圈树

// ===== 小区 =====
export const getCommunityList = (params) => request.get('/community/list', { params }) // bizcircleId/keyword/page/size
export const getCommunityDetail = (id) => request.get(`/community/${id}`)

// ===== 房源 =====
// 出售列表：bizcircleId/keyword/layout/minPrice/maxPrice/minArea/maxArea/orientation/tag/sort/page/size
export const getSellList = (params) => request.get('/house/sell/list', { params })
export const getSellDetail = (id) => request.get(`/house/sell/${id}`)
// 出租列表：参数同出售，另有 rentType（1 整租 2 合租）
export const getRentList = (params) => request.get('/house/rent/list', { params })
export const getRentDetail = (id) => request.get(`/house/rent/${id}`)
// 地图找房点位：type=sell/rent&bizcircleId= → {bizcircleId,name,lng,lat,count,avgPrice}
export const getMapPoints = (params) => request.get('/house/map-points', { params })

// ===== 收藏 / 预约 / 委托 =====
export const toggleFavorite = (houseType, houseId) => request.post(`/favorite/${houseType}/${houseId}`) // 收藏/取消（切换）
export const getMyFavorites = () => request.get('/favorite/my')
export const createAppointment = (data) => request.post('/appointment', data) // {houseType, houseId, appointTime, remark}
export const getMyAppointments = () => request.get('/appointment/my')
export const cancelAppointment = (id) => request.post(`/appointment/${id}/cancel`)
export const createEntrust = (data) => request.post('/entrust', data) // {entrustType, communityName, layout, area, expectPrice, contactPhone}
