package com.gms.backend.superadmin.systemconfig.entity;

import jakarta.persistence.*;
import lombok.*;
import com.gms.backend.superadmin.systemconfig.converter.AesEncryptionConverter;

import java.time.LocalDateTime;

@Entity(name = "SuperadminSystemconfigSystemSetting")
@Table(name = "superadmin_systemconfig_system_settings")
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

    private String systemName;


    private String supportEmail;


    private String timeZone;


    private String dateFormat;


    private Integer dataRetentionPeriod;


    private Boolean enableAutoUpdates;


    private Boolean sendMaintenanceNotifications;


    private Boolean enableDebugMode;

    // SMTP

    private String smtpHost;


    private Integer smtpPort;


    private String smtpUsername;


    @Convert(converter = AesEncryptionConverter.class)
    private String smtpPassword;

    // SMS

    private String smsProvider;


    @Convert(converter = AesEncryptionConverter.class)
    private String smsApiKey;

    // Payment Gateway

    private String paymentGateway;


    @Convert(converter = AesEncryptionConverter.class)
    private String razorpayApiKey;


    @Convert(converter = AesEncryptionConverter.class)
    private String razorpayApiSecret;


    @Convert(converter = AesEncryptionConverter.class)
    private String payuMerchantKey;


    @Convert(converter = AesEncryptionConverter.class)
    private String payuMerchantSalt;

    // Security

    private Integer sessionTimeout;


    private Integer maxConcurrentSessions;


    private Integer failedLoginAttempts;


    private Integer passwordExpiry;


    private Integer minPasswordLength;


    private Boolean requireUppercase;


    private Boolean requireNumbers;


    private Boolean requireSpecialChars;


    private Boolean preventPasswordReuse;

    // Backup

    private String backupFrequency;


    private String backupTime;


    private Integer backupRetentionPeriod;

    // Workflow SLA

    private Integer highPrioritySla;


    private Integer mediumPrioritySla;


    private LocalDateTime updatedAt;
}