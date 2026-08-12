# HousePro 文件功能说明 · 02 C 端找房 Web（c-web）

链家绿（#00AE66）风格的找房 C 端，Vue 3 + Vite 5 + vue-router + axios + Element Plus。

## 根文件
- `package.json`：依赖清单（vue ^3.4.38、vue-router ^4.4.3、axios ^1.7.7、element-plus ^2.7.8、vite ^5.4.2）
- `vite.config.js`：`@` 别名；devServer proxy `/api` → `http://localhost:8080`
- `index.html`：SPA 入口
- `README.md`：启动方式、页面清单、已知妥协点

## src/ 基础层
| 文件 | 作用 |
|---|---|
| `main.js` | 全量注册 Element Plus（zh-cn），挂载路由 |
| `api/request.js` | axios 封装：baseURL `/api`、注入 Bearer token、统一解 `{code,msg,data}`、401 清 token 跳登录（带 redirect） |
| `api/index.js` | C 端全部接口方法（用户/字典/小区/房源/地图点位/收藏/预约/委托） |
| `store/index.js` | 轻量响应式状态：token/userInfo/楼盘字典，localStorage 持久化 |
| `router/index.js` | 10 条路由 + 登录守卫 + 页面标题 |
| `utils/index.js` | 数据适配层：蛇形/驼峰防御取值 `pick`、normalize 系列、元↔万换算、占位图、预约状态文案 |
| `styles/main.css` | 链家绿全局主题（含 Element 主色变量覆盖）+ 筛选面板/卡片/详情公共样式 |

## src/components/（5 个）
- `AppHeader.vue`：logo、城市选择、导航高亮、登录态
- `AppFooter.vue`：页脚
- `HouseCard.vue`：出售/出租通用房源卡片（首图/标题/户型面积/总价/单价/标签）
- `FilterRow.vue`：通用筛选行
- `AppointmentDialog.vue`：预约看房弹窗（两个详情页复用）

## src/views/（10 个页面）
| 页面 | 功能 |
|---|---|
| `Home.vue` | 城市选择、大搜索框、业务入口、精选房源推荐 |
| `SellList.vue` | 二手房列表：区域/商圈联动、总价/户型/面积/朝向/标签筛选、排序 tab、分页、筛选同步 URL query |
| `RentList.vue` | 租房列表：同构，筛选换租金区间、整租/合租 |
| `SellDetail.vue` | 出售详情：图片画廊、属性表格、调价时间线、小区卡、经纪人卡、同小区推荐、预约/收藏/举报占位 |
| `RentDetail.vue` | 出租详情：同构 |
| `MapSearch.vue` | 左列表 + 右占位底图按 lng/lat 归一化渲染聚合气泡；真实地图 API 接入位置已注释 |
| `CommunityList.vue` | 小区列表（含房价视图 `?view=price`） |
| `CommunityDetail.vue` | 小区详情：基本信息 + 在售/在租数量 |
| `Login.vue` | 登录/注册双 tab |
| `UserCenter.vue` | 我的收藏（可取消）、我的预约（可取消）、我要卖房/出租委托表单 |

## 已知妥协点（联调注意）
1. 区域筛选降级：接口仅支持 bizcircleId，区域行只做商圈联动
2. 单价排序发 `unit_price_asc/desc`（约定外枚举，待后端扩展）
3. 收藏初始态无查询接口，详情页防御读取多字段
4. 地图为占位实现
