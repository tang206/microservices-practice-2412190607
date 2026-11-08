package com.zjgsu.tfy.appointmentservice.controller;

import com.zjgsu.tfy.appointmentservice.entity.Appointment;
import com.zjgsu.tfy.appointmentservice.service.AppointmentService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;

@RestController
@RequestMapping("/appointment")
public class AppointmentController {

    @Resource
    private AppointmentService appointmentService;

    @PostMapping("/add")
    public String add(@RequestBody Appointment appointment){
        int res = appointmentService.addAppointment(appointment);
        return res > 0 ? "success" : "fail";
    }
}