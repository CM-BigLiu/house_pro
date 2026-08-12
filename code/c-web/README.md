# HousePro · C 端找房 Web（c-web）

对标链家网 Web 版的 C 端找房前端，基于 Vue 3 + Vite 5，对接 `docs/接口与数据约定.md` 第 3 节全部 C 端接口。

## 技术栈

- Vue 3（`<script setup>`）+ vue-router 4
- Vite 5（dev server proxy `/api` → `http://localhost:8080`）
- axios（统一封装：Bearer token、code 非 0 处理、401 跳登录）
- Element Plus（仅用于表单 / 弹窗 / 分页 / 消息等基础组件，主体 UI 手写 CSS，链家绿 `#00AE66` 主题）

## 启动方式

```bash
cd c-web
npm install
npm run dev        # 默认 http://localhost:5173
```

前提：后端服务已在本机 `8080` 端口启动（接口前缀 `/api`）。

构建与预览：

```bash
npm run build
npm run preview
```

## 页面清单

| 路由 | 页面 | 说明 |
|---|---|---|
| `/` | 首页 | 顶部导航（logo/二手房/租房/小区/房价/地图找房）、城市选择（头部）、大搜索框（二手房/租房/小区三方向）、业务入口、精选房源推荐（调出售列表接口） |
| `/sell` | 二手房列表 | 面包屑 + 筛选栏（区域/商圈联动、总价区间含自定义、户型、面积、朝向、标签）+ 排序 tab（综合/总价/单价/面积/最新）+ 房源卡片 + 分页；筛选状态同步 URL query |
| `/rent` | 租房列表 | 同构，筛选项换租金区间（含自定义）与整租/合租（rentType） |
| `/sell/:id` | 出售详情 | 图片画廊、价格与核心属性表格、小区信息卡、调价历史时间线、经纪人卡片、同小区在售推荐、预约看房弹窗、收藏按钮、举报入口（占位） |
| `/rent/:id` | 出租详情 | 同构，价格区为租金/押金/整租合租 |
| `/map` | 地图找房 | 左侧商圈聚合列表 + 右侧占位地图（静态网格底图 + lng/lat 相对坐标渲染聚合气泡，真实地图 API 接入位置已在代码注释标明）；二手房/租房切换 |
| `/community` | 小区列表 | 关键词/商圈筛选 + 分页；`?view=price` 为「房价」视图（按参考均价降序） |
| `/community/:id` | 小区详情 | 小区信息、参考均价、在售/在租数量，跳转对应房源列表 |
| `/login` | 登录/注册 | 手机号 + 密码（`?mode=register` 直达注册 tab），登录成功回跳 redirect |
| `/user` | 个人中心 | 我的收藏（可取消）、我的预约（待确认/已确认可取消）、我要卖房/我要出租委托表单；需登录 |

## 目录结构

```
c-web/
├── index.html
├── package.json
├── vite.config.js            # devServer proxy /api → http://localhost:8080
└── src/
    ├── main.js               # Element Plus 全量注册（中文 locale）+ 路由
    ├── App.vue               # 启动时加载楼盘字典（城市→区域→商圈树）
    ├── api/
    │   ├── request.js        # axios 封装：baseURL /api、Bearer token、{code,msg,data} 统一处理、401 跳登录
    │   └── index.js          # 第 3 节全部 C 端接口方法
    ├── components/
    │   ├── AppHeader.vue / AppFooter.vue
    │   ├── HouseCard.vue     # 出售/出租通用房源卡片
    │   ├── FilterRow.vue     # 通用筛选行
    │   └── AppointmentDialog.vue  # 预约看房弹窗（两个详情页复用）
    ├── router/index.js       # 路由 + 登录守卫
    ├── store/index.js        # 轻量全局状态（token/userInfo/字典，localStorage 持久化）
    ├── styles/main.css       # 链家风格全局样式（绿色主题、筛选面板、详情页、卡片等）
    ├── utils/index.js        # 数据适配层（蛇形/驼峰防御性取值、格式化、占位图）
    └── views/                # 各页面（见上表）
```

## 接口对接说明

- 统一响应体 `{code,msg,data}`：code=0 取 data；401 清理 token 并跳登录（带 redirect）；其余 code 统一 `ElMessage` 报错。
- 分页固定传 `page`（从 1 开始）/ `size`，读取 `data.total` / `data.list`。
- 金额单位遵守约定（元），展示层换算「万」；卖房委托的期望价格由「万元」换算为元后提交。
- 约定只约束到接口结构，未穷举字段命名，视图数据统一经 `src/utils/index.js` 的适配层做蛇形/驼峰防御性取值。

## 已知妥协点（详见代码注释）

1. **区域筛选**：列表接口仅支持 `bizcircleId`，不支持 `districtId`，因此「区域」行只用于联动展开商圈行，选中商圈才真正过滤。
2. **单价排序**：约定的 sort 枚举（default/price_asc/price_desc/area_desc/time_desc）不含单价排序，前端按 `unit_price_asc/unit_price_desc` 传递，待后端扩展后自动生效（后端未识别时应按默认排序处理）。
3. **地图找房**：无真实地图 Key，用占位底图 + 经纬度归一化渲染聚合气泡；接入高德/百度地图的位置已在 `MapSearch.vue` 注释标明。
4. **举报入口**：占位弹窗（客服热线/邮箱），在线举报功能未包含在 C 端接口约定中。
