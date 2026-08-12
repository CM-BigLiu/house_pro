package com.housepro.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 楼盘字典：区域 */
@Data
@TableName("district")
public class District {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long cityId;
    private String name;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
