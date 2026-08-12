package com.housepro.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 楼盘字典：户室 */
@Data
@TableName("unit")
public class Unit {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long buildingId;
    /** 户室号，如 1-101 */
    private String unitNo;
    /** 建筑面积（平） */
    private BigDecimal area;
   /** 户型，如 3室2厅 */
   private String layout;
   private LocalDateTime createTime;
   private LocalDateTime updateTime;
    /** 单元，如 1单元 */
    private String unit;
}
