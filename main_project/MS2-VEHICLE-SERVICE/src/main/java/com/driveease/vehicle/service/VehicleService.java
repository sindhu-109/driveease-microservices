package com.driveease.vehicle.service;

import com.driveease.vehicle.dto.VehicleRequest;
import com.driveease.vehicle.dto.VehicleResponse;
import com.driveease.vehicle.entity.Vehicle;
import com.driveease.vehicle.repository.VehicleRepository;
import com.driveease.vehicle.client.DriverClient;
import feign.FeignException;

import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.http.HttpStatus;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final DriverClient driverClient;

    public VehicleService(VehicleRepository vehicleRepository, DriverClient driverClient) {
        this.vehicleRepository = vehicleRepository;
        this.driverClient = driverClient;
    }

    public VehicleResponse createVehicle(VehicleRequest request) {

        Vehicle vehicle = new Vehicle();

        vehicle.setType(request.getType());
        vehicle.setModel(request.getModel());
        vehicle.setRegistrationNumber(request.getRegistrationNumber());
        vehicle.setRentalPrice(request.getRentalPrice());
        if (request.getPassengerCapacity() != null) vehicle.setPassengerCapacity(request.getPassengerCapacity());
        vehicle.setAvailabilityStatus("AVAILABLE");

        Vehicle savedVehicle = vehicleRepository.save(vehicle);

        return new VehicleResponse(savedVehicle);
    }

    public List<VehicleResponse> getAllVehicles() {

        return vehicleRepository.findAll()
                .stream()
                .map(VehicleResponse::new)
                .toList();
    }

    public VehicleResponse getVehicleById(Long id) {

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() ->
                        new VehicleException(HttpStatus.NOT_FOUND, "Vehicle not found"));

        return new VehicleResponse(vehicle);
    }

    public VehicleResponse updateVehicle(
            Long id,
            VehicleRequest request) {

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() ->
                        new VehicleException(HttpStatus.NOT_FOUND, "Vehicle not found"));

        vehicle.setType(request.getType());
        vehicle.setModel(request.getModel());
        vehicle.setRegistrationNumber(request.getRegistrationNumber());
        vehicle.setRentalPrice(request.getRentalPrice());
        if (request.getPassengerCapacity() != null) vehicle.setPassengerCapacity(request.getPassengerCapacity());

        Vehicle updatedVehicle = vehicleRepository.save(vehicle);

        return new VehicleResponse(updatedVehicle);
    }

    public void deleteVehicle(Long id) {

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() ->
                        new VehicleException(HttpStatus.NOT_FOUND, "Vehicle not found"));

        vehicleRepository.delete(vehicle);
    }

    public List<VehicleResponse> getAvailableVehicles() {

        return vehicleRepository
                .findByAvailabilityStatus("AVAILABLE")
                .stream()
                .map(VehicleResponse::new)
                .toList();
    }

    public VehicleResponse updateStatus(Long id, String status, boolean serviceCaller) {

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new VehicleException(HttpStatus.NOT_FOUND, "Vehicle not found"));

        String normalizedStatus = status == null ? "" : status.toUpperCase();

        if (!normalizedStatus.equals("AVAILABLE")
                && !normalizedStatus.equals("RESERVED")
                && !normalizedStatus.equals("RENTED")
                && !normalizedStatus.equals("MAINTENANCE")) {

            throw new VehicleException(HttpStatus.BAD_REQUEST,
                    "Invalid vehicle status. Use AVAILABLE, RESERVED, RENTED or MAINTENANCE"
            );
        }

        if (serviceCaller) {
            String current = vehicle.getAvailabilityStatus();
            boolean allowed = ("AVAILABLE".equals(current) && "RESERVED".equals(normalizedStatus))
                    || ("RESERVED".equals(current) && ("RENTED".equals(normalizedStatus) || "AVAILABLE".equals(normalizedStatus)))
                    || ("RENTED".equals(current) && "AVAILABLE".equals(normalizedStatus));
            if (!allowed) throw new VehicleException(HttpStatus.CONFLICT, "Invalid vehicle status transition");
        }

        vehicle.setAvailabilityStatus(normalizedStatus);

        Vehicle updatedVehicle = vehicleRepository.save(vehicle);

        return new VehicleResponse(updatedVehicle);
    }

    public VehicleResponse assignDriver(Long vehicleId, Long driverId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId).orElseThrow(() ->
                new VehicleException(HttpStatus.NOT_FOUND, "Vehicle not found"));
        if (!"AVAILABLE".equalsIgnoreCase(vehicle.getAvailabilityStatus()))
            throw new VehicleException(HttpStatus.CONFLICT, "Driver can only be assigned to an available vehicle");
        if (driverId == null || driverId <= 0)
            throw new VehicleException(HttpStatus.BAD_REQUEST, "Valid driver ID is required");
        try {
            var driver = driverClient.getDriver(driverId);
            vehicle.setAssignedDriverId(driver.getDriverId()); vehicle.setAssignedDriverName(driver.getDriverName());
        } catch (FeignException.NotFound e) {
            throw new VehicleException(HttpStatus.BAD_REQUEST, "Driver account not found or account is not a DRIVER");
        } catch (FeignException e) {
            throw new VehicleException(HttpStatus.SERVICE_UNAVAILABLE, "User Service is unavailable");
        }
        return new VehicleResponse(vehicleRepository.save(vehicle));
    }

    public List<VehicleResponse> getAssignedVehicles(Long driverId) {
        return vehicleRepository.findByAssignedDriverIdOrderByVehicleIdAsc(driverId)
                .stream().map(VehicleResponse::new).toList();
    }
}
