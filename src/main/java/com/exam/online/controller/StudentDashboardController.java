package com.exam.online.controller;

import com.exam.online.dto.ApiResponse;
import com.exam.online.service.StudentDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentDashboardController {
    private final StudentDashboardService dashboardService;

    @GetMapping("/dashboard-old")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse> getDashboardOld(Authentication auth) {
        try {
            if (auth == null || auth.getName() == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Authentication required"));
            }
            
            String email = auth.getName();
            var dashboard = dashboardService.getDashboardData(email);
            return ResponseEntity.ok(ApiResponse.success("Dashboard data retrieved", dashboard));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
