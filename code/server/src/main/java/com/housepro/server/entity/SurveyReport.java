package com.housepro.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 实勘报告 */
@Data
@TableName("survey_report")
public class SurveyReport {
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 1 出售 2 出租 */
    private Integer houseType;
    private Long houseId;
    private Long agentId;
    private String content;
    /** 实拍图 URL，逗号分隔 */
    private String images;
    /** 0 待审 1 通过 2 驳回 */
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
