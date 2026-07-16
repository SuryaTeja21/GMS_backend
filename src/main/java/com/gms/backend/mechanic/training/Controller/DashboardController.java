package com.gms.backend.mechanic.training.Controller;

import com.gms.backend.mechanic.training.Dto.DashboardDTO;
import com.gms.backend.mechanic.training.Service.DashboardService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController("mechanicTrainingDashboardController")

@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService service;

    // Dashboard Summary
    @GetMapping("/summary/{userId}")
    public DashboardDTO getSummary(
            @PathVariable Long userId
    ) {
        return service.getSummary(userId);
    }
}
