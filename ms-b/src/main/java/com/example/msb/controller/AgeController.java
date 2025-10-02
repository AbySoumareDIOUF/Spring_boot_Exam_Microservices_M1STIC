package com.example.msb.controller;

import com.example.msb.model.AgeCalculation;
import com.example.msb.service.AgeCalculationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/ages")
@RequiredArgsConstructor
@Tag(name = "Age Calculation", description = "APIs related to age calculation service")
public class AgeController {

    private final AgeCalculationService ageCalculationService;

    @Operation(summary = "Get calculated age by Person ID")
    @GetMapping("/{personId}")
    public ResponseEntity<AgeCalculation> getAge(@PathVariable String personId) {
        return ageCalculationService.getAgeByPersonId(personId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Service health check", description = "Check if the age calculation service is running")
    @GetMapping("/health")
    public String health() {
        log.info("Health check called");
        return "Age Calculation Service is running";
    }

    @Operation(summary = "Service info", description = "Get information about the age calculation service")
    @GetMapping("/info")
    public String info() {
        return "Age Calculation Service - MS-B - Listens to person creation events and calculates age";
    }
}