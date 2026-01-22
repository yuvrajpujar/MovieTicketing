package com.movieticketing.exception;

import java.time.Instant;

public class ErrorResponse {
    private String errorCode;
    private String message;
    private Instant timestamp;
    private String traceId;

    public static ErrorResponse of(String errorCode, String message) {
        ErrorResponse response = new ErrorResponse();
        response.errorCode = errorCode;
        response.message = message;
        response.timestamp = Instant.now();
        response.traceId = "trace-123"; // Placeholder, use MDC in real impl
        return response;
    }

    // Getters
    public String getErrorCode() { return errorCode; }
    public String getMessage() { return message; }
    public Instant getTimestamp() { return timestamp; }
    public String getTraceId() { return traceId; }
}