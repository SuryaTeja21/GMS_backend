package com.gms.backend.superadmin.dashboard.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity(name = "SuperadminDashboardLiveOperation")
@Data
public class LiveOperation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int jobs;
    private int waiting;
    private int activeUsers;
}