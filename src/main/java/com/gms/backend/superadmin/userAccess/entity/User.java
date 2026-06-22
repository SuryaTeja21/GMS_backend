package com.gms.backend.superadmin.userAccess.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(name = "id", columnDefinition = "BINARY(16)")
    private UUID id;

    @Column(name = "user_code", unique = true)
    private String userCode;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "phone_number")
    private String phone;

    @Column(name = "password")
    private String password;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String role;

    @Column(nullable = false)
    private String status;

    @Column(name = "must_change_password")
    private Boolean mustChangePassword;

    @Column(name = "validity_days")
    private Integer validityDays;

    @Column(name = "validity_expires_at")
    private LocalDateTime validityExpiresAt;

    @Column(name = "is_locked")
    private Boolean isLocked;

    @Column(name = "lock_reason")
    private String lockReason;

    @Column(name = "locked_at")
    private LocalDateTime lockedAt;

    @Column(name = "locked_by", columnDefinition = "BINARY(16)")
    private byte[] lockedBy;

    @Column(name = "mfa_enabled")
    private Boolean mfaEnabled;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "loyalty_pts")
    private Integer loyaltyPts;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}