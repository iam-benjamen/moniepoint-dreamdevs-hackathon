package com.moniepoint.analytics.controller;

import com.moniepoint.analytics.service.AnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/analytics")
public class AnalyticsController {
    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/top-merchant")
    public ResponseEntity<?> getTopMerchant() {
        return ResponseEntity.ok(analyticsService.getTopMerchant());
    }

    @GetMapping("/monthly-active-merchants")
    public ResponseEntity<?> getMonthlyActiveMerchants() {
        return ResponseEntity.ok(analyticsService.getMonthlyActiveMerchants());
    }

    @GetMapping("/product-adoption")
    public ResponseEntity<?> getProductAdoption() {
        return ResponseEntity.ok(analyticsService.getProductAdoption());
    }

    @GetMapping("/kyc-funnel")
    public ResponseEntity<?> getKycFunnel() {
        return ResponseEntity.ok(analyticsService.getKycFunnel());
    }

    @GetMapping("/failure-rates")
    public ResponseEntity<?> getFailureRates() {
        return ResponseEntity.ok(analyticsService.getFailureRates());
    }
}
