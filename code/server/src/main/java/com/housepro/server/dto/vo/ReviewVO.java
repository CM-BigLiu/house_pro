package com.housepro.server.dto.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 评价（管理端列表用） */
@Data
public class ReviewVO {
    private Long id;
    /** 1 经纪人 2 房源 */
    private Integer targetType;
    private Long targetId;
    /** 对象名称：经纪人姓名或房源标题 */
    private String targetName;
    private Long userId;
    private String userNickname;
    private Integer star;
    private String content;
    private LocalDateTime createTime;
}
