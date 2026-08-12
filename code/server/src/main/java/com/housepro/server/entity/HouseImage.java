package com.housepro.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 房源图片 */
@Data
@TableName("house_image")
public class HouseImage {
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 1 出售 2 出租 */
    private Integer houseType;
    private Long houseId;
    private String url;
    /** 1 室内 2 户型图 3 小区图 */
    private Integer imgType;
    private Integer sort;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
