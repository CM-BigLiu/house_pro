package com.housepro.server.dto.req;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 出租房源新增/修改。
 * 修改时租金/状态不生效——必须走 /price、/status 专用接口以写日志。
 */
@Data
public class HouseRentReq {
    private Long unitId;
    private Long communityId;
    private String title;
    private String layout;
    private BigDecimal area;
    private String orientation;
    private String floorInfo;
    private BigDecimal rentPrice;
    private String deposit;
    /** 1 整租 2 合租 */
    private Integer rentType;
    private String tags;
    /** 新增时可选，默认 1（上架） */
    private Integer status;
    private Long agentId;
    /** 合租时各房间信息 JSON */
    private String rooms;
    /** 房源图片 */
    private List<HouseImageReq> images;
}
