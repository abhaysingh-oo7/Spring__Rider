package com.abhay.demo.controller;

import com.abhay.demo.dto.CreateRideRequest;
import com.abhay.demo.model.Ride;
import com.abhay.demo.service.RideService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;


import java.util.List;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Date;


@RestController
@RequestMapping("/api/v1")
@SecurityRequirement(name = "Authorization")
public class RideController {

    private final RideService rideService;

    public RideController(RideService rideService) {
        this.rideService = rideService;
    }

    // USER: create ride
    @PostMapping("/rides")
    public ResponseEntity<Ride> createRide(@Valid @RequestBody CreateRideRequest request) {
        return ResponseEntity.ok(rideService.createRide(request));
    }

    // USER: get my rides
    @GetMapping("/user/rides")
    public ResponseEntity<List<Ride>> getMyRides() {
        return ResponseEntity.ok(rideService.getUserRides());
    }

    // USER / DRIVER: complete ride
    @PostMapping("/rides/{rideId}/complete")
    public ResponseEntity<Ride> completeRide(@PathVariable String rideId) {
        return ResponseEntity.ok(rideService.completeRide(rideId));
    }

    // SEARCH rides
    @GetMapping("/rides/search")
    public ResponseEntity<List<Ride>> searchRides(@RequestParam(required = false) String text) {
        List<Ride> results = rideService.searchRidesByPickupOrDrop(text);
        return ResponseEntity.ok(results);
    }
    @GetMapping("/rides/filter-distance")
    public ResponseEntity<List<Ride>> filterByDistance(
            @RequestParam double min,
            @RequestParam double max) {

        return ResponseEntity.ok(rideService.filterByDistance(min, max));
    }





    @GetMapping("/rides/filter-date-range")
    public ResponseEntity<List<Ride>> filterByDateRange(
            @RequestParam String start,
            @RequestParam String end) {

        // parse yyyy-MM-dd to Date (start of day to end of day)
        LocalDate startLd = LocalDate.parse(start);
        LocalDate endLd = LocalDate.parse(end);

        Date startDate = Date.from(startLd.atStartOfDay().toInstant(ZoneOffset.UTC));
        // end of day -> add 1 day and minus 1 second or use next day exclusive
        Date endDate = Date.from(endLd.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC));

        List<Ride> rides = rideService.filterByDateRange(startDate, endDate);
        return ResponseEntity.ok(rides);
    }


//                                     api 6



    @GetMapping("/rides/sort")
    public ResponseEntity<List<Ride>> sortRidesByFare(@RequestParam(defaultValue = "desc") String order) {
        return ResponseEntity.ok(rideService.sortRidesByFare(order));
    }


//                                     api 7

    @GetMapping("/rides/user/{userId}/status/{status}")
    public ResponseEntity<List<Ride>> getUserRidesByStatus(
            @PathVariable String userId,
            @PathVariable String status) {

        List<Ride> rides = rideService.getRidesForUserByStatus(userId, status);
        return ResponseEntity.ok(rides);
    }



    //                                      api 8

    @GetMapping("/driver/{driverId}/active-rides")
    public ResponseEntity<List<Ride>> getDriverActiveRides(@PathVariable String driverId) {
        List<Ride> rides = rideService.getDriverActiveRides(driverId);
        return ResponseEntity.ok(rides);
    }

//                                          api 9

    @GetMapping("/rides/filter-status")
    public ResponseEntity<List<Ride>> filterByStatusAndKeyword(
            @RequestParam String status,
            @RequestParam(required = false) String search) {

        List<Ride> results = rideService.filterByStatusAndKeyword(status, search);
        return ResponseEntity.ok(results);
    }


//                                          api 9 --- advanced-search
    @GetMapping("/rides/advanced-search")
    public ResponseEntity<List<Ride>> advancedSearch(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String order,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(
                rideService.advancedSearch(search, status, sort, order, page, size)
        );
    }



    @GetMapping("/rides/date/{date}")
    public ResponseEntity<List<Ride>> ridesByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(rideService.ridesByDate(date));
    }






}
