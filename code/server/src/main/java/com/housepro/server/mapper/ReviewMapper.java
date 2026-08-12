package com.housepro.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.housepro.server.entity.Review;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ReviewMapper extends BaseMapper<Review> {
}
