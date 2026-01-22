package com.movieticketing.dto;

import java.time.LocalDateTime;
import java.util.List;

public class ReservationResponse {
    private Long reservationId;
    private Long showtimeId;
    private List<Long> seatIds;
    private String status;
    private LocalDateTime expiresAt;

    // Constructors, getters, setters
    public ReservationResponse() {}

    public ReservationResponse(Long reservationId, Long showtimeId, List<Long> seatIds, String status, LocalDateTime expiresAt) {
        this.reservationId = reservationId;
        this.showtimeId = showtimeId;
        this.seatIds = seatIds;
        this.status = status;
        this.expiresAt = expiresAt;
    }

    public Long getReservationId() { return reservationId; }
    public void setReservationId(Long reservationId) { this.reservationId = reservationId; }
    public Long getShowtimeId() { return showtimeId; }
    public void setShowtimeId(Long showtimeId) { this.showtimeId = showtimeId; }
    public List<Long> getSeatIds() { return seatIds; }
    public void setSeatIds(List<Long> seatIds) { this.seatIds = seatIds; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
}