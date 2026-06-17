package com.vet.pet.infrastructure.adapters.input.rest;

import com.vet.pet.application.dto.DashboardStats;
import com.vet.pet.application.usecases.GetDashboardStatsUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {
    private final GetDashboardStatsUseCase getDashboardStatsUseCase;

    public DashboardController(GetDashboardStatsUseCase getDashboardStatsUseCase) {
        this.getDashboardStatsUseCase = getDashboardStatsUseCase;
    }

    @GetMapping("/stats")
    public ResponseEntity<DashboardStats> getStats() {
        return ResponseEntity.ok(getDashboardStatsUseCase.execute());
    }
}
