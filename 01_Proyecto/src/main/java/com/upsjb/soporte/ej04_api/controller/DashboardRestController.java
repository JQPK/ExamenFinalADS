package com.upsjb.soporte.ej04_api.controller;

import com.upsjb.soporte.ej03_web.dto.DashboardDto;
import com.upsjb.soporte.ej03_web.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardRestController {

    private final DashboardService dashboardService;

    public DashboardRestController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public ResponseEntity<DashboardDto> obtenerIndicadores() {
        return ResponseEntity.ok(dashboardService.obtenerIndicadores());
    }
}
