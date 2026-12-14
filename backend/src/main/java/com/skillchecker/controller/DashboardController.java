package com.skillchecker.controller;

import com.skillchecker.dto.assessment.DashboardStatsDto;
import com.skillchecker.service.DashboardService;
import com.skillchecker.service.RecruiterService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final RecruiterService recruiterService;

    public DashboardController(DashboardService dashboardService, RecruiterService recruiterService) {
        this.dashboardService = dashboardService;
        this.recruiterService = recruiterService;
    }

    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsDto> stats() {
        return ResponseEntity.ok(dashboardService.getStats(recruiterService.getCurrentRecruiter()));
    }
}
