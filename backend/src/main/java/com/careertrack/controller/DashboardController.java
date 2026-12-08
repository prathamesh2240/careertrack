package com.careertrack.controller;

import com.careertrack.dto.common.ApiResponse;
import com.careertrack.dto.dashboard.DashboardStatsResponse;
import com.careertrack.dto.dashboard.MonthlyActivityResponse;
import com.careertrack.dto.dashboard.StatusDistributionResponse;
import com.careertrack.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Analytics and aggregated job-search metrics")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/stats")
    @Operation(summary = "Get overview dashboard metrics and recent activity")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getStats() {
        return ResponseEntity.ok(ApiResponse.ok(dashboardService.getStats()));
    }

    @GetMapping("/monthly-activity")
    @Operation(summary = "Get 6-month application, interview, and offer activity")
    public ResponseEntity<ApiResponse<List<MonthlyActivityResponse>>> getMonthlyActivity() {
        return ResponseEntity.ok(ApiResponse.ok(dashboardService.getMonthlyActivity()));
    }

    @GetMapping("/status-distribution")
    @Operation(summary = "Get application count and percentage breakdown by status")
    public ResponseEntity<ApiResponse<List<StatusDistributionResponse>>> getStatusDistribution() {
        return ResponseEntity.ok(ApiResponse.ok(dashboardService.getStatusDistribution()));
    }
}
