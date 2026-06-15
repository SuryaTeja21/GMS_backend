package com.gms.backend.superadmin.dashboard.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_log")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String action;

    private String module;   // optional (Org, User, Branch etc.)

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // constructors
    public AuditLog() {
    }

    public AuditLog(Long id, String action, String module, LocalDateTime createdAt) {
        this.id = id;
        this.action = action;
        this.module = module;
        this.createdAt = createdAt;
    }

    // getters & setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getModule() {
        return module;
    }

    public void setModule(String module) {
        this.module = module;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}