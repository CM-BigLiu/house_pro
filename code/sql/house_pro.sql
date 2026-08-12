SET NAMES utf8mb4;

-- ============================================================================
-- HousePro 房产交易平台 · 数据库初始化脚本（MySQL 8，utf8mb4，InnoDB）
-- 规范：code/docs/接口与数据约定.md 第 2 节（V1.1 新增表见 4.1/4.2 节）
-- 用法：mysql -uroot -p < house_pro.sql
-- 内容：建库 house_pro、全部 25 张表、索引、演示数据
--   1 城市 / 2 区域 / 3 商圈 / 3 小区（含楼栋户室）
--   6 套出售房源 / 4 套出租房源 / 每套 2-3 张占位图
--   2 个经纪人 / 管理端 admin/123456、agent01/123456 / C 端测试用户 13800000001/123456
--   V1.1：4 个客户（含跟进）、经纪人 1 近 10 天考勤样例、1 条待审批请假申请
-- ============================================================================

CREATE DATABASE IF NOT EXISTS house_pro DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE house_pro;

-- ----------------------------------------------------------------------------
-- 2.1 楼盘字典（三级：城市/区域/商圈 + 小区/楼栋/户室）
-- ----------------------------------------------------------------------------

DROP TABLE IF EXISTS `city`;
CREATE TABLE `city` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name`        VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '城市名',
  `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '1 启用 0 停用',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT '城市';

DROP TABLE IF EXISTS `district`;
CREATE TABLE `district` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `city_id`     BIGINT       NOT NULL COMMENT '城市 id',
  `name`        VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '区域名',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_city` (`city_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT '区域';

DROP TABLE IF EXISTS `bizcircle`;
CREATE TABLE `bizcircle` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `district_id` BIGINT       NOT NULL COMMENT '区域 id',
  `name`        VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '商圈名',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_district` (`district_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT '商圈';

