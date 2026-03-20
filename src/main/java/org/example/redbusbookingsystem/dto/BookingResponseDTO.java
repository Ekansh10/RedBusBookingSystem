package org.example.redbusbookingsystem.dto;

import java.sql.Date;

public class BookingResponseDTO {
    private Long bookingId;
    private Date date;
    private String busName;
    private String busNo;
    private String source;
    private String destination;
    private Double fare;

    public BookingResponseDTO() {
    }

    public BookingResponseDTO(Long bookingId, Date date, String busName, String busNo, String source, String destination, Double fare) {
        this.bookingId = bookingId;
        this.date = date;
        this.busName = busName;
        this.busNo = busNo;
        this.source = source;
        this.destination = destination;
        this.fare = fare;
    }

    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }

    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }

    public String getBusName() { return busName; }
    public void setBusName(String busName) { this.busName = busName; }

    public String getBusNo() { return busNo; }
    public void setBusNo(String busNo) { this.busNo = busNo; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public Double getFare() { return fare; }
    public void setFare(Double fare) { this.fare = fare; }
}