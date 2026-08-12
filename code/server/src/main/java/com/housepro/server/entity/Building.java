package com.housepro.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 楼盘字典：楼栋 */
@Data
@TableName("building")
public class Building {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long communityId;
    /** 楼栋号，如 1栋 */
    private String buildingNo;
    private Integer totalFloor;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
