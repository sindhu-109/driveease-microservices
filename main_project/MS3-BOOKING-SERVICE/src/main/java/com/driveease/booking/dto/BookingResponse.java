package com.driveease.booking.dto;

import com.driveease.booking.entity.Booking;

import java.time.LocalDate;
import java.math.BigDecimal;

public class BookingResponse {

    private Long bookingId;
    private Long userId;
    private Long vehicleId;
    private Long assignedDriverId;
    private String assignedDriverName;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private String source;
    private String destination;
    private Integer passengerCount;
    private BigDecimal totalTripCost;
    private VehicleResponse vehicle;

    public BookingResponse() {
    }

    public BookingResponse(Booking booking) {

        this.bookingId = booking.getBookingId();
        this.userId = booking.getUserId();
        this.vehicleId = booking.getVehicleId();
        this.assignedDriverId = booking.getAssignedDriverId();
        this.assignedDriverName = booking.getAssignedDriverName();
        this.startDate = booking.getStartDate();
        this.endDate = booking.getEndDate();
        this.status = booking.getStatus();
        this.source = booking.getSource(); this.destination = booking.getDestination();
        this.passengerCount = booking.getPassengerCount(); this.totalTripCost = booking.getTotalTripCost();
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }
    public Long getAssignedDriverId() { return assignedDriverId; }
    public void setAssignedDriverId(Long assignedDriverId) { this.assignedDriverId = assignedDriverId; }
    public String getAssignedDriverName() { return assignedDriverName; }
    public void setAssignedDriverName(String assignedDriverName) { this.assignedDriverName = assignedDriverName; }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public Integer getPassengerCount() { return passengerCount; }
    public void setPassengerCount(Integer passengerCount) { this.passengerCount = passengerCount; }
    public BigDecimal getTotalTripCost() { return totalTripCost; }
    public void setTotalTripCost(BigDecimal totalTripCost) { this.totalTripCost = totalTripCost; }
    public VehicleResponse getVehicle() { return vehicle; }
    public void setVehicle(VehicleResponse vehicle) { this.vehicle = vehicle; }
}
