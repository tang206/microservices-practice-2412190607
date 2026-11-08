package com.zjgsu.tfy.appointmentservice.service.impl;

import com.zjgsu.tfy.appointmentservice.entity.Appointment;
import com.zjgsu.tfy.appointmentservice.mapper.AppointmentMapper;
import com.zjgsu.tfy.appointmentservice.service.AppointmentService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    @Resource
    private AppointmentMapper appointmentMapper;

    @Override
    public int addAppointment(Appointment appointment) {
        return appointmentMapper.insert(appointment);
    }
}