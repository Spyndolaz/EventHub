package com.example.eventhub.controller;

import com.example.eventhub.dto.dashboard.DashboardResponse;
import com.example.eventhub.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@Tag(name = "Dashboard", description = "Indicadores consolidados do EventHub")
public class DashboardController {

    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Retorna todos os indicadores do dashboard")
    public DashboardResponse dashboard() {
        return service.dashboard();
    }
}
