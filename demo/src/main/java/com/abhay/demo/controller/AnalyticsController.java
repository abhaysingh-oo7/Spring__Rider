package com.abhay.demo.controller;

import com.abhay.demo.service.AnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.bson.Document;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;


import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@SecurityRequirement(name = "Authorization")

public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    // GET /api/analytics/driver/{driverUsername}/earnings
    @GetMapping("/driver/{driverUsername}/earnings")
    public ResponseEntity<Double> getDriverEarnings(
            @PathVariable String driverUsername
    ) {
        Double total = analyticsService.getTotalEarnings(driverUsername);
        return ResponseEntity.ok(total);
    }
    @GetMapping("/rides-per-day")
    public ResponseEntity<List<Document>> ridesPerDay() {
        return ResponseEntity.ok(analyticsService.ridesPerDay());
    }

    @GetMapping("/driver/{driverUsername}/summary")
    public ResponseEntity<Document> driverSummary(
            @PathVariable String driverUsername
    ) {
        return ResponseEntity.ok(
                analyticsService.driverSummary(driverUsername)
        );
    }
    @GetMapping("/user/{username}/spending")
    public ResponseEntity<Document> userSpending(
            @PathVariable String username
    ) {
        return ResponseEntity.ok(
                analyticsService.userSpending(username)
        );
    }


    @GetMapping("/status-summary")
    public ResponseEntity<List<Document>> statusSummary() {
        return ResponseEntity.ok(analyticsService.statusSummary());
    }



}
