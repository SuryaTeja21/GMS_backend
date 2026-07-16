package com.gms.backend.superadmin.dashboard.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity(name = "SuperadminDashboardUser")
@Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String role;
    private String status;
}