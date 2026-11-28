package com.driveease.booking.controller;

import com.driveease.booking.dto.BookingRequest;
import com.driveease.booking.dto.BookingResponse;
import com.driveease.booking.service.BookingService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.List;

@RestController
@RequestMapping("/ms3/bookings")
@SecurityRequirement(name = "bearerAuth")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody BookingRequest request,
                                                        HttpServletRequest httpRequest) {
        Long userId = getUserId(httpRequest);
        BookingResponse response = bookingService.createBooking(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<BookingResponse>> getAllBookings() {
        return ResponseEntity.ok(bookingService.getAllBookings());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> getBookingById(@PathVariable Long id, HttpServletRequest request, Authentication authentication) {
        return ResponseEntity.ok(bookingService.getBookingById(id, getUserId(request), isAdmin(authentication)));
    }

    @GetMapping("/user")
    public ResponseEntity<List<BookingResponse>> getMyBookings(HttpServletRequest httpRequest) {
        Long userId = getUserId(httpRequest);
        return ResponseEntity.ok(bookingService.getBookingsByUser(userId));
    }

    @GetMapping("/driver/assigned")
    public ResponseEntity<List<BookingResponse>> getAssignedTrips(HttpServletRequest request) {
        return ResponseEntity.ok(bookingService.getBookingsByDriver(getUserId(request)));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(@PathVariable Long id, HttpServletRequest httpRequest) {
        Long userId = getUserId(httpRequest);
        return ResponseEntity.ok(bookingService.cancelBooking(id, userId, isAdmin(httpRequest)));
    }

    @PutMapping("/{id}/start")
    public ResponseEntity<BookingResponse> startBooking(@PathVariable Long id, HttpServletRequest httpRequest) {
        Long userId = getUserId(httpRequest);
        return ResponseEntity.ok(bookingService.startBooking(id, userId, isAdmin(httpRequest), isDriver(httpRequest)));
    }

    @PutMapping("/{id}/return")
    public ResponseEntity<BookingResponse> returnVehicle(@PathVariable Long id, HttpServletRequest httpRequest) {
        Long userId = getUserId(httpRequest);
        return ResponseEntity.ok(bookingService.returnVehicle(id, userId, isAdmin(httpRequest), isDriver(httpRequest)));
    }

    private Long getUserId(HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        if (userId == null) {
            throw new RuntimeException("User information not found in JWT");
        }
        return (Long) userId;
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private boolean isAdmin(HttpServletRequest request) {
        return "ADMIN".equals(request.getAttribute("role"));
    }

    private boolean isDriver(HttpServletRequest request) {
        return "DRIVER".equals(request.getAttribute("role"));
    }
}
