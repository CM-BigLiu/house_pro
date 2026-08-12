package com.housepro.server.dto.req;

import lombok.Data;

/** 实勘报告提交：{houseType, houseId, content, images} */
@Data
public class SurveyReq {
    /** 1 出售 2 出租 */
    private Integer houseType;
    private Long houseId;
    private String content;
    /** 实拍图 URL，逗号分隔 */
    private String images;
}
