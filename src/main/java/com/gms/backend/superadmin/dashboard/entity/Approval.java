package com.gms.backend.superadmin.dashboard.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity(name = "DashboardApproval")
@Data
public class Approval {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String type;
    private String status;
}