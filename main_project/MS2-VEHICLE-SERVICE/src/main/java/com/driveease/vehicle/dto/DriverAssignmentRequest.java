package com.driveease.vehicle.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class DriverAssignmentRequest {
    @NotNull(message = "Driver ID is required")
    @Positive(message = "Driver ID must be positive")
    private Long driverId;

    public Long getDriverId() { return driverId; }
    public void setDriverId(Long driverId) { this.driverId = driverId; }
}
