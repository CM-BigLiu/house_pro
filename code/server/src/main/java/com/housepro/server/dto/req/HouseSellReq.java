package com.housepro.server.dto.req;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 出售房源新增/修改。
 * 修改时总价/单价/状态不生效——必须走 /price、/status 专用接口以写日志。
 */
@Data
public class HouseSellReq {
    private Long unitId;
    private Long communityId;
    private String title;
    private String layout;
    private BigDecimal area;
    private String orientation;
    private String floorInfo;
    private BigDecimal totalPrice;
    /** 单价（元/平），不传时按 总价/面积 自动计算 */
    private BigDecimal unitPrice;
    private String decoration;
    private String tags;
    /** 新增时可选，默认 1（上架） */
    private Integer status;
    /** 维护人 agent.id */
    private Long agentId;
    /** 房源图片 */
    private List<HouseImageReq> images;
}
