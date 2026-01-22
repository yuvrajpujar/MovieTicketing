package com.movieticketing.event;

public class ReservationConfirmedEvent {
    private Long reservationId;
    private Long userId;

    public ReservationConfirmedEvent() {}

    public ReservationConfirmedEvent(Long reservationId, Long userId) {
        this.reservationId = reservationId;
        this.userId = userId;
    }

    // Getters and setters
    public Long getReservationId() { return reservationId; }
    public void setReservationId(Long reservationId) { this.reservationId = reservationId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
}