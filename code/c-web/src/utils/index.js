// 通用工具与数据适配层
// 约定文档只约束了接口结构与表字段（蛇形），后端 JSON 可能是蛇形或驼峰，
// 这里统一做防御性取值，把接口数据适配成视图层固定字段，避免模板里到处判空。

// 从对象中按顺序取第一个「非空」的字段值
export function pick(obj, ...keys) {
  if (!obj) return undefined
  for (const k of keys) {
    if (obj[k] !== undefined && obj[k] !== null && obj[k] !== '') return obj[k]
  }
  return undefined
}

// 占位图（接口图片为占位 URL，加载失败或为空时使用）
export const PLACEHOLDER_IMG = 'data:image/svg+xml;charset=utf-8,' + encodeURIComponent(
  '<svg xmlns="http://www.w3.org/2000/svg" width="400" height="300">' +
  '<rect width="100%" height="100%" fill="#eef1f3"/>' +
  '<text x="50%" y="50%" font-size="22" fill="#9aa5ad" text-anchor="middle" dominant-baseline="middle" font-family="sans-serif">代老大的房产</text>' +
  '</svg>'
)

// <img @error="onImgError">：图片加载失败时替换为占位图
export function onImgError(e) {
  if (e && e.target && e.target.src !== PLACEHOLDER_IMG) {
    e.target.src = PLACEHOLDER_IMG
  }
}

// tags 在库表中为逗号分隔字符串（见约定 house_sell.tags），防御兼容数组
export function splitTags(tags) {
  if (Array.isArray(tags)) return tags.filter(Boolean)
  if (typeof tags === 'string') return tags.split(',').map(t => t.trim()).filter(Boolean)
  return []
}

// 金额单位换算：出售总价/单价单位为元（约定第 1 节），展示用「万」
export function formatWan(yuan) {
  if (yuan === null || yuan === undefined || yuan === '') return '-'
  const w = Number(yuan) / 10000
  if (Number.isNaN(w)) return '-'
  return Number.isInteger(w) ? String(w) : w.toFixed(1)
}

// 城市→区域→商圈树适配
export function normalizeCityTree(data) {
  const cities = Array.isArray(data) ? data : (data && data.list) || []
  return cities.map(c => ({
    id: c.id,
    name: c.name,
    districts: (c.children || c.districts || []).map(d => ({
      id: d.id,
      name: d.name,
      bizcircles: (d.children || d.bizcircles || []).map(b => ({ id: b.id, name: b.name }))
    }))
  }))
}

// 房源列表项 / 摘要适配；type: 'sell' | 'rent'
export function normalizeHouse(item = {}, type = 'sell') {
  return {
    id: item.id,
    type,
    title: item.title || '',
    layout: item.layout || '',
    area: item.area,
    orientation: item.orientation || '',
    floorInfo: pick(item, 'floor_info', 'floorInfo') || '',
    decoration: item.decoration || '',
    totalPrice: pick(item, 'total_price', 'totalPrice'),
    unitPrice: pick(item, 'unit_price', 'unitPrice'),
    rentPrice: pick(item, 'rent_price', 'rentPrice'),
    rentType: Number(pick(item, 'rent_type', 'rentType')) || null,
    deposit: item.deposit || '',
    communityId: pick(item, 'community_id', 'communityId'),
    communityName: pick(item, 'community_name', 'communityName') || (item.community && item.community.name) || '',
    tags: splitTags(item.tags),
    // 列表项含首图（约定），字段名做多种防御
    cover: pick(item, 'first_image', 'firstImage', 'cover', 'cover_url', 'coverUrl', 'image', 'img') || '',
    createTime: pick(item, 'create_time', 'createTime') || ''
  }
}

// 小区适配
export function normalizeCommunity(c = {}) {
  return {
    id: c.id,
    name: c.name || '',
    address: c.address || '',
    buildYear: pick(c, 'build_year', 'buildYear') || '',
    avgPrice: pick(c, 'avg_price', 'avgPrice'),
    lng: c.lng,
    lat: c.lat,
    bizcircleId: pick(c, 'bizcircle_id', 'bizcircleId')
  }
}

// 经纪人适配
export function normalizeAgent(a) {
  if (!a) return null
  return {
    id: a.id,
    name: a.name || '',
    phone: a.phone || '',
    storeName: pick(a, 'store_name', 'storeName') || '',
    title: a.title || '',
    score: a.score
  }
}

// 调价历史适配（来源表 house_price_log）
export function normalizePriceLog(log = {}) {
  return {
    oldPrice: pick(log, 'old_price', 'oldPrice'),
    newPrice: pick(log, 'new_price', 'newPrice'),
    time: pick(log, 'create_time', 'createTime') || '',
    createdBy: pick(log, 'created_by', 'createdBy') || ''
  }
}

// 房源详情适配
// 约定：详情 = 房源 + 小区信息 + 图片列表 + 调价历史 + 维护经纪人 + 同小区在售/在租前 5
export function normalizeDetail(data = {}, type = 'sell') {
  const rawHouse = data.house || data
  const rawImages = data.images || rawHouse.images || []
  const rawLogs = pick(data, 'priceLogs', 'priceHistory', 'price_logs') || rawHouse.priceLogs || []
  const rawRelated = pick(data, 'sameCommunity', 'sameCommunityHouses', 'related', 'relatedHouses') || []
  const rawCommunity = data.community || rawHouse.community || null
  return {
    house: normalizeHouse(rawHouse, type),
    community: rawCommunity ? normalizeCommunity(rawCommunity) : null,
    images: rawImages.map(it => (typeof it === 'string' ? it : (it.url || it.img || ''))).filter(Boolean),
    priceLogs: rawLogs.map(normalizePriceLog),
    agent: normalizeAgent(data.agent || rawHouse.agent),
    related: rawRelated.map(h => normalizeHouse(h, type))
  }
}

// 预约状态：0 待确认 1 已确认 2 已完成 3 已取消（约定 appointment.status）
export function apptStatusText(s) {
  return ({ 0: '待确认', 1: '已确认', 2: '已完成', 3: '已取消' })[Number(s)] || '未知'
}
export function apptStatusType(s) {
  return ({ 0: 'warning', 1: 'success', 2: 'info', 3: 'danger' })[Number(s)] || 'info'
}
