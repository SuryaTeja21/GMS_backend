package com.gms.backend.superadmin.systemconfig.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

@Data
public class SystemConfigurationDTO {

    // General Settings
    private String systemName;
    private String supportEmail;
    @JsonAlias("timezone")
    private String timeZone;
    private String dateFormat;
    private Integer retentionPeriodYears;
    private Integer dataRetention;
    private Boolean enableAutoUpdates;
    private Boolean sendMaintenanceNotifications;
    private Boolean enableDebugMode;

    // SMTP
    private String smtpHost;
    private Integer smtpPort;
    private String smtpUsername;
    private String smtpPassword;
    private Boolean smtpSslEnabled;

    // SMS
    private String smsProvider;
    private String smsSenderId;
    private String smsApiKey;

    // Payment
    private String providerName;
    private String credentialsJson;
    private Boolean paymentActive;
    private String paymentGateway;
    private String razorpayApiKey;
    private String razorpayApiSecret;
    private String payuMerchantKey;
    private String payuMerchantSalt;
    private String apiKey;
    private String apiSecret;
    private String merchantKey;
    private String merchantSalt;

    // Security
    private Integer sessionTimeout;
    private Integer maxConcurrentSessions;
    private Integer maxSessions;
    private Integer failedLoginLimit;
    private Integer failedLoginAttempts;
    private Integer passwordExpiryDays;
    private Integer passwordExpiry;
    private Integer minPasswordLength;
    private Boolean mfaEnabled;
    private Boolean requireUppercase;
    private Boolean requireNumbers;
    private Boolean requireSpecialChars;
    private Boolean preventPasswordReuse;

    // Backup
    private String frequency;
    private String backupFrequency;
    private String backupTime;
    private Integer retentionPeriodDays;
    private Integer backupRetentionPeriod;
    private String lastRunStatus;
    private String lastBackupTime;
    private String backupSize;
    private String lastBackupStatus;

    // Workflow
    private String requestType;
    private String hierarchyPath;
    private Integer slaHighPriorityHours;
    private Integer slaMediumPriorityHours;
    private Integer highPrioritySLA;
    private Integer mediumPrioritySLA;
}