package com.housepro.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.housepro.server.entity.Attendance;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AttendanceMapper extends BaseMapper<Attendance> {
}