DROP TABLE IF EXISTS `community`;
CREATE TABLE `community` (
  `id`           BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
  `bizcircle_id` BIGINT         NOT NULL COMMENT '商圈 id',
  `name`         VARCHAR(64)    NOT NULL DEFAULT '' COMMENT '小区名',
  `address`      VARCHAR(255)   NOT NULL DEFAULT '' COMMENT '地址',
  `build_year`   VARCHAR(16)    DEFAULT NULL COMMENT '建成年代，如 2008',
  `avg_price`    DECIMAL(12, 2) DEFAULT NULL COMMENT '均价（元/平）',
  `lng`          DECIMAL(10, 6) DEFAULT NULL COMMENT '经度',
  `lat`          DECIMAL(10, 6) DEFAULT NULL COMMENT '纬度',
  `create_time`  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_bizcircle` (`bizcircle_id`),
  KEY `idx_name` (`name`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT '小区';

DROP TABLE IF EXISTS `building`;
CREATE TABLE `building` (
  `id`           BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `community_id` BIGINT      NOT NULL COMMENT '小区 id',
  `building_no`  VARCHAR(16) NOT NULL DEFAULT '' COMMENT '楼栋号，如 1栋',
  `total_floor`  INT          DEFAULT NULL COMMENT '总楼层',
  `create_time`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_community` (`community_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT '楼栋';

DROP TABLE IF EXISTS `unit`;
CREATE TABLE `unit` (
  `id`          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `building_id` BIGINT        NOT NULL COMMENT '楼栋 id',
  `unit`        VARCHAR(16)   DEFAULT NULL COMMENT '单元，如 1单元',
  `unit_no`     VARCHAR(16)   NOT NULL DEFAULT '' COMMENT '户室号，如 101',
  `area`        DECIMAL(8, 2) DEFAULT NULL COMMENT '建筑面积（平）',
  `layout`      VARCHAR(32)   DEFAULT NULL COMMENT '户型，如 3室2厅',
  `create_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_building` (`building_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT '户室';

-- ----------------------------------------------------------------------------
-- 2.2 房源与媒体
-- ----------------------------------------------------------------------------

DROP TABLE IF EXISTS `house_sell`;
CREATE TABLE `house_sell` (
  `id`           BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
  `unit_id`      BIGINT          DEFAULT NULL COMMENT '户室 id',
  `community_id` BIGINT         NOT NULL COMMENT '小区 id',
  `title`        VARCHAR(128)   NOT NULL DEFAULT '' COMMENT '标题',
  `layout`       VARCHAR(32)     DEFAULT NULL COMMENT '户型，如 3室2厅',
  `area`         DECIMAL(8, 2)   DEFAULT NULL COMMENT '建筑面积（平）',
  `orientation`  VARCHAR(16)     DEFAULT NULL COMMENT '朝向，如 南北',
  `floor_info`   VARCHAR(16)     DEFAULT NULL COMMENT '楼层信息，如 中楼层/共18层',
  `total_price`  DECIMAL(12, 2)  DEFAULT NULL COMMENT '总价（元）',
  `unit_price`   DECIMAL(12, 2)  DEFAULT NULL COMMENT '单价（元/平）',
  `decoration`   VARCHAR(16)     DEFAULT NULL COMMENT '装修，如 精装',
  `tags`         VARCHAR(255)    DEFAULT NULL COMMENT '标签，逗号分隔',
  `status`       TINYINT        NOT NULL DEFAULT 1 COMMENT '0 下架 1 上架',
  `agent_id`     BIGINT          DEFAULT NULL COMMENT '维护人（agent.id）',
  `create_time`  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_community` (`community_id`),
  KEY `idx_status` (`status`),
  KEY `idx_price` (`total_price`),
  KEY `idx_agent` (`agent_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT '出售房源';

DROP TABLE IF EXISTS `house_rent`;
CREATE TABLE `house_rent` (
  `id`           BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
  `unit_id`      BIGINT          DEFAULT NULL COMMENT '户室 id',
  `community_id` BIGINT         NOT NULL COMMENT '小区 id',
  `title`        VARCHAR(128)   NOT NULL DEFAULT '' COMMENT '标题',
  `layout`       VARCHAR(32)     DEFAULT NULL COMMENT '户型',
  `area`         DECIMAL(8, 2)   DEFAULT NULL COMMENT '建筑面积（平）',
  `orientation`  VARCHAR(16)     DEFAULT NULL COMMENT '朝向',
  `floor_info`   VARCHAR(16)     DEFAULT NULL COMMENT '楼层信息',
  `rent_price`   DECIMAL(10, 2)  DEFAULT NULL COMMENT '租金（元/月）',
  `deposit`      VARCHAR(32)     DEFAULT NULL COMMENT '押金方式，如 押一付三',
  `rent_type`    TINYINT         DEFAULT 1 COMMENT '1 整租 2 合租',
  `tags`         VARCHAR(255)    DEFAULT NULL COMMENT '标签，逗号分隔',
  `status`       TINYINT        NOT NULL DEFAULT 1 COMMENT '0 下架 1 上架',
  `agent_id`     BIGINT          DEFAULT NULL COMMENT '维护人（agent.id）',
  `create_time`  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_community` (`community_id`),
  KEY `idx_status` (`status`),
  KEY `idx_price` (`rent_price`),
  KEY `idx_agent` (`agent_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT '出租房源';

DROP TABLE IF EXISTS `house_image`;
CREATE TABLE `house_image` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `house_type`  TINYINT      NOT NULL COMMENT '1 出售 2 出租',
  `house_id`    BIGINT       NOT NULL COMMENT '房源 id',
  `url`         VARCHAR(255) NOT NULL DEFAULT '' COMMENT '图片 URL',
  `img_type`    TINYINT      NOT NULL DEFAULT 1 COMMENT '1 室内 2 户型图 3 小区图',
  `sort`        INT          NOT NULL DEFAULT 0 COMMENT '排序（首图取最小）',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_house` (`house_type`, `house_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT '房源图片';

DROP TABLE IF EXISTS `house_price_log`;
CREATE TABLE `house_price_log` (
  `id`          BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
  `house_type`  TINYINT        NOT NULL COMMENT '1 出售 2 出租',
  `house_id`    BIGINT         NOT NULL COMMENT '房源 id',
  `old_price`   DECIMAL(12, 2)  DEFAULT NULL COMMENT '变更前价格（出售为总价元，出租为租金元/月）',
  `new_price`   DECIMAL(12, 2)  DEFAULT NULL COMMENT '变更后价格',
  `created_by`  VARCHAR(32)     DEFAULT NULL COMMENT '操作人用户名',
  `create_time` DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_house` (`house_type`, `house_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT '调价历史';

DROP TABLE IF EXISTS `house_status_log`;
CREATE TABLE `house_status_log` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `house_type`  TINYINT     NOT NULL COMMENT '1 出售 2 出租',
  `house_id`    BIGINT      NOT NULL COMMENT '房源 id',
  `change_type` VARCHAR(16) NOT NULL DEFAULT '' COMMENT 'online/offline/price/survey',
  `from_status` TINYINT      DEFAULT NULL COMMENT '变更前状态（0 下架 1 上架）',
  `to_status`   TINYINT      DEFAULT NULL COMMENT '变更后状态',
  `operator`    VARCHAR(32)  DEFAULT NULL COMMENT '操作人用户名',
  `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_house` (`house_type`, `house_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT '房源状态流水';

-- ----------------------------------------------------------------------------
-- 2.3 协作与作业（ACN）
-- ----------------------------------------------------------------------------

DROP TABLE IF EXISTS `agent`;
CREATE TABLE `agent` (
  `id`          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name`        VARCHAR(32)   NOT NULL DEFAULT '' COMMENT '姓名',
  `phone`       VARCHAR(20)    DEFAULT NULL COMMENT '手机号',
  `store_name`  VARCHAR(64)    DEFAULT NULL COMMENT '门店名称',
  `title`       VARCHAR(32)    DEFAULT NULL COMMENT '职级，如 资深经纪人',
  `score`       DECIMAL(3, 1)  DEFAULT 5.0 COMMENT '信用分（5 分制）',
  `status`      TINYINT       NOT NULL DEFAULT 1 COMMENT '1 在职 0 离职',
  `create_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT '经纪人';

DROP TABLE IF EXISTS `house_role`;
CREATE TABLE `house_role` (
  `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `house_type`     TINYINT      NOT NULL COMMENT '1 出售 2 出租',
  `house_id`       BIGINT       NOT NULL COMMENT '房源 id',
  `agent_id`       BIGINT       NOT NULL COMMENT '经纪人 id',
  `role`           VARCHAR(16)  NOT NULL DEFAULT '' COMMENT 'record/maintain/key/survey/showing/deal',
  `commission_pct` DECIMAL(5, 2) DEFAULT NULL COMMENT '分佣比例（%）',
  `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_house` (`house_type`, `house_id`),
  KEY `idx_agent` (`agent_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT 'ACN 房源协作角色';

DROP TABLE IF EXISTS `key_record`;
CREATE TABLE `key_record` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `house_type`  TINYINT     NOT NULL COMMENT '1 出售 2 出租',
  `house_id`    BIGINT      NOT NULL COMMENT '房源 id',
  `agent_id`    BIGINT       DEFAULT NULL COMMENT '经纪人 id',
  `action`      TINYINT     NOT NULL COMMENT '0 托管 1 借出 2 归还',
  `action_time` DATETIME     DEFAULT NULL COMMENT '动作时间',
  `remark`      VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_house` (`house_type`, `house_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT '钥匙记录';

DROP TABLE IF EXISTS `survey_report`;
CREATE TABLE `survey_report` (
  `id`          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `house_type`  TINYINT       NOT NULL COMMENT '1 出售 2 出租',
  `house_id`    BIGINT        NOT NULL COMMENT '房源 id',
  `agent_id`    BIGINT         DEFAULT NULL COMMENT '实勘经纪人 id',
  `content`     VARCHAR(500)   DEFAULT NULL COMMENT '实勘内容',
  `images`      VARCHAR(1000)  DEFAULT NULL COMMENT '实拍图 URL，逗号分隔',
  `status`      TINYINT       NOT NULL DEFAULT 0 COMMENT '0 待审 1 通过 2 驳回',
  `create_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_house` (`house_type`, `house_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT '实勘报告';

-- ----------------------------------------------------------------------------
-- 2.4 用户、交易与评价
-- ----------------------------------------------------------------------------

DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `phone`       VARCHAR(20)  NOT NULL COMMENT '手机号',
  `nickname`    VARCHAR(64)   DEFAULT NULL COMMENT '昵称',
  `avatar`      VARCHAR(255)  DEFAULT NULL COMMENT '头像 URL',
  `password`    VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '密码（演示明文）',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_phone` (`phone`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT 'C 端用户';

DROP TABLE IF EXISTS `favorite`;
CREATE TABLE `favorite` (
  `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     BIGINT   NOT NULL COMMENT '用户 id',
  `house_type`  TINYINT  NOT NULL COMMENT '1 出售 2 出租',
  `house_id`    BIGINT   NOT NULL COMMENT '房源 id',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_house` (`user_id`, `house_type`, `house_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT '收藏';

DROP TABLE IF EXISTS `appointment`;
CREATE TABLE `appointment` (
  `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `house_type`   TINYINT      NOT NULL COMMENT '1 出售 2 出租',
  `house_id`     BIGINT       NOT NULL COMMENT '房源 id',
  `user_id`      BIGINT       NOT NULL COMMENT '用户 id',
  `agent_id`     BIGINT        DEFAULT NULL COMMENT '经纪人 id（取房源维护人）',
  `appoint_time` DATETIME      DEFAULT NULL COMMENT '预约看房时间',
  `status`       TINYINT      NOT NULL DEFAULT 0 COMMENT '0 待确认 1 已确认 2 已完成 3 已取消',
  `remark`       VARCHAR(255)  DEFAULT NULL COMMENT '备注',
  `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_agent` (`agent_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT '预约看房单';

DROP TABLE IF EXISTS `entrust`;
CREATE TABLE `entrust` (
  `id`             BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`        BIGINT         NOT NULL COMMENT '用户 id',
  `entrust_type`   TINYINT        NOT NULL COMMENT '1 卖房 2 出租',
  `community_name` VARCHAR(64)    NOT NULL DEFAULT '' COMMENT '小区名称',
  `layout`         VARCHAR(32)     DEFAULT NULL COMMENT '户型',
  `area`           DECIMAL(8, 2)   DEFAULT NULL COMMENT '面积（平）',
  `expect_price`   DECIMAL(12, 2)  DEFAULT NULL COMMENT '期望价格（卖房为总价元，出租为元/月）',
  `contact_phone`  VARCHAR(20)    NOT NULL DEFAULT '' COMMENT '联系电话',
  `status`         TINYINT        NOT NULL DEFAULT 0 COMMENT '0 待跟进 1 跟进中 2 已完成',
  `create_time`    DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`    DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT '业主委托单';

DROP TABLE IF EXISTS `review`;
CREATE TABLE `review` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `target_type` TINYINT      NOT NULL COMMENT '1 经纪人 2 房源',
  `target_id`   BIGINT       NOT NULL COMMENT '对象 id',
  `user_id`     BIGINT       NOT NULL COMMENT '用户 id',
  `star`        TINYINT      NOT NULL DEFAULT 5 COMMENT '星级 1-5',
  `content`     VARCHAR(500)  DEFAULT NULL COMMENT '评价内容',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_target` (`target_type`, `target_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT '评价';

DROP TABLE IF EXISTS `admin_user`;
CREATE TABLE `admin_user` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username`    VARCHAR(32) NOT NULL COMMENT '用户名',
  `password`    VARCHAR(64) NOT NULL DEFAULT '' COMMENT '密码（演示明文）',
  `role`        VARCHAR(16) NOT NULL DEFAULT 'agent' COMMENT 'admin/agent',
  `agent_id`    BIGINT       DEFAULT NULL COMMENT 'role=agent 时关联 agent.id',
  `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT '管理端账号';

-- ============================================================================
-- 演示数据
-- ============================================================================

-- 1 城市 / 2 区域 / 3 商圈（坐标取演示城市北京）
INSERT INTO `city` (`id`, `name`, `status`) VALUES
(1, '北京市', 1);

INSERT INTO `district` (`id`, `city_id`, `name`) VALUES
(1, 1, '海淀区'),
(2, 1, '朝阳区');

INSERT INTO `bizcircle` (`id`, `district_id`, `name`) VALUES
(1, 1, '中关村'),
(2, 1, '五道口'),
(3, 2, '望京');

-- 3 个小区
INSERT INTO `community` (`id`, `bizcircle_id`, `name`, `address`, `build_year`, `avg_price`, `lng`, `lat`) VALUES
(1, 1, '大河庄苑',   '海淀区苏州街3号', '2008', 45000.00, 116.306270, 39.982470),
(2, 2, '华清嘉园', '海淀区成府路28号',  '2005', 52000.00, 116.337960, 39.992340),
(3, 3, '望京西园', '朝阳区望京街10号', '2012', 48000.00, 116.450740, 39.992910);

-- 每小区 2 栋
INSERT INTO `building` (`id`, `community_id`, `building_no`, `total_floor`) VALUES
(1, 1, '1栋', 18),
(2, 1, '2栋', 18),
(3, 2, '1栋', 26),
(4, 2, '2栋', 26),
(5, 3, '1栋', 32),
(6, 3, '2栋', 32);

-- 楼栋户室
INSERT INTO `unit` (`id`, `building_id`, `unit`, `unit_no`, `area`, `layout`) VALUES
(1,  1, '1单元', '101',  89.00, '3室2厅'),
(2,  1, '1单元', '102', 120.00, '4室2厅'),
(3,  1, '1单元', '201',  89.00, '3室2厅'),
(4,  1, '1单元', '202',  75.00, '2室2厅'),
(5,  2, '2单元', '101',  89.00, '3室2厅'),
(6,  2, '2单元', '102', 120.00, '4室2厅'),
(7,  3, '1单元', '101',  78.00, '2室2厅'),
(8,  3, '1单元', '102', 143.00, '4室2厅'),
(9,  3, '1单元', '201',  78.00, '2室2厅'),
(10, 4, '2单元', '101', 110.00, '3室2厅'),
(11, 4, '2单元', '102', 143.00, '4室2厅'),
(12, 5, '1单元', '101',  95.00, '3室2厅'),
(13, 5, '1单元', '102', 135.00, '4室2厅'),
(14, 5, '1单元', '301',  40.00, '1室1厅'),
(15, 6, '2单元', '101',  95.00, '3室2厅'),
(16, 6, '2单元', '102',  60.00, '2室1厅');

-- 2 个经纪人
INSERT INTO `agent` (`id`, `name`, `phone`, `store_name`, `title`, `score`, `status`) VALUES
(1, '王强', '13800001111', '链家苏州街店', '资深经纪人', 4.8, 1),
(2, '李婷', '13800002222', '我爱我家五道口店', '金牌经纪人', 4.6, 1);

-- 6 套出售房源（id=6 为下架演示）
INSERT INTO `house_sell` (`id`, `unit_id`, `community_id`, `title`, `layout`, `area`, `orientation`, `floor_info`, `total_price`, `unit_price`, `decoration`, `tags`, `status`, `agent_id`) VALUES
(1, 1,  1, '大河庄苑南北通透三居室 满五唯一', '3室2厅',  89.00, '南北', '中楼层/共18层', 3560000.00, 40000.00, '精装', '满五唯一,近地铁,学区房', 1, 1),
(2, 2,  1, '大河庄苑大四房 改善首选 诚心出售', '4室2厅', 120.00, '南',   '高楼层/共18层', 6240000.00, 52000.00, '豪装', '改善型,带车位',           1, 2),
(3, 7,  2, '华清嘉园温馨两房 拎包入住',     '2室2厅',  78.00, '南',   '低楼层/共26层', 3900000.00, 50000.00, '精装', '拎包入住,近地铁',         1, 1),
(4, 8,  2, '华清嘉园景观大四房 满二',       '4室2厅', 143.00, '南北', '高楼层/共26层', 7865000.00, 55000.00, '豪装', '满二,景观房',             1, 2),
(5, 12, 3, '望京西园经典三房 视野开阔',     '3室2厅',  95.00, '东南', '中楼层/共32层', 4275000.00, 45000.00, '简装', '近地铁,随时看房',         1, 1),
(6, 13, 3, '望京西园大四房 业主急售',       '4室2厅', 135.00, '南北', '低楼层/共32层', 5535000.00, 41000.00, '毛坯', '急售,满五唯一',           0, 2);

-- 4 套出租房源（id=4 为下架演示；id=3 为合租演示）
INSERT INTO `house_rent` (`id`, `unit_id`, `community_id`, `title`, `layout`, `area`, `orientation`, `floor_info`, `rent_price`, `deposit`, `rent_type`, `tags`, `status`, `agent_id`) VALUES
(1, 5,  1, '大河庄苑精装三房 整租 近地铁',   '3室2厅', 89.00, '南北', '中楼层/共18层', 5500.00, '押一付三', 1, '整租,近地铁,拎包入住', 1, 1),
(2, 9,  2, '华清嘉园两房整租 家电齐全',    '2室2厅', 78.00, '南',   '低楼层/共26层', 4800.00, '押一付一', 1, '家电齐全,随时看房',   1, 2),
(3, 15, 3, '望京西园合租单间 朝南主卧',    '3室2厅', 95.00, '南',   '中楼层/共32层', 2200.00, '押一付一', 2, '合租,朝南主卧',       1, 1),
(4, 14, 3, '望京西园单身公寓 整租一居',    '1室1厅', 40.00, '北',   '高楼层/共32层', 3200.00, '押一付三', 1, '单身公寓,近地铁',     0, 2);

-- 每套 2-3 张占位图（house_type：1 出售 2 出租；img_type：1 室内 2 户型图 3 小区图）
INSERT INTO `house_image` (`house_type`, `house_id`, `url`, `img_type`, `sort`) VALUES
(1, 1, 'https://via.placeholder.com/800x600?text=sell-1-room-1', 1, 1),
(1, 1, 'https://via.placeholder.com/800x600?text=sell-1-room-2', 1, 2),
(1, 1, 'https://via.placeholder.com/800x600?text=sell-1-layout', 2, 3),
(1, 2, 'https://via.placeholder.com/800x600?text=sell-2-room-1', 1, 1),
(1, 2, 'https://via.placeholder.com/800x600?text=sell-2-layout', 2, 2),
(1, 3, 'https://via.placeholder.com/800x600?text=sell-3-room-1', 1, 1),
(1, 3, 'https://via.placeholder.com/800x600?text=sell-3-room-2', 1, 2),
(1, 3, 'https://via.placeholder.com/800x600?text=sell-3-layout', 2, 3),
(1, 4, 'https://via.placeholder.com/800x600?text=sell-4-room-1', 1, 1),
(1, 4, 'https://via.placeholder.com/800x600?text=sell-4-layout', 2, 2),
(1, 5, 'https://via.placeholder.com/800x600?text=sell-5-room-1', 1, 1),
(1, 5, 'https://via.placeholder.com/800x600?text=sell-5-layout', 2, 2),
(1, 6, 'https://via.placeholder.com/800x600?text=sell-6-room-1', 1, 1),
(1, 6, 'https://via.placeholder.com/800x600?text=sell-6-layout', 2, 2),
(2, 1, 'https://via.placeholder.com/800x600?text=rent-1-room-1', 1, 1),
(2, 1, 'https://via.placeholder.com/800x600?text=rent-1-room-2', 1, 2),
(2, 1, 'https://via.placeholder.com/800x600?text=rent-1-layout', 2, 3),
(2, 2, 'https://via.placeholder.com/800x600?text=rent-2-room-1', 1, 1),
(2, 2, 'https://via.placeholder.com/800x600?text=rent-2-layout', 2, 2),
(2, 3, 'https://via.placeholder.com/800x600?text=rent-3-room-1', 1, 1),
(2, 3, 'https://via.placeholder.com/800x600?text=rent-3-layout', 2, 2),
(2, 4, 'https://via.placeholder.com/800x600?text=rent-4-room-1', 1, 1),
(2, 4, 'https://via.placeholder.com/800x600?text=rent-4-layout', 2, 2);

-- 调价历史演示（出售 1 降价两次、出售 3 降价一次、出租 2 降租一次）
INSERT INTO `house_price_log` (`house_type`, `house_id`, `old_price`, `new_price`, `created_by`, `create_time`) VALUES
(1, 1, 3680000.00, 3600000.00, 'agent01', '2026-07-10 10:12:00'),
(1, 1, 3600000.00, 3560000.00, 'agent01', '2026-07-25 15:40:00'),
(1, 3, 3990000.00, 3900000.00, 'agent01', '2026-07-18 09:30:00'),
(2, 2, 5000.00,    4800.00,    'agent01', '2026-07-20 11:05:00');

-- 状态流水演示（上架 / 下架留痕）
INSERT INTO `house_status_log` (`house_type`, `house_id`, `change_type`, `from_status`, `to_status`, `operator`, `create_time`) VALUES
(1, 1, 'online',  NULL, 1, 'agent01', '2026-07-01 09:00:00'),
(1, 6, 'online',  NULL, 1, 'agent01', '2026-07-02 09:00:00'),
(1, 6, 'offline', 1,    0, 'admin',   '2026-08-01 16:20:00'),
(2, 1, 'online',  NULL, 1, 'agent01', '2026-07-03 09:00:00'),
(2, 4, 'online',  NULL, 1, 'agent01', '2026-07-04 09:00:00'),
(2, 4, 'offline', 1,    0, 'admin',   '2026-08-02 10:10:00');

-- ACN 协作角色演示（录入/维护/钥匙/实勘分佣）
INSERT INTO `house_role` (`house_type`, `house_id`, `agent_id`, `role`, `commission_pct`) VALUES
(1, 1, 1, 'record',   30.00),
(1, 1, 1, 'maintain', 30.00),
(1, 1, 2, 'key',      10.00),
(1, 1, 2, 'survey',   10.00),
(1, 2, 2, 'record',   40.00),
(1, 2, 2, 'maintain', 30.00),
(2, 1, 1, 'record',   40.00),
(2, 1, 1, 'maintain', 30.00);

-- 钥匙记录演示
INSERT INTO `key_record` (`house_type`, `house_id`, `agent_id`, `action`, `action_time`, `remark`) VALUES
(1, 1, 2, 0, '2026-07-15 09:30:00', '业主托管一把钥匙'),
(1, 1, 2, 1, '2026-07-22 14:00:00', '带看借出'),
(1, 1, 2, 2, '2026-07-22 17:30:00', '带看结束归还');

-- 实勘报告演示（1 条已通过、1 条待审）
INSERT INTO `survey_report` (`house_type`, `house_id`, `agent_id`, `content`, `images`, `status`) VALUES
(1, 1, 2, '实勘完成：房屋南北通透，采光良好，装修保养新，与楼盘字典信息一致。',
 'https://via.placeholder.com/800x600?text=survey-1-1,https://via.placeholder.com/800x600?text=survey-1-2', 1),
(2, 1, 1, '实勘完成：整租房源，家电齐全，可拎包入住。',
 'https://via.placeholder.com/800x600?text=survey-2-1', 0);

-- C 端测试用户 13800000001/123456
INSERT INTO `user` (`id`, `phone`, `nickname`, `avatar`, `password`) VALUES
(1, '13800000001', '演示用户', 'https://via.placeholder.com/100x100?text=avatar', '123456');

-- 收藏演示
INSERT INTO `favorite` (`user_id`, `house_type`, `house_id`) VALUES
(1, 1, 2);

-- 预约演示（1 条已确认、1 条待确认）
INSERT INTO `appointment` (`house_type`, `house_id`, `user_id`, `agent_id`, `appoint_time`, `status`, `remark`) VALUES
(1, 1, 1, 1, '2026-08-09 10:00:00', 1, '周末上午看房'),
(2, 1, 1, 1, '2026-08-10 14:30:00', 0, '想看看采光');

-- 委托演示
INSERT INTO `entrust` (`user_id`, `entrust_type`, `community_name`, `layout`, `area`, `expect_price`, `contact_phone`, `status`) VALUES
(1, 1, '大河庄苑', '3室2厅', 89.00, 4000000.00, '13800000001', 0),
(1, 2, '望京西园', '1室1厅', 40.00, 3500.00, '13800000001', 1);

-- 评价演示（1 条评经纪人、1 条评房源）
INSERT INTO `review` (`target_type`, `target_id`, `user_id`, `star`, `content`) VALUES
(1, 1, 1, 5, '王经纪人服务专业，带看效率高。'),
(2, 1, 1, 4, '房源真实，与描述一致。');

-- 管理端账号：admin/123456（admin）、agent01/123456（agent，关联经纪人 1 王强）
INSERT INTO `admin_user` (`id`, `username`, `password`, `role`, `agent_id`) VALUES
(1, 'admin',   '123456', 'admin', NULL),
(2, 'agent01', '123456', 'agent', 1);

-- ============================================================================
-- V1.1 新增：客户管理（规范 4.1 节）
-- ============================================================================

DROP TABLE IF EXISTS `customer_follow`;
DROP TABLE IF EXISTS `customer`;
CREATE TABLE `customer` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name`        VARCHAR(32)  NOT NULL DEFAULT '' COMMENT '客户姓名',
  `phone`       VARCHAR(20)  NOT NULL DEFAULT '' COMMENT '客户电话',
  `type`        TINYINT      NOT NULL DEFAULT 1 COMMENT '1 买卖客户 2 租赁客户',
  `intent`      VARCHAR(255)  DEFAULT NULL COMMENT '意向：区域/预算/户型等文本',
  `agent_id`    BIGINT        DEFAULT NULL COMMENT '归属经纪人（agent.id）',
  `status`      TINYINT      NOT NULL DEFAULT 0 COMMENT '0 潜在 1 跟进中 2 已成交 3 已流失',
  `remark`      VARCHAR(255)  DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_agent` (`agent_id`),
  KEY `idx_status` (`status`),
  KEY `idx_type` (`type`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT '客户';

DROP TABLE IF EXISTS `customer_follow`;
CREATE TABLE `customer_follow` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `customer_id` BIGINT       NOT NULL COMMENT '客户 id',
  `agent_id`    BIGINT        DEFAULT NULL COMMENT '跟进经纪人 id',
  `content`     VARCHAR(500)  DEFAULT NULL COMMENT '跟进内容',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_customer` (`customer_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT '客户跟进';

-- ============================================================================
-- V1.1 新增：员工考勤管理（规范 4.2 节）
-- ============================================================================

DROP TABLE IF EXISTS `attendance`;
CREATE TABLE `attendance` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `agent_id`    BIGINT       NOT NULL COMMENT '经纪人 id',
  `work_date`   DATE         NOT NULL COMMENT '考勤日期',
  `check_in`    DATETIME      DEFAULT NULL COMMENT '上班打卡时间',
  `check_out`   DATETIME      DEFAULT NULL COMMENT '下班打卡时间',
  `status`      TINYINT      NOT NULL DEFAULT 0 COMMENT '0 正常 1 迟到 2 早退 3 旷工 4 请假 5 休息',
  `remark`      VARCHAR(255)  DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_agent_date` (`agent_id`, `work_date`),
  KEY `idx_work_date` (`work_date`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT '考勤';

DROP TABLE IF EXISTS `leave_apply`;
CREATE TABLE `leave_apply` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `agent_id`    BIGINT       NOT NULL COMMENT '经纪人 id',
  `leave_type`  VARCHAR(16)  NOT NULL DEFAULT '' COMMENT '事假/病假/年假/其他',
  `start_time`  DATETIME     NOT NULL COMMENT '请假开始时间',
  `end_time`    DATETIME     NOT NULL COMMENT '请假结束时间',
  `reason`      VARCHAR(255)  DEFAULT NULL COMMENT '请假事由',
  `status`      TINYINT      NOT NULL DEFAULT 0 COMMENT '0 待审批 1 已批准 2 已驳回',
  `auditor`     VARCHAR(32)   DEFAULT NULL COMMENT '审批人用户名',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_agent` (`agent_id`),
  KEY `idx_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT '请假申请';

-- ============================================================================
-- V1.1 演示数据
-- ============================================================================

-- 4 个客户（2 买卖 + 2 租赁，归属经纪人 1/2）
INSERT INTO `customer` (`id`, `name`, `phone`, `type`, `intent`, `agent_id`, `status`, `remark`) VALUES
(1, '张先生', '13911110001', 1, '海淀区三居室，预算400万左右', 1, 1, '老客户介绍'),
(2, '刘女士', '13911110002', 1, '朝阳区四居室，预算600万以内', 2, 0, NULL),
(3, '陈先生', '13911110003', 2, '大河庄苑附近两房，月租5000以内', 1, 1, NULL),
(4, '赵女士', '13911110004', 2, '望京西园合租单间，拎包入住', 2, 2, '已成交');

-- 客户跟进（每客户 1-2 条）
INSERT INTO `customer_follow` (`customer_id`, `agent_id`, `content`, `create_time`) VALUES
(1, 1, '电话沟通，确认预算400万，偏好大河庄苑小区。', '2026-08-01 10:00:00'),
(1, 1, '带看大河庄苑89平三房，客户较满意，回去商量。', '2026-08-05 16:30:00'),
(2, 2, '初步接洽，需求四居室，持续关注。', '2026-08-03 11:00:00'),
(3, 1, '微信沟通，约本周末看房。', '2026-08-06 09:20:00'),
(4, 2, '已签约，租期一年，押一付三。', '2026-08-04 15:00:00');

-- 经纪人 1 近 10 天考勤样例（CURDATE() 相对日期；覆盖 正常/迟到/早退/请假/休息/旷工；
-- 当天不建记录，方便演示 check-in）
INSERT INTO `attendance` (`agent_id`, `work_date`, `check_in`, `check_out`, `status`, `remark`) VALUES
(1, CURDATE() - INTERVAL 10 DAY, CONCAT(CURDATE() - INTERVAL 10 DAY, ' 09:05:00'), CONCAT(CURDATE() - INTERVAL 10 DAY, ' 18:05:00'), 0, NULL),
(1, CURDATE() - INTERVAL 9 DAY,  CONCAT(CURDATE() - INTERVAL 9 DAY,  ' 09:40:00'), CONCAT(CURDATE() - INTERVAL 9 DAY,  ' 18:10:00'), 1, '迟到'),
(1, CURDATE() - INTERVAL 8 DAY,  CONCAT(CURDATE() - INTERVAL 8 DAY,  ' 09:10:00'), CONCAT(CURDATE() - INTERVAL 8 DAY,  ' 18:15:00'), 0, NULL),
(1, CURDATE() - INTERVAL 7 DAY,  CONCAT(CURDATE() - INTERVAL 7 DAY,  ' 09:00:00'), CONCAT(CURDATE() - INTERVAL 7 DAY,  ' 16:30:00'), 2, '早退'),
(1, CURDATE() - INTERVAL 6 DAY,  NULL, NULL, 5, '休息'),
(1, CURDATE() - INTERVAL 5 DAY,  NULL, NULL, 4, '事假'),
(1, CURDATE() - INTERVAL 4 DAY,  CONCAT(CURDATE() - INTERVAL 4 DAY,  ' 09:08:00'), CONCAT(CURDATE() - INTERVAL 4 DAY,  ' 18:20:00'), 0, NULL),
(1, CURDATE() - INTERVAL 3 DAY,  NULL, NULL, 3, '未打卡未请假'),
(1, CURDATE() - INTERVAL 2 DAY,  CONCAT(CURDATE() - INTERVAL 2 DAY,  ' 09:55:00'), CONCAT(CURDATE() - INTERVAL 2 DAY,  ' 18:40:00'), 1, '迟到'),
(1, CURDATE() - INTERVAL 1 DAY,  CONCAT(CURDATE() - INTERVAL 1 DAY,  ' 08:58:00'), CONCAT(CURDATE() - INTERVAL 1 DAY,  ' 18:02:00'), 0, NULL);

-- 1 条待审批请假申请（经纪人 1，3-4 天后两天事假）
INSERT INTO `leave_apply` (`agent_id`, `leave_type`, `start_time`, `end_time`, `reason`, `status`, `auditor`) VALUES
(1, '事假', CONCAT(CURDATE() + INTERVAL 3 DAY, ' 09:00:00'), CONCAT(CURDATE() + INTERVAL 4 DAY, ' 18:00:00'), '家中有事，申请事假两天', 0, NULL);

-- ============================================================================
-- V2.2 系统管理：菜单 / 角色 / 角色菜单授权
-- admin_user.role 约定为 sys_role.code（admin 管理员 / sales 业务员）
-- ============================================================================

DROP TABLE IF EXISTS `sys_role_menu`;
DROP TABLE IF EXISTS `sys_role`;
DROP TABLE IF EXISTS `sys_menu`;

CREATE TABLE `sys_menu` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `parent_id`   BIGINT      NOT NULL DEFAULT 0 COMMENT '父菜单 ID（0 顶级）',
  `title`       VARCHAR(32) NOT NULL COMMENT '菜单标题',
  `path`        VARCHAR(64) NOT NULL DEFAULT '' COMMENT '路由路径（分组可为空）',
  `icon`        VARCHAR(32)          DEFAULT NULL COMMENT '图标（Element Plus 图标名）',
  `sort`        INT         NOT NULL DEFAULT 0 COMMENT '排序，小的在前',
  `status`      TINYINT     NOT NULL DEFAULT 1 COMMENT '0 停用 1 启用',
  `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT '后台菜单';

CREATE TABLE `sys_role` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `code`        VARCHAR(32) NOT NULL COMMENT '角色编码（admin/sales）',
  `name`        VARCHAR(32) NOT NULL COMMENT '角色名称',
  `remark`      VARCHAR(255)         DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT '角色';

CREATE TABLE `sys_role_menu` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `role_id`     BIGINT      NOT NULL COMMENT '角色 ID',
  `menu_id`     BIGINT      NOT NULL COMMENT '菜单 ID',
  `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_menu` (`role_id`, `menu_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT '角色-菜单授权';

-- 菜单种子数据（与前端路由对应；分组 path 为空）
INSERT INTO `sys_menu` (`id`, `parent_id`, `title`, `path`, `icon`, `sort`, `status`) VALUES
(1,  0,  '数据看板', '/dashboard',        'DataAnalysis',    1,  1),
(2,  0,  '卖房管理', '',                  'House',          2,  1),
(3,  2,  '房屋数据填报', '/house/sell/fill', 'DocumentAdd', 1,  1),
(4,  2,  '房屋数据列表', '/house/sell',       'List',        2,  1),
(5,  2,  '客户维护',   '/customer?type=1',   'User',        3,  1),
(6,  0,  '租房管理', '',                  'OfficeBuilding', 3,  1),
(7,  6,  '房屋数据填报', '/house/rent/fill', 'DocumentAdd', 1,  1),
(8,  6,  '房屋数据列表', '/house/rent',       'List',        2,  1),
(9,  6,  '客户维护',   '/customer?type=2',   'User',        3,  1),
(10, 0,  '考勤管理', '/attendance',       'Clock',          4,  1),
(11, 0,  '预约管理', '/appointment',      'Calendar',       5,  1),
(12, 0,  '委托管理', '/entrust',          'Document',       6,  1),
(13, 0,  '小区管理', '/community',        'MapLocation',    7,  1),
(14, 0,  '实勘管理', '/survey',           'Camera',         8,  1),
(15, 0,  '钥匙管理', '/key',              'Key',            9,  1),
(16, 0,  '评价管理', '/review',           'Star',           10, 1),
(17, 0,  '系统管理', '',                  'Setting',        99, 1),
(18, 17, '菜单管理', '/sys/menu',         'Menu',           1,  1),
(19, 17, '员工管理', '/sys/staff',        'UserFilled',     2,  1),
(20, 17, '权限管理', '/sys/role',         'Lock',           3,  1);

-- 内置角色
INSERT INTO `sys_role` (`id`, `code`, `name`, `remark`) VALUES
(1, 'admin', '管理员', '拥有全部菜单权限'),
(2, 'sales', '业务员', '经纪人/业务员，默认无系统管理');

-- 授权：admin 全部菜单；sales 除系统管理（17/18/19/20）外全部
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, id FROM `sys_menu`;

INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 2, id FROM `sys_menu` WHERE id NOT IN (17, 18, 19, 20);

-- 原 agent01 账号角色归入 sales 业务员
UPDATE `admin_user` SET `role` = 'sales' WHERE `username` = 'agent01';

-- ============================================================================
-- V2.2 优化：rooms 字段、店长角色、资源池菜单、演示账号
-- ============================================================================

ALTER TABLE `house_rent` ADD COLUMN `rooms` VARCHAR(500) DEFAULT NULL COMMENT '合租房间信息 JSON';

-- 补充经纪人：店长 / 业务员2
INSERT INTO `agent` (`id`, `name`, `phone`, `store_name`, `title`, `score`, `status`) VALUES
(3, '店长',    '13800003333', '总店', '店长', 5.0, 1),
(4, '业务员2', '13800004444', '门店A', '经纪人', 4.5, 1);

-- 管理端演示账号：manager01/123456（店长）、agent02/123456（业务员）
INSERT INTO `admin_user` (`id`, `username`, `password`, `role`, `agent_id`) VALUES
(3, 'manager01', '123456', 'store_manager', 3),
(4, 'agent02',   '123456', 'sales',         4);

-- 店长角色
INSERT INTO `sys_role` (`id`, `code`, `name`, `remark`) VALUES
(3, 'store_manager', '店长', '门店店长，可见资源池');

-- 房屋资源池菜单（卖房管理/租房管理下）
INSERT INTO `sys_menu` (`id`, `parent_id`, `title`, `path`, `icon`, `sort`, `status`) VALUES
(21, 2, '房屋资源池', '/house/sell/pool', 'OfficeBuilding', 4, 1),
(22, 6, '房屋资源池', '/house/rent/pool', 'OfficeBuilding', 4, 1);

-- 管理员授权新增资源池菜单
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(1, 21), (1, 22);

-- 店长授权：除系统管理外全部菜单（含资源池）
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 3, `id` FROM `sys_menu` WHERE `id` NOT IN (17, 18, 19, 20);


-- ============================================================================
-- 更多业务员账号与演示数据（方便权限验证）
-- ============================================================================

INSERT INTO `agent` (`id`, `name`, `phone`, `store_name`, `title`, `score`, `status`) VALUES
(5, '赵敏', '13800005555', '链家望京店', '资深经纪人', 4.7, 1),
(6, '孙伟', '13800006666', '我爱我家望京店', '高级经纪人', 4.5, 1);

INSERT INTO `admin_user` (`id`, `username`, `password`, `role`, `agent_id`) VALUES
(5, 'agent03', '123456', 'sales', 5),
(6, 'agent04', '123456', 'sales', 6);

-- agent03/agent04 的出售房源
INSERT INTO `house_sell` (`id`, `unit_id`, `community_id`, `title`, `layout`, `area`, `orientation`, `floor_info`, `total_price`, `unit_price`, `decoration`, `tags`, `status`, `agent_id`) VALUES
(7, 10, 2, '华清嘉园舒适三居 近地铁',        '3室2厅',  95.00, '东南', '中楼层/共26层', 4600000.00, 48421.00, '精装', '近地铁,随时看房', 1, 5),
(8, 11, 2, '华清嘉园改善四房 视野开阔',      '4室2厅', 128.00, '南北', '高楼层/共26层', 6800000.00, 53125.00, '豪装', '改善型,采光好',   1, 6);

-- agent03/agent04 的出租房源
INSERT INTO `house_rent` (`id`, `unit_id`, `community_id`, `title`, `layout`, `area`, `orientation`, `floor_info`, `rent_price`, `deposit`, `rent_type`, `tags`, `status`, `agent_id`) VALUES
(5, 6,  2, '华清嘉园精装两房 整租',         '2室2厅', 78.00, '南',   '中楼层/共26层', 5200.00, '押一付三', 1, '整租,家电齐全',       1, 5),
(6, 16, 3, '望京西园温馨一居 整租',         '1室1厅', 60.00, '南',   '低楼层/共32层', 3500.00, '押一付一', 1, '整租,拎包入住',       1, 6);

-- 新房源图片
INSERT INTO `house_image` (`house_type`, `house_id`, `url`, `img_type`, `sort`) VALUES
(1, 7, 'https://via.placeholder.com/800x600?text=sell-7-room-1', 1, 1),
(1, 7, 'https://via.placeholder.com/800x600?text=sell-7-layout', 2, 2),
(1, 8, 'https://via.placeholder.com/800x600?text=sell-8-room-1', 1, 1),
(1, 8, 'https://via.placeholder.com/800x600?text=sell-8-layout', 2, 2),
(2, 5, 'https://via.placeholder.com/800x600?text=rent-5-room-1', 1, 1),
(2, 5, 'https://via.placeholder.com/800x600?text=rent-5-layout', 2, 2),
(2, 6, 'https://via.placeholder.com/800x600?text=rent-6-room-1', 1, 1),
(2, 6, 'https://via.placeholder.com/800x600?text=rent-6-layout', 2, 2);

-- 各业务员专属客户
INSERT INTO `customer` (`id`, `name`, `phone`, `type`, `intent`, `agent_id`, `status`, `remark`) VALUES
(7, '陈先生', '13911110003', 1, '朝阳区四居室，预算600万以内',  5, 1, '周末可看房'),
(8, '周女士', '13911110004', 2, '望京西园一居，月租3000左右',    6, 0, '长租优先'),
(9, '吴先生', '13911110005', 1, '华清嘉园三居，预算450万左右',  5, 1, '学区需求'),
(10, '郑女士', '13911110006', 2, '朝阳两房整租，预算5000以内',    6, 1, '近地铁');

INSERT INTO `customer_follow` (`customer_id`, `agent_id`, `content`, `create_time`) VALUES
(7, 5, '电话沟通，客户对华清嘉园三居感兴趣，已约周末带看。', '2026-08-08 10:30:00'),
(8, 6, '微信联系，客户希望先看望京西园一居图片。',       '2026-08-09 14:00:00'),
(9, 5, '发送华清嘉园三居资料，客户反馈价格略高。',       '2026-08-10 16:00:00'),
(10, 6, '确认预算和通勤要求，准备推荐朝阳两房。',         '2026-08-10 11:30:00');
