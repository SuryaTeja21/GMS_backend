package com.gms.backend.superadmin.systemconfig.service;

import com.gms.backend.superadmin.systemconfig.dto.SystemConfigurationDTO;
import com.gms.backend.superadmin.systemconfig.entity.SystemSetting;
import com.gms.backend.superadmin.systemconfig.repository.ConfigRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SystemConfigurationServiceImpl
        implements SystemConfigurationService {

    private final ConfigRepository repository;

    @Override
    public SystemConfigurationDTO getGeneral() {

        SystemSetting setting =
                repository.getSystemSetting();

        SystemConfigurationDTO dto =
                new SystemConfigurationDTO();

        dto.setSystemName(setting.getSystemName());
        dto.setSupportEmail(setting.getSupportEmail());
        dto.setTimezone(setting.getTimeZone());
        dto.setDateFormat(setting.getDateFormat());
        dto.setRetentionPeriodYears(
                setting.getDataRetentionPeriod());

        return dto;
    }

    @Override
    public SystemConfigurationDTO updateGeneral(
            SystemConfigurationDTO dto) {

        SystemSetting setting =
                repository.getSystemSetting();

        setting.setSystemName(dto.getSystemName());
        setting.setSupportEmail(dto.getSupportEmail());
        setting.setTimeZone(dto.getTimezone());
        setting.setDateFormat(dto.getDateFormat());
        setting.setDataRetentionPeriod(
                dto.getRetentionPeriodYears());

        repository.save(setting);

        return dto;
    }

    @Override
    public SystemConfigurationDTO getSecurity() {

        SystemSetting setting =
                repository.getSystemSetting();

        SystemConfigurationDTO dto =
                new SystemConfigurationDTO();

        dto.setSessionTimeout(
                setting.getSessionTimeout());

        dto.setMaxConcurrentSessions(
                setting.getMaxConcurrentSessions());

        dto.setFailedLoginLimit(
                setting.getFailedLoginAttempts());

        dto.setPasswordExpiryDays(
                setting.getPasswordExpiry());

        return dto;
    }

    @Override
    public SystemConfigurationDTO updateSecurity(
            SystemConfigurationDTO dto) {

        SystemSetting setting =
                repository.getSystemSetting();

        setting.setSessionTimeout(
                dto.getSessionTimeout());

        setting.setMaxConcurrentSessions(
                dto.getMaxConcurrentSessions());

        setting.setFailedLoginAttempts(
                dto.getFailedLoginLimit());

        setting.setPasswordExpiry(
                dto.getPasswordExpiryDays());

        repository.save(setting);

        return dto;
    }

    @Override
    public SystemConfigurationDTO getBackup() {

        SystemSetting setting =
                repository.getSystemSetting();

        SystemConfigurationDTO dto =
                new SystemConfigurationDTO();

        dto.setFrequency(
                setting.getBackupFrequency());

        dto.setBackupTime(
                setting.getBackupTime());

        dto.setRetentionPeriodDays(
                setting.getBackupRetentionPeriod());

        return dto;
    }

    @Override
    public void triggerBackup() {

        System.out.println(
                "Manual Backup Triggered");
    }

    @Override
    public List<SystemConfigurationDTO> getWorkflows() {

        SystemSetting setting =
                repository.getSystemSetting();

        SystemConfigurationDTO dto =
                new SystemConfigurationDTO();

        dto.setSlaHighPriorityHours(
                setting.getHighPrioritySla());

        dto.setSlaMediumPriorityHours(
                setting.getMediumPrioritySla());

        List<SystemConfigurationDTO> list =
                new ArrayList<>();

        list.add(dto);

        return list;
    }

    @Override
    public Object getIntegrations() {

        SystemSetting setting =
                repository.getSystemSetting();

        SystemConfigurationDTO dto =
                new SystemConfigurationDTO();

        dto.setSmtpHost(
                setting.getSmtpHost());

        dto.setSmtpPort(
                setting.getSmtpPort());

        dto.setSmtpUsername(
                setting.getSmtpUsername());

        dto.setSmsProvider(
                setting.getSmsProvider());

        dto.setProviderName(
                setting.getPaymentGateway());

        return dto;
    }

    @Override
    public void sendTestEmail(String email) {

        System.out.println(
                "Sending test email to "
                        + email);
    }

    @Override
    public void sendTestSms(String mobile) {

        System.out.println(
                "Sending test sms to "
                        + mobile);
    }

    @Override
    public Object updatePayment(
            String provider,
            SystemConfigurationDTO dto) {

        SystemSetting setting =
                repository.getSystemSetting();

        setting.setPaymentGateway(provider);

        repository.save(setting);

        return "Payment Updated Successfully";
    }
}