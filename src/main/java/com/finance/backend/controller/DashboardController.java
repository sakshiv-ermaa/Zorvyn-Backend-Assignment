package com.finance.backend.controller;

import com.finance.backend.dto.response.ApiResponse;
import com.finance.backend.dto.response.DashboardSummaryResponse;
import com.finance.backend.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
@Tag(name = "Dashboard", description = "Aggregated financial summaries — ANALYST and ADMIN only")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    @Operation(
        summary = "Get full dashboard summary",
        description = "Returns total income, expenses, net balance, category breakdown, "
                    + "monthly trends (last 6 months), and recent activity (last 10 records)"
    )
    public ResponseEntity<ApiResponse<DashboardSummaryResponse>> getSummary() {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getSummary()));
    }
}
