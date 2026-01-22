package com.movieticketing.exception;

public class SeatReservationException extends RuntimeException {
    private final String errorCode;

    public SeatReservationException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}