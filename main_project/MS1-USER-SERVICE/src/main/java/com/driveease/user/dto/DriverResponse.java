package com.driveease.user.dto;

import com.driveease.user.entity.User;

public record DriverResponse(Long driverId, String username, String role) {
    public DriverResponse(User user) {
        this(user.getId(), user.getUsername(), user.getRole());
    }
}
