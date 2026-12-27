package com.zjgsu.tfy.appointmentservice.mq;

import com.zjgsu.tfy.appointmentservice.config.RabbitConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@Component
public class AppointmentEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(AppointmentEventPublisher.class);

    @Resource
    private RabbitTemplate rabbitTemplate;

    public void publishCreated(Long appointmentId, Long userId, Long petId, String appointTime) {
        Map<String, Object> event = new HashMap<>();
        event.put("appointmentId", appointmentId);
        event.put("userId", userId);
        event.put("petId", petId);
        event.put("appointTime", appointTime);
        event.put("createdAt", System.currentTimeMillis());

        try {
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY, event);
            log.info("Published AppointmentCreatedEvent: {}", event);
        } catch (Exception e) {
            log.error("Failed to publish AppointmentCreatedEvent: {}", event, e);
        }
    }
}