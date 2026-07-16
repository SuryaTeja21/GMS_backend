package com.gms.backend.mechanic.performance.controller;

import com.gms.backend.mechanic.performance.dto.PerformanceMetricsDto;
import com.gms.backend.mechanic.performance.service.PerformanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController("mechanicPerformancePerformanceController")
@RequestMapping("/api/performance")
public class PerformanceController {

    @Autowired
    private PerformanceService service;

    @GetMapping("/{mechanicName}")
    public PerformanceMetricsDto getMetrics(@PathVariable String mechanicName) {
        return service.getMetrics(mechanicName);
    }
}
