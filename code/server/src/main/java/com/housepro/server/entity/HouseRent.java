package com.housepro.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 出租房源 */
@Data
@TableName("house_rent")
public class HouseRent {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long unitId;
    private Long communityId;
    private String title;
    private String layout;
    private BigDecimal area;
    private String orientation;
    private String floorInfo;
    /** 租金（元/月） */
    private BigDecimal rentPrice;
    /** 押金方式，如 押一付三 */
    private String deposit;
    /** 1 整租 2 合租 */
    private Integer rentType;
    private String tags;
    /** 0 下架 1 上架 */
    private Integer status;
    private Long agentId;
    /** 合租房间信息 JSON */
    private String rooms;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
