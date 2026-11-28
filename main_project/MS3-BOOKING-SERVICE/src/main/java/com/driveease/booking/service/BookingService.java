package com.driveease.booking.service;

import com.driveease.booking.client.VehicleClient;
import com.driveease.booking.dto.BookingRequest;
import com.driveease.booking.dto.BookingResponse;
import com.driveease.booking.dto.VehicleResponse;
import com.driveease.booking.entity.Booking;
import com.driveease.booking.repository.BookingRepository;
import feign.FeignException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import org.springframework.http.HttpStatus;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final VehicleClient vehicleClient;

    public BookingService(
            BookingRepository bookingRepository,
            VehicleClient vehicleClient) {
        this.bookingRepository = bookingRepository;
        this.vehicleClient = vehicleClient;
    }

    @Transactional
    public BookingResponse createBooking(Long userId, BookingRequest request) {
        if (request == null) {
            throw new BookingException(HttpStatus.BAD_REQUEST, "Booking request is required");
        }

        if (request.getStartDate() == null || request.getEndDate() == null || request.getVehicleId() == null
                || !request.getEndDate().isAfter(request.getStartDate())
                || !request.getStartDate().isAfter(LocalDate.now())) {
            throw new BookingException(HttpStatus.BAD_REQUEST, "Booking dates and vehicle are invalid");
        }

        bookingRepository.lockVehicle(request.getVehicleId());

        VehicleResponse vehicle;
        try {
            vehicle = vehicleClient.getVehicle(request.getVehicleId());
        } catch (FeignException.NotFound e) {
            throw new BookingException(HttpStatus.NOT_FOUND, "Vehicle not found");
        } catch (FeignException e) {
            throw new BookingException(HttpStatus.SERVICE_UNAVAILABLE, "Vehicle Service is unavailable");
        }

        if (!"AVAILABLE".equalsIgnoreCase(vehicle.getAvailabilityStatus())) {
            throw new BookingException(HttpStatus.CONFLICT, "Vehicle is currently not available");
        }
        if (request.getSource() == null || request.getSource().isBlank() || request.getDestination() == null
                || request.getDestination().isBlank() || request.getPassengerCount() == null
                || request.getPassengerCount() < 1)
            throw new BookingException(HttpStatus.BAD_REQUEST, "Source, destination and a positive passenger count are required");
        if (vehicle.getPassengerCapacity() != null && request.getPassengerCount() > vehicle.getPassengerCapacity())
            throw new BookingException(HttpStatus.BAD_REQUEST, "Passenger count exceeds vehicle capacity");

        List<Booking> overlappingBookings = bookingRepository.findOverlappingBookings(
                request.getVehicleId(),
                request.getStartDate(),
                request.getEndDate()
        );

        if (!overlappingBookings.isEmpty()) {
            throw new BookingException(HttpStatus.CONFLICT, "Vehicle is already booked for the selected dates");
        }

        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setVehicleId(request.getVehicleId());
        booking.setAssignedDriverId(vehicle.getAssignedDriverId());
        booking.setAssignedDriverName(vehicle.getAssignedDriverName());
        booking.setStartDate(request.getStartDate());
        booking.setEndDate(request.getEndDate());
        booking.setStatus("CONFIRMED");
        booking.setSource(request.getSource().trim()); booking.setDestination(request.getDestination().trim());
        booking.setPassengerCount(request.getPassengerCount());
        long days = ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate());
        booking.setTotalTripCost(vehicle.getRentalPrice().multiply(BigDecimal.valueOf(days)).setScale(2, java.math.RoundingMode.HALF_UP));

        try {
            vehicleClient.updateVehicleStatus(request.getVehicleId(), "RESERVED");
        } catch (FeignException e) {
            throw new BookingException(HttpStatus.SERVICE_UNAVAILABLE, "Unable to reserve vehicle");
        }

        Booking savedBooking;
        try {
            savedBooking = bookingRepository.save(booking);
        } catch (RuntimeException e) {
            compensateVehicleStatus(request.getVehicleId(), "AVAILABLE");
            throw e;
        }

        return response(savedBooking);
    }

    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll()
                .stream()
                .map(this::response)
                .toList();
    }

    public BookingResponse getBookingById(Long id, Long userId, boolean admin) {
        Booking booking = findAuthorized(id, userId, admin);
        return response(booking);
    }

    public List<BookingResponse> getBookingsByUser(Long userId) {
        return bookingRepository.findByUserId(userId)
                .stream()
                .map(this::response)
                .toList();
    }

    public List<BookingResponse> getBookingsByDriver(Long driverId) {
        return bookingRepository.findByAssignedDriverIdOrderByStartDateDesc(driverId)
                .stream().map(this::response).toList();
    }

    @Transactional
    public BookingResponse cancelBooking(Long id, Long userId, boolean admin) {
        Booking booking = findAuthorized(id, userId, admin);

        if ("COMPLETED".equals(booking.getStatus()) || "CANCELLED".equals(booking.getStatus())) {
            throw new BookingException(HttpStatus.CONFLICT, "Booking cannot be cancelled");
        }
        updateVehicle(booking, "AVAILABLE");
        booking.setStatus("CANCELLED");
        try {
            return response(bookingRepository.save(booking));
        } catch (RuntimeException e) {
            compensateVehicleStatus(booking.getVehicleId(), "RESERVED");
            throw e;
        }
    }

    @Transactional
    public BookingResponse startBooking(Long id, Long userId, boolean admin) {
        return startBooking(id, userId, admin, false);
    }

    @Transactional
    public BookingResponse startBooking(Long id, Long userId, boolean admin, boolean driver) {
        Booking booking = findAuthorized(id, userId, admin, driver);

        if (!"CONFIRMED".equals(booking.getStatus())) {
            throw new BookingException(HttpStatus.CONFLICT, "Only confirmed bookings can be started");
        }

        LocalDate today = LocalDate.now();
        if (today.isBefore(booking.getStartDate())) {
            throw new BookingException(HttpStatus.CONFLICT, "Rental start date has not arrived");
        }
        updateVehicle(booking, "RENTED");
        booking.setStatus("ACTIVE");
        try {
            return response(bookingRepository.save(booking));
        } catch (RuntimeException e) {
            compensateVehicleStatus(booking.getVehicleId(), "RESERVED");
            throw e;
        }
    }

    @Transactional
    public BookingResponse returnVehicle(Long id, Long userId, boolean admin) {
        return returnVehicle(id, userId, admin, false);
    }

    @Transactional
    public BookingResponse returnVehicle(Long id, Long userId, boolean admin, boolean driver) {
        Booking booking = findAuthorized(id, userId, admin, driver);

        if (!"ACTIVE".equals(booking.getStatus())) {
            throw new BookingException(HttpStatus.CONFLICT, "Only active bookings can be returned");
        }
        updateVehicle(booking, "AVAILABLE");
        booking.setStatus("COMPLETED");
        try {
            return response(bookingRepository.save(booking));
        } catch (RuntimeException e) {
            compensateVehicleStatus(booking.getVehicleId(), "RENTED");
            throw e;
        }
    }

    private Booking findAuthorized(Long id, Long userId, boolean admin) {
        return findAuthorized(id, userId, admin, false);
    }

    private Booking findAuthorized(Long id, Long userId, boolean admin, boolean driver) {
        Booking booking = bookingRepository.findById(id).orElseThrow(() ->
                new BookingException(HttpStatus.NOT_FOUND, "Booking not found"));
        boolean allowed = admin || (driver
                ? userId.equals(booking.getAssignedDriverId())
                : userId.equals(booking.getUserId()));
        if (!allowed) {
            throw new BookingException(HttpStatus.FORBIDDEN, "You are not allowed to access this booking");
        }
        return booking;
    }

    private void updateVehicle(Booking booking, String status) {
        try { vehicleClient.updateVehicleStatus(booking.getVehicleId(), status); }
        catch (FeignException e) {
            throw new BookingException(HttpStatus.SERVICE_UNAVAILABLE, "Vehicle Service could not update the vehicle");
        }
    }

    private void compensateVehicleStatus(Long vehicleId, String status) {
        try { vehicleClient.updateVehicleStatus(vehicleId, status); }
        catch (FeignException ignored) { /* downstream state is reconciled by retrying the booking action */ }
    }

    private BookingResponse response(Booking booking) {
        BookingResponse response = new BookingResponse(booking);
        try { response.setVehicle(vehicleClient.getVehicle(booking.getVehicleId())); }
        catch (FeignException ignored) { /* booking remains readable if vehicle service is temporarily unavailable */ }
        return response;
    }
}
