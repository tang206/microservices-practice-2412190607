package com.zjgsu.tfy.appointmentservice.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "pet.exchange";
    public static final String QUEUE = "pet.appointment.created.queue";
    public static final String ROUTING_KEY = "appointment.created";

    @Bean
    public TopicExchange petExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue appointmentCreatedQueue() {
        return QueueBuilder.durable(QUEUE).build();
    }

    @Bean
    public Binding appointmentCreatedBinding() {
        return BindingBuilder.bind(appointmentCreatedQueue())
                .to(petExchange())
                .with(ROUTING_KEY);
    }
}