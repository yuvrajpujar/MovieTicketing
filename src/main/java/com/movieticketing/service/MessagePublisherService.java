package com.movieticketing.service;

import com.movieticketing.event.ReservationConfirmedEvent;
import com.movieticketing.event.ReservationCreatedEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("!local")
public class MessagePublisherService {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void publishReservationCreated(ReservationCreatedEvent event) {
        rabbitTemplate.convertAndSend("reservation-exchange", "reservation.created", event);
    }

    public void publishReservationConfirmed(ReservationConfirmedEvent event) {
        rabbitTemplate.convertAndSend("reservation-exchange", "reservation.confirmed", event);
    }
}