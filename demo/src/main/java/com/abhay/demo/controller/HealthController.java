package com.abhay.demo.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(
        name = "Health APIs",
        description = "Application health check"
)
public class HealthController {

    @GetMapping("/health")
    public String health() {
        return "OK";
    }
}
