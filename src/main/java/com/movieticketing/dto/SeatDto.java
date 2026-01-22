package com.movieticketing.dto;

public class SeatDto {
    private Long id;
    private String rowLabel;
    private String seatNumber;
    private String location; // e.g., front, middle

    // Constructors, getters, setters
    public SeatDto() {}

    public SeatDto(Long id, String rowLabel, String seatNumber, String location) {
        this.id = id;
        this.rowLabel = rowLabel;
        this.seatNumber = seatNumber;
        this.location = location;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRowLabel() { return rowLabel; }
    public void setRowLabel(String rowLabel) { this.rowLabel = rowLabel; }
    public String getSeatNumber() { return seatNumber; }
    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
}