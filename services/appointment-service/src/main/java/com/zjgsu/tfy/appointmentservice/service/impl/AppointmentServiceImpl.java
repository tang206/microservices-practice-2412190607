package com.zjgsu.tfy.appointmentservice.service.impl;

import com.zjgsu.tfy.appointmentservice.client.PetClient;
import com.zjgsu.tfy.appointmentservice.client.UserClient;
import com.zjgsu.tfy.appointmentservice.entity.Appointment;
import com.zjgsu.tfy.appointmentservice.mapper.AppointmentMapper;
import com.zjgsu.tfy.appointmentservice.mq.AppointmentEventPublisher;
import com.zjgsu.tfy.appointmentservice.service.AppointmentService;
import feign.FeignException;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    @Resource
    private AppointmentMapper appointmentMapper;

    @Resource
    private UserClient userClient;

    @Resource
    private PetClient petClient;

    @Resource
    private AppointmentEventPublisher eventPublisher;

    @Override
    public int addAppointment(Appointment appointment) {
        try {
            userClient.getUser(appointment.getUserId());
        } catch (FeignException.NotFound e) {
            throw new RuntimeException("用户不存在，userId=" + appointment.getUserId());
        } catch (Exception e) {
            throw new RuntimeException("user-service 调用失败: " + e.getMessage());
        }

        try {
            petClient.getPet(appointment.getPetId());
        } catch (FeignException.NotFound e) {
            throw new RuntimeException("宠物不存在，petId=" + appointment.getPetId());
        } catch (Exception e) {
            throw new RuntimeException("pet-service 调用失败: " + e.getMessage());
        }

        int rows = appointmentMapper.insert(appointment);

        if (rows > 0) {
            eventPublisher.publishCreated(
                    appointment.getId(),
                    appointment.getUserId(),
                    appointment.getPetId(),
                    String.valueOf(appointment.getAppointTime())
            );
        }

        return rows;
    }
}