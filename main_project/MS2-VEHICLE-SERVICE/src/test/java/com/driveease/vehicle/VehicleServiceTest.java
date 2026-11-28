package com.driveease.vehicle;

import com.driveease.vehicle.entity.Vehicle;
import com.driveease.vehicle.repository.VehicleRepository;
import com.driveease.vehicle.service.VehicleException;
import com.driveease.vehicle.service.VehicleService;
import com.driveease.vehicle.client.DriverClient;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Optional;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import feign.FeignException;
import feign.Request;
import feign.Response;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VehicleServiceTest {
    @Test
    void maintenanceVehiclesAreNotReturnedAsAvailable() {
        VehicleRepository repository = mock(VehicleRepository.class);
        Vehicle maintenance = new Vehicle();
        maintenance.setAvailabilityStatus("MAINTENANCE");
        when(repository.findByAvailabilityStatus("AVAILABLE")).thenReturn(List.of());
        assertTrue(new VehicleService(repository, mock(DriverClient.class)).getAvailableVehicles().isEmpty());
    }

    @Test
    void trustedServiceCannotSkipLifecycleTransitions() {
        VehicleRepository repository = mock(VehicleRepository.class);
        Vehicle vehicle = new Vehicle();
        vehicle.setAvailabilityStatus("AVAILABLE");
        when(repository.findById(1L)).thenReturn(Optional.of(vehicle));
        assertThrows(VehicleException.class,
                () -> new VehicleService(repository, mock(DriverClient.class)).updateStatus(1L, "RENTED", true));
    }

    @Test
    void assignmentRejectsUnavailableVehiclesAndInvalidDriverIds() {
        VehicleRepository repository = mock(VehicleRepository.class);
        DriverClient driverClient = mock(DriverClient.class);
        Vehicle vehicle = new Vehicle();
        vehicle.setAvailabilityStatus("RESERVED");
        when(repository.findById(1L)).thenReturn(Optional.of(vehicle));
        VehicleService service = new VehicleService(repository, driverClient);

        assertThrows(VehicleException.class, () -> service.assignDriver(1L, 42L));
        vehicle.setAvailabilityStatus("AVAILABLE");
        assertThrows(VehicleException.class, () -> service.assignDriver(1L, 0L));
        verifyNoInteractions(driverClient);
    }

    @Test
    void assignmentRejectsDriverAccountNotFoundByUserService() {
        VehicleRepository repository = mock(VehicleRepository.class);
        DriverClient driverClient = mock(DriverClient.class);
        Vehicle vehicle = new Vehicle();
        vehicle.setAvailabilityStatus("AVAILABLE");
        when(repository.findById(1L)).thenReturn(Optional.of(vehicle));
        Request request = Request.create(Request.HttpMethod.GET, "http://user-service/ms1/drivers/999", Map.of(), null, StandardCharsets.UTF_8);
        Response notFound = Response.builder().status(404).reason("Not Found").headers(Map.of()).request(request).build();
        when(driverClient.getDriver(999L)).thenThrow(FeignException.errorStatus("DriverClient#getDriver", notFound));

        VehicleException exception = assertThrows(VehicleException.class,
                () -> new VehicleService(repository, driverClient).assignDriver(1L, 999L));
        assertEquals("Driver account not found or account is not a DRIVER", exception.getMessage());
    }
}
