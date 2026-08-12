package com.housepro.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.housepro.server.entity.Appointment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AppointmentMapper extends BaseMapper<Appointment> {
}
