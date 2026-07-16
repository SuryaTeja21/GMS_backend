package com.gms.backend.superadmin.dashboard.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity(name = "SuperadminDashboardDashboardMetric")
@Data
public class DashboardMetric {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int organizations;
    private int branches;
    private int employees;
    private double revenue;
}