// 展示格式化与枚举映射工具

// 出售总价（元 -> 万元）
export function formatWan(v) {
  const n = Number(v)
  if (v === null || v === undefined || v === '' || Number.isNaN(n)) return '-'
  return `${(n / 10000).toFixed(2)} 万`
}

// 金额（元，千分位）
export function formatYuan(v) {
  const n = Number(v)
  if (v === null || v === undefined || v === '' || Number.isNaN(n)) return '-'
  return `${n.toLocaleString('zh-CN')} 元`
}

// 租金（元/月）
export function formatRent(v) {
  const n = Number(v)
  if (v === null || v === undefined || v === '' || Number.isNaN(n)) return '-'
  return `${n.toLocaleString('zh-CN')} 元/月`
}

// 分页响应兜底：约定 data 为 {total, list}，兼容直接返回数组
export function unwrapPage(data) {
  if (Array.isArray(data)) return { list: data, total: data.length }
  const list = (data && data.list) || []
  const total = (data && typeof data.total === 'number' ? data.total : Number(data && data.total)) || 0
  return { list, total }
}

// ---------- 枚举映射（与 docs/接口与数据约定.md 第 2 节一致） ----------

// 房源状态：0 下架 1 在售(在租) 2 已交定金 3 已出售(已出租)
export const houseStatusMap = {
  0: { text: '已下架', type: 'info' },
  1: { text: '在售', type: 'success' },
  2: { text: '已交定金', type: 'warning' },
  3: { text: '已出售', type: 'danger' }
}

// 出租房源状态（3 的文案为已出租）
export const rentStatusMap = {
  0: { text: '已下架', type: 'info' },
  1: { text: '在租', type: 'success' },
  2: { text: '已交定金', type: 'warning' },
  3: { text: '已出租', type: 'danger' }
}

// 房源类型：1 出售 2 出租
export const houseTypeMap = {
  1: { text: '出售', type: 'primary' },
  2: { text: '出租', type: 'success' }
}

// 预约状态：0 待确认 1 已确认 2 已完成 3 已取消
export const appointmentStatusMap = {
  0: { text: '待确认', type: 'warning' },
  1: { text: '已确认', type: 'primary' },
  2: { text: '已完成', type: 'success' },
  3: { text: '已取消', type: 'info' }
}

// 委托类型：1 卖房 2 出租
export const entrustTypeMap = {
  1: { text: '卖房', type: 'primary' },
  2: { text: '出租', type: 'success' }
}

// 委托跟进状态：0 待跟进 1 跟进中 2 已完成
export const entrustStatusMap = {
  0: { text: '待跟进', type: 'danger' },
  1: { text: '跟进中', type: 'warning' },
  2: { text: '已完成', type: 'success' }
}

// 实勘审核状态：0 待审 1 通过 2 驳回
export const surveyStatusMap = {
  0: { text: '待审核', type: 'warning' },
  1: { text: '已通过', type: 'success' },
  2: { text: '已驳回', type: 'danger' }
}

// 钥匙动作：0 托管 1 借出 2 归还
export const keyActionMap = {
  0: { text: '托管', type: 'primary' },
  1: { text: '借出', type: 'warning' },
  2: { text: '归还', type: 'success' }
}

// 租售方式：1 整租 2 合租
export const rentTypeMap = {
  1: { text: '整租', type: 'primary' },
  2: { text: '合租', type: 'warning' }
}

// 图片类型：1 室内 2 户型图 3 小区图
export const imgTypeMap = {
  1: '室内图',
  2: '户型图',
  3: '小区图'
}

// 评价对象类型：1 经纪人 2 房源
export const reviewTargetMap = {
  1: { text: '经纪人', type: 'primary' },
  2: { text: '房源', type: 'success' }
}

// 客户类型：1 买卖客户 2 租赁客户
export const customerTypeMap = {
  1: { text: '买卖', type: 'primary' },
  2: { text: '租赁', type: 'success' }
}

// 客户状态：0 潜在 1 跟进中 2 已成交 3 已流失
export const customerStatusMap = {
  0: { text: '潜在', type: 'info' },
  1: { text: '跟进中', type: 'warning' },
  2: { text: '已成交', type: 'success' },
  3: { text: '已流失', type: 'danger' }
}

// 考勤状态：0 正常 1 迟到 2 早退 3 旷工 4 请假 5 休息
export const attendanceStatusMap = {
  0: { text: '正常', type: 'success' },
  1: { text: '迟到', type: 'warning' },
  2: { text: '早退', type: 'warning' },
  3: { text: '旷工', type: 'danger' },
  4: { text: '请假', type: 'info' },
  5: { text: '休息', type: 'info' }
}

// 请假审批状态：0 待审批 1 已批准 2 已驳回
export const leaveStatusMap = {
  0: { text: '待审批', type: 'warning' },
  1: { text: '已批准', type: 'success' },
  2: { text: '已驳回', type: 'danger' }
}

// 房源状态流水变更类型（house_status_log.change_type）
export const houseChangeTypeMap = {
  online: '上架',
  offline: '下架',
  price: '调价',
  survey: '实勘'
}
