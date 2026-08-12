# HousePro 文件功能说明 · 01 服务端与数据库

## sql/house_pro.sql — 数据库脚本

建库 `house_pro`（MySQL 8，utf8mb4，InnoDB），开头 `SET NAMES utf8mb4` 防止中文乱码。共 21 张表 + 索引 + 演示数据。

### 表分组

**楼盘字典（三级）**

| 表 | 用途 | 关键字段 |
|---|---|---|
| city / district / bizcircle | 城市/区域/商圈字典 | name、层级关系 |
| community | 小区 | bizcircle_id、address、build_year、avg_price、lng/lat（地图找房用） |
| building | 楼栋 | community_id、building_no、total_floor |
| unit | 户室（真房源核验到门牌级） | building_id、unit_no、area、layout |

**房源与媒体**

| 表 | 用途 |
|---|---|
| house_sell | 出售房源：unit_id、community_id、title、layout、area、orientation、total_price、unit_price、decoration、tags、status（0 下架 1 上架）、agent_id（维护人） |
| house_rent | 出租房源：另含 rent_price、deposit、rent_type（1 整租 2 合租） |
| house_image | 房源图片：house_type（1 售 2 租）、house_id、img_type（室内/户型图/小区图）、sort |
| house_price_log | 调价历史（降价提醒/价格走势数据源） |
| house_status_log | 上下架/改价/实勘状态流水（验真追溯） |

**经纪人作业（ACN）**

| 表 | 用途 |
|---|---|
| agent | 经纪人：name、store_name、title、score 信用分 |
| house_role | 房源协作角色：role（record/maintain/key/survey/showing/deal）、commission_pct 分佣比例 |
| key_record | 钥匙托管/借出/归还记录 |
| survey_report | 实勘报告：content、images、status（待审/通过/驳回） |

**用户、交易与系统**

| 表 | 用途 |
|---|---|
| user | C 端用户（phone 唯一） |
| favorite | 收藏（user_id+house_type+house_id 唯一防重） |
| appointment | 预约看房单（状态机 0 待确认→1 已确认→2 已完成，可 3 取消） |
| entrust | 业主委托单（卖房/出租） |
| review | 评价（经纪人/房源，星级+内容） |
| admin_user | 管理端账号（role：admin/agent，agent 关联 agent_id） |

### 演示数据
1 城市、2 区域、3 商圈、3 小区（6 楼栋 16 户室）、6 套出售（1 套下架演示）、4 套出租（含合租）、23 张占位图、经纪人王强/李婷、账号 admin/123456 与 agent01/123456、测试用户 13800000001/123456，另有调价/流水/角色/钥匙/实勘/预约/委托/评价样例。

## server/ — Spring Boot 后端（108 个 Java 文件，包名 com.housepro.server）

### 根文件
- `pom.xml`：Boot 3.3.5 + MyBatis-Plus 3.5.7 + mysql-connector-j + Lombok，Java 17
- `src/main/resources/application.yml`：数据源指向 `${DB_HOST:localhost}:${DB_PORT:3306}/house_pro`，`${DB_USER:root}`/`${DB_PASSWORD:root}`（Docker 环境变量覆盖用），MP 驼峰映射
- `README.md`：建库、启动、curl 冒烟步骤

### common/ — 基础设施
- `R`：统一响应体 {code,msg,data}（0/401/403/500）
- `PageResult`：统一分页 {total,list}
- `BizException` + `GlobalExceptionHandler`：业务异常与全局兜底
- `TokenService`：内存 ConcurrentHashMap token，用户端/管理端两张表分开（重启失效，演示用）
- `AuthContext` / `AdminSession`：ThreadLocal 登录上下文

### config/ — 配置
- `UserAuthInterceptor`：保护 C 端需登录接口（favorite/appointment/entrust/review）
- `AdminAuthInterceptor`：保护 /api/admin/**（排除 login）
- `WebConfig`：拦截规则注册 + CORS
- `MybatisPlusConfig`：分页插件
- `JacksonConfig`：LocalDateTime 统一 `yyyy-MM-dd HH:mm:ss`

### entity/ + mapper/ — 数据层
21 个实体与 21 个 Mapper 一一对应 21 张表。HouseSell/HouseRentMapper 含地图点位的原生 `@Select` GROUP BY 聚合（按商圈返回 count/avgPrice）。

### dto/ — 出入参
13 个请求 DTO（筛选、预约、委托、调价等）+ 9 个响应 VO（详情聚合、列表项等）。

### service/ — 业务层（12 个）
- 房源列表：QueryWrapper 多条件筛选；bizcircleId 先查小区 id 再 in；keyword 标题/小区名模糊；sort 白名单 switch
- `HouseAssembler`：批量组装首图/小区名/经纪人，避免 N+1
- 详情聚合：house + community + images + priceLogs + agent + 同小区前 5
- 调价/上下架专用接口：必写 house_price_log / house_status_log；出售调价按面积联动重算单价
- 收藏切换（查则删、无则插）、预约状态机、实勘提交写 survey 流水、实勘审核仅 admin（否则 403）

### controller/ — 接口层（18 个）
- C 端 8 个：UserController、DictController、CommunityController、HouseSellController、HouseRentController、MapController、FavoriteController、AppointmentController（委托/评价在对应 C 端控制器）
- 管理端 10 个：AdminAuthController（login）、StatsController、AdminHouseSellController、AdminHouseRentController、AdminAppointmentController、AdminEntrustController、AdminCommunityController（含楼栋户室树）、SurveyController、KeyController、AdminReviewController
