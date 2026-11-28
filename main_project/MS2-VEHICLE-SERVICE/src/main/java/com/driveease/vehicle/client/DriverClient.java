package com.driveease.vehicle.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "USER-SERVICE", configuration = DriverClientConfig.class)
public interface DriverClient {
    @GetMapping("/ms1/drivers/{id}")
    DriverResponse getDriver(@PathVariable("id") Long id);
}
