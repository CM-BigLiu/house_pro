package com.housepro.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 评价 */
@Data
@TableName("review")
public class Review {
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 1 经纪人 2 房源 */
    private Integer targetType;
    private Long targetId;
    private Long userId;
    /** 星级 1-5 */
    private Integer star;
    private String content;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
