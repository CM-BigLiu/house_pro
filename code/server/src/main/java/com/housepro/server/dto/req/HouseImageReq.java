package com.housepro.server.dto.req;

import lombok.Data;

/** 房源图片 */
@Data
public class HouseImageReq {
    private String url;
    /** 1 室内 2 户型图 3 小区图 */
    private Integer imgType;
    private Integer sort;
}
