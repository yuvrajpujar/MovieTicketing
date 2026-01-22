package com.movieticketing.event;

public class ReservationCreatedEvent {
    private Long reservationId;
    private Long userId;
    private Long showtimeId;
    private java.util.List<Long> seatIds;

    public ReservationCreatedEvent() {}

    public ReservationCreatedEvent(Long reservationId, Long userId, Long showtimeId, java.util.List<Long> seatIds) {
        this.reservationId = reservationId;
        this.userId = userId;
        this.showtimeId = showtimeId;
        this.seatIds = seatIds;
    }

    // Getters and setters
    public Long getReservationId() { return reservationId; }
    public void setReservationId(Long reservationId) { this.reservationId = reservationId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getShowtimeId() { return showtimeId; }
    public void setShowtimeId(Long showtimeId) { this.showtimeId = showtimeId; }
    public java.util.List<Long> getSeatIds() { return seatIds; }
    public void setSeatIds(java.util.List<Long> seatIds) { this.seatIds = seatIds; }
}