package com.zjgsu.tfy.userservice.mq;

import com.zjgsu.tfy.userservice.config.RabbitConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class AppointmentCreatedListener {

    private static final Logger log = LoggerFactory.getLogger(AppointmentCreatedListener.class);

    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void onAppointmentCreated(Map<String, Object> event) {
        try {
            log.info("[异步通知] 收到预约创建事件: {}", event);
            // 这里可以写通知逻辑，比如记录到 user_notification 表、打印日志
        } catch (Exception e) {
            log.error("处理预约创建事件失败: {}", event, e);
        }
    }
}