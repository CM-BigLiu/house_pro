package com.housepro.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 出售房源 */
@Data
@TableName("house_sell")
public class HouseSell {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long unitId;
    private Long communityId;
    private String title;
    private String layout;
    /** 建筑面积（平） */
    private BigDecimal area;
    /** 朝向，如 南北 */
    private String orientation;
    /** 楼层信息，如 中楼层/共18层 */
    private String floorInfo;
    /** 总价（元） */
    private BigDecimal totalPrice;
    /** 单价（元/平） */
    private BigDecimal unitPrice;
    /** 装修，如 精装 */
    private String decoration;
    /** 标签，逗号分隔 */
    private String tags;
    /** 0 下架 1 上架 */
    private Integer status;
    /** 维护人（agent.id） */
    private Long agentId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
