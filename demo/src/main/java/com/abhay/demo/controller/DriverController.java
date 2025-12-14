package com.abhay.demo.controller;

import com.abhay.demo.model.Ride;
import com.abhay.demo.service.RideService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/driver")
@Tag(
        name = "Driver APIs",
        description = "Driver-specific ride and earnings APIs"
)
@SecurityRequirement(name = "Authorization")
public class DriverController {

    private final RideService rideService;

    public DriverController(RideService rideService) {
        this.rideService = rideService;
    }

    // DRIVER: view pending ride requests
    @GetMapping("/rides/requests")
    public ResponseEntity<List<Ride>> getPendingRides() {
        return ResponseEntity.ok(rideService.getPendingRidesForDriver());
    }

    // DRIVER: accept ride
    @PostMapping("/rides/{rideId}/accept")
    public ResponseEntity<Ride> acceptRide(@PathVariable String rideId) {
        return ResponseEntity.ok(rideService.acceptRide(rideId));
    }
}
