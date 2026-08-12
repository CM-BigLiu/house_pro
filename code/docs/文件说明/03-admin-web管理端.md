# HousePro 文件功能说明 · 03 经纪人工作台与管理后台（admin-web）

Vue 3 + Vite 5 + Element Plus 2 + Less，样式遵循磐基云 UIUX v3.2.0（01-skills）。

## 根文件
- `package.json`：vue ^3.4.31、element-plus ^2.7.8、@element-plus/icons-vue ^2.3.1、vite ^5.3.1、axios ^1.7.2、vue-router ^4.4.0、less ^4.2.0
- `vite.config.js`：devServer proxy `/api` → `http://localhost:8080`（不重写，后端自带 /api 前缀）
- `index.html`：入口（内联 SVG favicon）
- `README.md`：启动方式、演示账号（admin/123456、agent01/123456）、页面清单、实现假设

## src/ 基础层
| 文件 | 作用 |
|---|---|
| `main.js` | 注册 ElementPlus(zh-cn) + router；**先引 EP css 再引主题 less**（覆盖顺序是关键） |
| `api/request.js` | axios 封装：Bearer token、解 `{code,msg,data}`、code 非 0 ElMessage、401（body 码与 HTTP 态均处理）跳 /login |
| `api/index.js` | 32 个接口函数，与约定第 4 节逐条对应 |
| `router/index.js` | 懒加载路由 + 登录守卫（带 redirect） |

## src/style/ — 磐基云 UIUX v3.2.0 落点
- `tokens.less`：设计令牌——主色 #19BBFF/hover #38C4FF、功能色（成功 #2DC86D/警告 #FFA901/错误 #FF7052/信息 #1890FF）、文字三档（#24515D/#547781/#7C979E）、4px 圆角、#EAEEEF 边框、32/24/40 控件高、60px 顶栏、240px 侧栏、24px 卡片距/20px 内边距
- `index.less`：EP CSS 变量全套覆盖（--el-color-primary 及 light-3~9/dark-2 梯度）、--pj-* 布局令牌输出、page-wrap/page-card/table-toolbar/pager 辅助类

## src/layout/
- `Index.vue`：浅色侧边栏 + 选中项蓝色竖条（::before 3px）+ 60px 顶栏 + 用户下拉退出

## src/views/ — 页面
| 页面 | 功能 |
|---|---|
| `login/` | 登录页：预填 admin/123456，一键切换 agent01 |
| `dashboard/` | 数据看板：5 统计卡（出售/出租/今日预约/待跟进委托/小区数）+ 快捷入口 |
| `house/Sell.vue` + `house/components/SellForm.vue` | 出售房源管理：状态筛选/关键词/分页；新增/编辑（小区下拉→楼栋户室 el-tree-select 选 unit、图片 URL 动态行、可创建标签）；上下架（写状态流水）；调价（写调价历史）；删除 |
| `house/Rent.vue` + `house/components/RentForm.vue` | 出租房源管理：同构（字段换租金/押金/整租合租） |
| `appointment/` | 预约管理：列表 + 确认/完成/取消（无 body PUT） |
| `entrust/` | 委托管理：列表 + 跟进状态弹窗 |
| `community/` | 小区管理：列表 + 新增（/dict/cities 级联选商圈） |
| `survey/` | 实勘管理：报告列表、提交实勘、admin 审核通过/驳回（按钮按 role 显隐，权限以后端 403 为准） |
| `key/` | 钥匙管理：记录列表、登记托管/借出/归还 |
| `review/` | 评价管理：星级列表 |

## 实现假设（联调注意）
1. 出租调价参数 `{rentPrice}`（后端兼容 `totalPrice`）
2. 楼栋户室树按「楼栋数组 + units/children」解析，字段蛇形/驼峰双兜底
3. 房源编辑图片回显借 C 端公开详情接口，提交语义为整体覆盖
4. 列表字段做 camelCase/snake_case 双兜底
