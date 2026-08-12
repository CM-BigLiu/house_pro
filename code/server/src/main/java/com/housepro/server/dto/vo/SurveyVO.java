package com.housepro.server.dto.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 实勘报告（管理端列表用） */
@Data
public class SurveyVO {
    private Long id;
    private Integer houseType;
    private Long houseId;
    private String houseTitle;
    private Long agentId;
    private String agentName;
    private String content;
    private String images;
    /** 0 待审 1 通过 2 驳回 */
    private Integer status;
    private LocalDateTime createTime;
}
