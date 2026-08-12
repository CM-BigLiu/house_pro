package com.housepro.server.dto.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 预约单（C 端我的预约 / 管理端预约列表共用） */
@Data
public class AppointmentVO {
    private Long id;
    private Integer houseType;
    private Long houseId;
    private LocalDateTime appointTime;
    /** 0 待确认 1 已确认 2 已完成 3 已取消 */
    private Integer status;
    private String remark;
    private LocalDateTime createTime;

    // 房源摘要
    private String houseTitle;
    private String communityName;
    private String coverImage;
    /** 出售为总价（元），出租为租金（元/月） */
    private BigDecimal price;

    // 经纪人
    private Long agentId;
    private String agentName;
    private String agentPhone;

    // 用户（管理端列表用）
    private Long userId;
    private String userPhone;
    private String userNickname;
}
