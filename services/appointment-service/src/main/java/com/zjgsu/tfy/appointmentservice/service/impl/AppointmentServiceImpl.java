package com.zjgsu.tfy.appointmentservice.service.impl;

import com.zjgsu.tfy.appointmentservice.entity.Appointment;
import com.zjgsu.tfy.appointmentservice.mapper.AppointmentMapper;
import com.zjgsu.tfy.appointmentservice.service.AppointmentService;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.util.List;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    @Resource
    private AppointmentMapper appointmentMapper;
    @Resource
    private DiscoveryClient discoveryClient;
    @Resource
    private RestTemplate restTemplate;

    @Override
    public int addAppointment(Appointment appointment) {
        ServiceInstance user = getInstance("user-service");
        String userUrl = "http://" + user.getHost() + ":" + user.getPort() + "/user/" + appointment.getUserId();
        restTemplate.getForObject(userUrl, String.class);

        ServiceInstance pet = getInstance("pet-service");
        String petUrl = "http://" + pet.getHost() + ":" + pet.getPort() + "/pet/" + appointment.getPetId();
        restTemplate.getForObject(petUrl, String.class);

        return appointmentMapper.insert(appointment);
    }

    private ServiceInstance getInstance(String serviceName) {
        List<ServiceInstance> instances = discoveryClient.getInstances(serviceName);
        if (instances == null || instances.isEmpty()) {
            throw new RuntimeException(serviceName + " 无可用实例");
        }
        return instances.get(0);
    }
}