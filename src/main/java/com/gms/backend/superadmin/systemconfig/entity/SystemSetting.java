package com.gms.backend.superadmin.systemconfig.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "system_settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SystemSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // General Settings
    @Column(name = "system_name")
    private String systemName;

    @Column(name = "support_email")
    private String supportEmail;

    @Column(name = "time_zone")
    private String timeZone;

    @Column(name = "date_format")
    private String dateFormat;

    @Column(name = "data_retention_period")
    private Integer dataRetentionPeriod;

    @Column(name = "enable_auto_updates")
    private Boolean enableAutoUpdates;

    @Column(name = "send_maintenance_notifications")
    private Boolean sendMaintenanceNotifications;

    @Column(name = "enable_debug_mode")
    private Boolean enableDebugMode;

    // SMTP
    @Column(name = "smtp_host")
    private String smtpHost;

    @Column(name = "smtp_port")
    private Integer smtpPort;

    @Column(name = "smtp_username")
    private String smtpUsername;

    @Column(name = "smtp_password")
    private String smtpPassword;

    // SMS
    @Column(name = "sms_provider")
    private String smsProvider;

    @Column(name = "sms_api_key")
    private String smsApiKey;

    // Payment Gateway
    @Column(name = "payment_gateway")
    private String paymentGateway;

    @Column(name = "razorpay_api_key")
    private String razorpayApiKey;

    @Column(name = "razorpay_api_secret")
    private String razorpayApiSecret;

    @Column(name = "payu_merchant_key")
    private String payuMerchantKey;

    @Column(name = "payu_merchant_salt")
    private String payuMerchantSalt;

    // Security
    @Column(name = "session_timeout")
    private Integer sessionTimeout;

    @Column(name = "max_concurrent_sessions")
    private Integer maxConcurrentSessions;

    @Column(name = "failed_login_attempts")
    private Integer failedLoginAttempts;

    @Column(name = "password_expiry")
    private Integer passwordExpiry;

    @Column(name = "require_uppercase")
    private Boolean requireUppercase;

    @Column(name = "require_numbers")
    private Boolean requireNumbers;

    @Column(name = "require_special_chars")
    private Boolean requireSpecialChars;

    @Column(name = "prevent_password_reuse")
    private Boolean preventPasswordReuse;

    // Backup
    @Column(name = "backup_frequency")
    private String backupFrequency;

    @Column(name = "backup_time")
    private String backupTime;

    @Column(name = "backup_retention_period")
    private Integer backupRetentionPeriod;

    // Workflow SLA
    @Column(name = "high_priority_sla")
    private Integer highPrioritySla;

    @Column(name = "medium_priority_sla")
    private Integer mediumPrioritySla;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}