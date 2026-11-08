package com.zjgsu.tfy.appointmentservice.mapper;

import com.zjgsu.tfy.appointmentservice.entity.Appointment;
import org.apache.ibatis.annotations.Insert;

public interface AppointmentMapper {

    @Insert("insert into t_appointment(pet_id,user_id,appoint_time) values(#{petId},#{userId},#{appointTime})")
    int insert(Appointment appointment);
}