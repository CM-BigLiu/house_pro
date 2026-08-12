# HousePro Server（房产交易平台服务端）

Spring Boot 3 + MyBatis-Plus + MySQL 的单体后端演示工程。接口路径、字段名、状态语义严格遵循统一规范：

> **`code/docs/接口与数据约定.md`**（接口清单、表结构、响应体、演示账号均以该文件为准）

## 技术栈

- Java 17 + Spring Boot 3.3.5
- MyBatis-Plus 3.5.7（`mybatis-plus-spring-boot3-starter`）
- MySQL 8（驱动 `mysql-connector-j`）
- Lombok
- 无 ES / Redis / MQ：列表筛选用 MyBatis-Plus `QueryWrapper`，token 用内存 `ConcurrentHashMap`

## 目录结构

```
server/
├── pom.xml
└── src/main/
    ├── java/com/housepro/server/
    │   ├── HouseProApplication.java      启动类（@MapperScan）
    │   ├── common/                       R 统一响应体 / PageResult 分页 / BizException / 全局异常 / TokenService（用户端与管理端分开）/ AuthContext
    │   ├── config/                       鉴权拦截器（用户端/管理端分开）/ WebConfig（拦截规则+CORS）/ MybatisPlusConfig（分页插件）/ JacksonConfig（yyyy-MM-dd HH:mm:ss）
    │   ├── entity/                       21 个实体，一一对应 21 张表
    │   ├── mapper/                       21 个 BaseMapper（含地图点位 GROUP BY 自定义 SQL）
    │   ├── dto/                          req/ 请求体、vo/ 列表与摘要视图
    │   ├── service/                      业务层（批量组装避免 N+1）
    │   └── controller/                   C 端 8 个 + 管理端 10 个
    └── resources/application.yml
```

## 建库（MySQL 8）

```bash
mysql -uroot -p < ../sql/house_pro.sql
```

脚本会创建库 `house_pro`（utf8mb4）、全部 21 张表与演示数据：
1 城市 / 2 区域 / 3 商圈 / 3 小区（含楼栋户室）/ 6 套出售 / 4 套出租（各 2-3 张占位图）/
2 个经纪人 / 1 测试用户，以及调价、状态流水、ACN 角色、钥匙、实勘、预约、委托、评价样例。

## 启动

```bash
# 方式一：开发运行
mvn spring-boot:run

# 方式二：打包运行
mvn clean package -DskipTests
java -jar target/house-pro-server.jar
```

默认连接 `localhost:3306/house_pro`，账号 `root/root`。可用环境变量覆盖：

```bash
DB_HOST=192.168.1.10 DB_PORT=3306 DB_USER=root DB_PASSWORD=123456 java -jar target/house-pro-server.jar
```

端口 `8080`，接口统一前缀 `/api`。

## 演示账号

| 端 | 账号 | 密码 | 说明 |
| --- | --- | --- | --- |
| C 端 | 13800000001 | 123456 | 测试用户 |
| 管理端 | admin | 123456 | 管理员（可审核实勘） |
| 管理端 | agent01 | 123456 | 经纪人（关联 agent.id=1 王强） |

## 接口清单

完整清单与请求/响应字段见 `code/docs/接口与数据约定.md` 第 3、4 节，要点：

- 统一响应体 `{code, msg, data}`；分页 data 为 `{total, list}`；鉴权头 `Authorization: Bearer <token>`
- C 端：`/api/user/register|login`、`/api/dict/cities`、`/api/community/list|{id}`、
  `/api/house/sell/list|{id}`、`/api/house/rent/list|{id}`、`/api/house/map-points`、
  `/api/favorite/{houseType}/{houseId}|/my`（切换式收藏）、`/api/appointment`、`/api/entrust`、`/api/review`
- 管理端：`/api/admin/login`、`/api/admin/stats/overview`、`/api/admin/house/sell|rent`（增删改查 + `/status` + `/price`）、
  `/api/admin/appointment`、`/api/admin/entrust`、`/api/admin/community`、`/api/admin/survey`、`/api/admin/key`、`/api/admin/review/list`

## 关键实现说明

- **列表筛选/排序**：`HouseQueryService` 用 `QueryWrapper` 拼装；`bizcircleId` 先查出商圈下小区 id 再 `in`；
  `keyword` 为 标题模糊 OR 小区名模糊；`sort` 走白名单 switch（default/price_asc/price_desc/area_desc/time_desc），无注入风险。
- **首图**：按 house_id 批量查 `house_image`（sort 升序），内存分组取第一张（`HouseAssembler.coverMap`）。
- **详情聚合**：房源 + 小区 + 图片 + `house_price_log` + 维护经纪人 + 同小区在售/在租前 5。
- **地图找房**：`HouseSellMapper/HouseRentMapper.selectMapPoints` 用原生 SQL 按商圈 `GROUP BY` 聚合 count 与均价。
- **调价/上下架**：仅经 `/{id}/price`、`/{id}/status` 专用接口变更，分别必写 `house_price_log` / `house_status_log`；
  通用修改接口（PUT）忽略价格与状态字段。出售调价会按面积联动重算单价。
- **实勘**：提交时写 `house_status_log`（change_type=survey）；审核仅 `admin` 角色（否则 403）。
- **Token**：登录签发 UUID，内存 `ConcurrentHashMap` 存储（用户端与管理端两张表分开），**服务重启即失效**，需重新登录。
- **密码**：按规范演示明文存储，生产环境必须替换为加密存储。

## 冒烟自测（可选）

```bash
# 登录拿 token
curl -X POST http://localhost:8080/api/admin/login -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"123456"}'
# 出售列表
curl 'http://localhost:8080/api/house/sell/list?page=1&size=10'
# 地图点位
curl 'http://localhost:8080/api/house/map-points?type=sell'
```
