package com.movieticketing.service;

import com.movieticketing.domain.*;
import com.movieticketing.dto.ReservationRequest;
import com.movieticketing.dto.ReservationResponse;
import com.movieticketing.dto.SeatDto;
import com.movieticketing.event.ReservationConfirmedEvent;
import com.movieticketing.event.ReservationCreatedEvent;
import com.movieticketing.exception.SeatReservationException;
import com.movieticketing.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private ShowtimeRepository showtimeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired(required = false)
    private MessagePublisherService messagePublisher;

    @Autowired
    private PaymentService paymentService;

    @Transactional
    @CacheEvict(value = "availableSeats", key = "#request.showtimeId")
    public ReservationResponse reserveSeats(ReservationRequest request, Long userId) {
        // Assume user exists, in real app validate auth
        User user = userRepository.findById(userId).orElseThrow(() -> new SeatReservationException("User not found", "USER_NOT_FOUND"));
        Showtime showtime = showtimeRepository.findById(request.getShowtimeId()).orElseThrow(() -> new SeatReservationException("Showtime not found", "SHOWTIME_NOT_FOUND"));

        List<Seat> seats = seatRepository.findAllById(request.getSeatIds());
        if (seats.size() != request.getSeatIds().size()) {
            throw new SeatReservationException("Some seats not found", "SEAT_NOT_FOUND");
        }

        // Check availability with optimistic locking
        List<ReservationStatus> takenStatuses = List.of(ReservationStatus.RESERVED, ReservationStatus.CONFIRMED);
        for (Long seatId : request.getSeatIds()) {
            if (reservationRepository.existsByShowtimeIdAndSeatIdAndStatusIn(request.getShowtimeId(), seatId, takenStatuses)) {
                throw new SeatReservationException("Seat already reserved", "SEAT_CONFLICT");
            }
        }

        // Create reservations
        List<Reservation> reservations = seats.stream().map(seat -> {
            Reservation reservation = new Reservation();
            reservation.setUser(user);
            reservation.setShowtime(showtime);
            reservation.setSeat(seat);
            reservation.setStatus(ReservationStatus.RESERVED);
            reservation.setCreatedAt(LocalDateTime.now());
            return reservation;
        }).collect(Collectors.toList());

        reservationRepository.saveAll(reservations);

        // Publish event
        if (messagePublisher != null) {
            ReservationCreatedEvent event = new ReservationCreatedEvent(
                reservations.get(0).getId(),
                userId,
                request.getShowtimeId(),
                request.getSeatIds()
            );
            messagePublisher.publishReservationCreated(event);
        }

        return new ReservationResponse(
            reservations.get(0).getId(), // Assuming single reservation for simplicity, adjust for multiple
            request.getShowtimeId(),
            request.getSeatIds(),
            "RESERVED",
            LocalDateTime.now().plusMinutes(10)
        );
    }

    @Transactional
    @CacheEvict(value = "availableSeats", key = "#result.showtimeId")
    public ReservationResponse confirmReservation(Long reservationId, String paymentMethodId) {
        Reservation reservation = reservationRepository.findById(reservationId).orElseThrow(() -> new SeatReservationException("Reservation not found", "RESERVATION_NOT_FOUND"));
        if (!reservation.getStatus().equals(ReservationStatus.RESERVED)) {
            throw new SeatReservationException("Cannot confirm reservation", "INVALID_STATUS");
        }

        // Assume fixed price per seat, e.g., $15 = 1500 cents
        Long amount = 1500L; // Placeholder, calculate based on seats/showtime
        com.stripe.model.PaymentIntent paymentIntent = paymentService.createPaymentIntent(amount, "usd");

        // Confirm payment
        paymentIntent = paymentService.confirmPaymentIntent(paymentIntent.getId());

        if ("succeeded".equals(paymentIntent.getStatus())) {
            reservation.setStatus(ReservationStatus.CONFIRMED);
            reservationRepository.save(reservation);

            // Publish event
            if (messagePublisher != null) {
                ReservationConfirmedEvent event = new ReservationConfirmedEvent(reservationId, reservation.getUser().getId());
                messagePublisher.publishReservationConfirmed(event);
            }

            return new ReservationResponse(reservationId, reservation.getShowtime().getId(), List.of(reservation.getSeat().getId()), "CONFIRMED", null);
        } else {
            throw new SeatReservationException("Payment failed", "PAYMENT_FAILED");
        }
    }

    @Transactional
    @CacheEvict(value = "availableSeats", key = "#reservation.showtime.id")
    public void cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId).orElseThrow(() -> new SeatReservationException("Reservation not found", "RESERVATION_NOT_FOUND"));
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }

    @Cacheable(value = "availableSeats", key = "#showtimeId")
    public List<SeatDto> getAvailableSeats(Long showtimeId) {
        try {
            System.out.println("Service: Getting seats for showtime: " + showtimeId);
            Showtime showtime = showtimeRepository.findById(showtimeId).orElseThrow(() -> new SeatReservationException("Showtime not found", "SHOWTIME_NOT_FOUND"));
            System.out.println("Showtime found: " + showtime.getId() + ", theater: " + showtime.getTheater().getId());
            List<Seat> availableSeats = reservationRepository.findAvailableSeatsByShowtimeAndTheater(showtimeId, showtime.getTheater().getId());
            System.out.println("Available seats count: " + availableSeats.size());
            List<SeatDto> result = availableSeats.stream().map(seat -> new SeatDto(seat.getId(), seat.getRowLabel(), seat.getSeatNumber(), "front")).collect(Collectors.toList());
            System.out.println("Mapped to DTOs: " + result.size());
            return result;
        } catch (Exception e) {
            System.out.println("Exception in getAvailableSeats: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
}