from pathlib import Path

p = Path(r'D:\\04-profile\\test\\house_pro\\code\\sql\\house_pro.sql')
append = """

-- ============================================================================
-- 更多业务员账号与演示数据（方便权限验证）
-- ============================================================================

INSERT INTO `agent` (`id`, `name`, `phone`, `store_name`, `title`, `score`, `status`) VALUES
(5, '赵敏', '13800005555', '链家江南店', '资深经纪人', 4.7, 1),
(6, '孙伟', '13800006666', '我爱我家滨江店', '高级经纪人', 4.5, 1);

INSERT INTO `admin_user` (`id`, `username`, `password`, `role`, `agent_id`) VALUES
(5, 'agent03', '123456', 'sales', 5),
(6, 'agent04', '123456', 'sales', 6);

-- agent03/agent04 的出售房源
INSERT INTO `house_sell` (`id`, `unit_id`, `community_id`, `title`, `layout`, `area`, `orientation`, `floor_info`, `total_price`, `unit_price`, `decoration`, `tags`, `status`, `agent_id`) VALUES
(7, 10, 2, '黄龙雅苑舒适三居 近地铁',        '3室2厅',  95.00, '东南', '中楼层/共26层', 4600000.00, 48421.00, '精装', '近地铁,随时看房', 1, 5),
(8, 11, 2, '黄龙雅苑改善四房 视野开阔',      '4室2厅', 128.00, '南北', '高楼层/共26层', 6800000.00, 53125.00, '豪装', '改善型,采光好',   1, 6);

-- agent03/agent04 的出租房源
INSERT INTO `house_rent` (`id`, `unit_id`, `community_id`, `title`, `layout`, `area`, `orientation`, `floor_info`, `rent_price`, `deposit`, `rent_type`, `tags`, `status`, `agent_id`) VALUES
(5, 6,  2, '黄龙雅苑精装两房 整租',         '2室2厅', 78.00, '南',   '中楼层/共26层', 5200.00, '押一付三', 1, '整租,家电齐全',       1, 5),
(6, 16, 3, '江南豪园温馨一居 整租',         '1室1厅', 60.00, '南',   '低楼层/共32层', 3500.00, '押一付一', 1, '整租,拎包入住',       1, 6);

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
(3, '陈先生', '13911110003', 1, '滨江区四居室，预算600万以内',  5, 1, '周末可看房'),
(4, '周女士', '13911110004', 2, '江南豪园一居，月租3000左右',    6, 0, '长租优先'),
(5, '吴先生', '13911110005', 1, '黄龙雅苑三居，预算450万左右',  5, 1, '学区需求'),
(6, '郑女士', '13911110006', 2, '滨江两房整租，预算5000以内',    6, 1, '近地铁');

INSERT INTO `customer_follow` (`customer_id`, `agent_id`, `content`, `create_time`) VALUES
(3, 5, '电话沟通，客户对黄龙雅苑三居感兴趣，已约周末带看。', '2026-08-08 10:30:00'),
(4, 6, '微信联系，客户希望先看江南豪园一居图片。',       '2026-08-09 14:00:00'),
(5, 5, '发送黄龙雅苑三居资料，客户反馈价格略高。',       '2026-08-10 16:00:00'),
(6, 6, '确认预算和通勤要求，准备推荐滨江两房。',         '2026-08-10 11:30:00');
"""

with open(p, 'a', encoding='utf-8') as f:
    f.write(append)
print('appended sample data to house_pro.sql')
