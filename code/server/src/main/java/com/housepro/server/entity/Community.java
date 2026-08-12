package com.housepro.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 楼盘字典：小区 */
@Data
@TableName("community")
public class Community {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long bizcircleId;
    private String name;
    private String address;
    /** 建成年代，如 2008 */
    private String buildYear;
    /** 小区均价（元/平） */
    private BigDecimal avgPrice;
    private BigDecimal lng;
    private BigDecimal lat;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
