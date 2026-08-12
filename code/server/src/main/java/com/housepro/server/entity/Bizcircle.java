package com.housepro.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 楼盘字典：商圈 */
@Data
@TableName("bizcircle")
public class Bizcircle {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long districtId;
    private String name;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
