package com.housepro.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 业主委托单 */
@Data
@TableName("entrust")
public class Entrust {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    /** 1 卖房 2 出租 */
    private Integer entrustType;
    private String communityName;
    private String layout;
    private BigDecimal area;
    /** 期望价格（卖房为总价元，出租为元/月） */
    private BigDecimal expectPrice;
    private String contactPhone;
    /** 0 待跟进 1 跟进中 2 已完成 */
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
