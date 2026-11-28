package com.driveease.vehicle.dto;

import com.driveease.vehicle.entity.Vehicle;

import java.math.BigDecimal;

public class VehicleResponse {

    private Long vehicleId;
    private String type;
    private String model;
    private String registrationNumber;
    private String availabilityStatus;
    private BigDecimal rentalPrice;
    private Integer passengerCapacity;
    private Long assignedDriverId;
    private String assignedDriverName;

    public VehicleResponse() {
    }

    public VehicleResponse(Vehicle vehicle) {

        this.vehicleId = vehicle.getVehicleId();
        this.type = vehicle.getType();
        this.model = vehicle.getModel();
        this.registrationNumber = vehicle.getRegistrationNumber();
        this.availabilityStatus = vehicle.getAvailabilityStatus();
        this.rentalPrice = vehicle.getRentalPrice();
        this.passengerCapacity = vehicle.getPassengerCapacity() == null ? 4 : vehicle.getPassengerCapacity(); this.assignedDriverId = vehicle.getAssignedDriverId();
        this.assignedDriverName = vehicle.getAssignedDriverName();
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }
    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }

    public String getAvailabilityStatus() {
        return availabilityStatus;
    }

    public void setAvailabilityStatus(String availabilityStatus) {
        this.availabilityStatus = availabilityStatus;
    }

    public BigDecimal getRentalPrice() {
        return rentalPrice;
    }

    public void setRentalPrice(BigDecimal rentalPrice) {
        this.rentalPrice = rentalPrice;
    }
    public Integer getPassengerCapacity() { return passengerCapacity; }
    public void setPassengerCapacity(Integer passengerCapacity) { this.passengerCapacity = passengerCapacity; }
    public Long getAssignedDriverId() { return assignedDriverId; }
    public void setAssignedDriverId(Long assignedDriverId) { this.assignedDriverId = assignedDriverId; }
    public String getAssignedDriverName() { return assignedDriverName; }
    public void setAssignedDriverName(String assignedDriverName) { this.assignedDriverName = assignedDriverName; }
}
