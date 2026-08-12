package com.housepro.server.dto.req;

import lombok.Data;

/** 提交评价：{targetType, targetId, star, content} */
@Data
public class ReviewReq {
    /** 1 经纪人 2 房源 */
    private Integer targetType;
    private Long targetId;
    /** 星级 1-5 */
    private Integer star;
    private String content;
}
