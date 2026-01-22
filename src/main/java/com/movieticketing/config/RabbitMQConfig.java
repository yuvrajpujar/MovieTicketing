package com.movieticketing.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("!local")
public class RabbitMQConfig {

    @Bean
    public Queue reservationQueue() {
        return new Queue("reservation-queue", true);
    }

    @Bean
    public TopicExchange reservationExchange() {
        return new TopicExchange("reservation-exchange");
    }

    @Bean
    public Binding reservationCreatedBinding(Queue reservationQueue, TopicExchange reservationExchange) {
        return BindingBuilder.bind(reservationQueue).to(reservationExchange).with("reservation.created");
    }

    @Bean
    public Binding reservationConfirmedBinding(Queue reservationQueue, TopicExchange reservationExchange) {
        return BindingBuilder.bind(reservationQueue).to(reservationExchange).with("reservation.confirmed");
    }
}