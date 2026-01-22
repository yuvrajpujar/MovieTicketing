package com.movieticketing.controller;

import com.movieticketing.domain.User;
import com.movieticketing.dto.ReservationRequest;
import com.movieticketing.dto.ReservationResponse;
import com.movieticketing.dto.SeatDto;
import com.movieticketing.repository.UserRepository;
import com.movieticketing.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/showtimes/{showtimeId}/seats")
    public ResponseEntity<List<SeatDto>> getAvailableSeats(@PathVariable Long showtimeId) {
        System.out.println("Controller: Getting seats for showtime: " + showtimeId);
        List<SeatDto> seats = reservationService.getAvailableSeats(showtimeId);
        return ResponseEntity.ok(seats);
    }

    @PostMapping("/reservations")
    public ResponseEntity<ReservationResponse> reserveSeats(@Valid @RequestBody ReservationRequest request) {
        Long userId = getCurrentUserId(); // From security context
        ReservationResponse response = reservationService.reserveSeats(request, userId);
        return ResponseEntity.status(201).body(response);
    }

    @PutMapping("/reservations/{reservationId}/confirm")
    public ResponseEntity<ReservationResponse> confirmReservation(@PathVariable Long reservationId, @RequestParam String paymentMethodId) {
        ReservationResponse response = reservationService.confirmReservation(reservationId, paymentMethodId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/reservations/{reservationId}")
    public ResponseEntity<Void> cancelReservation(@PathVariable Long reservationId) {
        // Check ownership
        reservationService.cancelReservation(reservationId);
        return ResponseEntity.noContent().build();
    }

    private Long getCurrentUserId() {
        // Implement from SecurityContext
        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof org.springframework.security.core.userdetails.User userDetails) {
            // Username is email, find user
            User user = userRepository.findByEmail(userDetails.getUsername());
            if (user != null) {
                return user.getId();
            }
        }
        return 1L; // Placeholder
    }
}