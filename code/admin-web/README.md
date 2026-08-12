# HousePro 经纪人工作台 + 管理后台（admin-web）

HousePro 房产交易平台的经纪人工作台 / 管理后台前端，基于 Vue 3 + Element Plus，对接后端 `/api/admin` 系列接口（接口约定见 `../docs/接口与数据约定.md` 第 4 节）。

## 技术栈

- Vue 3（`<script setup>`）+ Vite 5
- Element Plus 2 + @element-plus/icons-vue
- vue-router 4、axios
- less（磐基云 UIUX v3.2.0 设计令牌 + Element Plus CSS 变量主题覆盖）

## 快速开始

> 前置：Node.js ≥ 18；后端服务已在本机 `8080` 端口启动（接口前缀 `/api`）。

```bash
cd admin-web
npm install
npm run dev      # 开发服务 http://localhost:5173
npm run build    # 生产构建（dist/）
npm run preview  # 预览构建产物
```

开发环境下 `/api` 由 Vite devServer 代理到 `http://localhost:8080`（见 `vite.config.js`，不重写路径，后端自带 `/api` 前缀）。

## 演示账号

| 账号 | 密码 | 角色 | 说明 |
| --- | --- | --- | --- |
| `admin` | `123456` | 管理员（admin） | 含实勘审核等管理操作 |
| `agent01` | `123456` | 经纪人（agent） | 关联经纪人 1 |

登录页已预填 `admin/123456`，可一键切换填入。

## 页面清单

| 路由 | 页面 | 功能 |
| --- | --- | --- |
| `/login` | 登录 | 用户名密码登录，预填演示账号 |
| `/dashboard` | 数据看板 | 出售房源数 / 出租房源数 / 今日预约 / 待跟进委托 / 小区数 统计卡 + 快捷入口 |
| `/house/sell` | 出售房源管理 | 状态筛选 / 关键词 / 分页列表；新增·编辑弹窗（小区→楼栋→户室树选 unit、图片 URL 动态行、标签）；上下架（写状态流水）；调价（写调价历史）；删除 |
| `/house/rent` | 出租房源管理 | 同出售结构，字段为租金 / 押金 / 整租·合租 |
| `/appointment` | 预约管理 | 状态筛选分页列表；确认 / 完成 / 取消 |
| `/entrust` | 委托管理 | 状态筛选分页列表；跟进状态更新（待跟进 / 跟进中 / 已完成） |
| `/community` | 小区管理 | 小区分页列表；新增小区（城市→区域→商圈级联选择商圈） |
| `/survey` | 实勘管理 | 实勘报告列表（图片预览）；提交实勘；管理员审核通过 / 驳回（仅 admin 可见按钮） |
| `/key` | 钥匙管理 | 钥匙记录列表；登记托管 / 借出 / 归还 |
| `/review` | 评价管理 | 评价列表（对象类型筛选、星级展示） |

## 接口对接约定

- axios 实例 `src/api/request.js`：`baseURL = '/api'`，请求拦截自动携带 `Authorization: Bearer <token>`；
- 响应拦截解析统一响应体 `{code,msg,data}`：`code = 0` 返回 `data`；`code = 401`（或 HTTP 401）清除登录态并跳转登录页；其余非 0 弹 `ElMessage` 错误提示；
- 分页请求 `page`（从 1 起）/ `size`，分页数据 `{total, list}`（`unwrapPage` 做了数组兜底）；
- token 与账号信息存 localStorage（`hp_admin_token` / `hp_admin_info`），路由守卫未登录跳 `/login`。

## 样式规范（磐基云 UIUX v3.2.0）

- `src/style/tokens.less`：设计令牌 —— 主色 `#19BBFF` / hover `#38C4FF`，功能色（成功 `#2DC86D`、警告 `#FFA901`、错误 `#FF7052`、信息 `#1890FF`），文字（标题 `#24515D`、正文 `#547781`、辅助 `#7C979E`），圆角 4px，边框 `#EAEEEF`，控件高度 32/24/40 三档，顶栏 60px、侧边导航 240px、卡片四周距 24px / 内边距 20px；
- `src/style/index.less`：以 CSS 变量（`--el-color-primary` 等）覆盖 Element Plus 主题，并输出 `--pj-*` 布局令牌供 SFC 使用；
- 布局：浅色侧边导航 + 选中项蓝色竖条 + 60px 顶栏 + 内容卡片（`page-wrap` / `page-card` 辅助类）。

## 目录结构

```
admin-web/
├── index.html
├── package.json
├── vite.config.js            # devServer proxy /api -> http://localhost:8080
└── src/
    ├── main.js
    ├── App.vue
    ├── api/
    │   ├── request.js        # axios 封装（token / code / 401 处理）
    │   └── index.js          # 全部管理端接口函数
    ├── layout/Index.vue      # 后台布局（侧边导航 + 顶栏）
    ├── router/index.js       # 路由 + 登录守卫
    ├── style/
    │   ├── tokens.less       # 磐基云 UIUX v3.2.0 设计令牌
    │   └── index.less        # EP 主题覆盖 + 全局辅助类
    ├── utils/
    │   ├── auth.js           # token / 账号信息存取
    │   └── format.js         # 格式化 + 枚举映射 + 分页兜底
    └── views/
        ├── login/Index.vue
        ├── dashboard/Index.vue
        ├── house/Sell.vue / Rent.vue
        ├── house/components/SellForm.vue / RentForm.vue
        ├── appointment/Index.vue
        ├── entrust/Index.vue
        ├── community/Index.vue
        ├── survey/Index.vue
        ├── key/Index.vue
        └── review/Index.vue
```

## 实现说明与假设

- 约定未明确的列表返回字段做兜底解析：如小区名 `communityName || community_name || communityId`，时间 `createTime || create_time`；
- 新增/编辑房源的图片随房源整体提交（`images: [{url, imgType, sort}]`）；编辑时借 C 端公开详情接口（`GET /api/house/sell/{id}` / `/rent/{id}`）回显已有图片；
- 出租调价接口按与出售同构处理，参数为 `{rentPrice}`（出售为 `{totalPrice}`）；
- 楼栋户室树 `GET /api/admin/community/{id}/units` 按「楼栋数组、每栋含 units/children 户室数组」解析，字段名兼容 camelCase/snake_case；
- 实勘审核按钮仅在当前登录账号 `role = admin` 时显示，最终权限以后端校验为准。
