package com.housepro.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.housepro.server.dto.vo.MapPointVO;
import com.housepro.server.entity.HouseRent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface HouseRentMapper extends BaseMapper<HouseRent> {

    /**
     * 地图找房点位：在租房源按商圈 GROUP BY 聚合，返回数量与均价（租金均值，元/月）。
     */
    @Select("<script>"
            + "SELECT c.bizcircle_id AS bizcircleId, b.name AS name,"
            + " AVG(c.lng) AS lng, AVG(c.lat) AS lat,"
            + " COUNT(h.id) AS count, AVG(h.rent_price) AS avgPrice"
            + " FROM house_rent h"
            + " JOIN community c ON h.community_id = c.id"
            + " JOIN bizcircle b ON c.bizcircle_id = b.id"
            + " WHERE h.status = 1"
            + " <if test='bizcircleId != null'> AND c.bizcircle_id = #{bizcircleId}</if>"
            + " GROUP BY c.bizcircle_id, b.name"
            + "</script>")
    List<MapPointVO> selectMapPoints(@Param("bizcircleId") Long bizcircleId);
}
