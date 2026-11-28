package com.driveease.user.controller;

import com.driveease.user.dto.AuthResponse;
import com.driveease.user.dto.SigninRequest;
import com.driveease.user.dto.SignupRequest;
import com.driveease.user.dto.SignupResponse;
import com.driveease.user.dto.CreateDriverRequest;
import com.driveease.user.dto.DriverResponse;
import com.driveease.user.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/ms1")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/signup")
    public ResponseEntity<SignupResponse> signup(
            @Valid @RequestBody SignupRequest request) {

        return ResponseEntity.status(201).body(userService.signup(request));
    }

    @PostMapping("/signin")
    public ResponseEntity<AuthResponse> signin(
            @Valid @RequestBody SigninRequest request) {

        AuthResponse response = userService.signin(request);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<?> profile(Authentication authentication, jakarta.servlet.http.HttpServletRequest request) {

        Map<String, Object> response = new HashMap<>();

        response.put("message", "User service is working");
        response.put("authenticated", authentication != null);

        if (authentication != null) {
            response.put("username", authentication.getName());
            response.put("userId", request.getAttribute("userId"));
            response.put("role", authentication.getAuthorities().stream()
                    .map(authority -> authority.getAuthority().replaceFirst("^ROLE_", ""))
                    .findFirst().orElse(null));
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/drivers/{id}")
    public ResponseEntity<Map<String, Object>> getDriver(@PathVariable Long id) {
        var driver = userService.getDriverById(id);
        return ResponseEntity.ok(Map.of("driverId", driver.getId(), "driverName", driver.getUsername(), "role", driver.getRole()));
    }

    @GetMapping("/drivers")
    public ResponseEntity<java.util.List<DriverResponse>> getDrivers() {
        return ResponseEntity.ok(userService.getDrivers());
    }

    @PostMapping("/drivers")
    public ResponseEntity<DriverResponse> createDriver(@Valid @RequestBody CreateDriverRequest request) {
        return ResponseEntity.status(201).body(userService.createDriver(request));
    }
}
