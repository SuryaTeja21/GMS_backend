package com.gms.backend.superadmin.systemconfig.service;





import com.gms.backend.superadmin.systemconfig.dto.SystemConfigurationDTO;

import java.util.List;

public interface SystemConfigurationService {

    SystemConfigurationDTO getGeneral();

    SystemConfigurationDTO updateGeneral(SystemConfigurationDTO dto);

    SystemConfigurationDTO getSecurity();

    SystemConfigurationDTO updateSecurity(SystemConfigurationDTO dto);

    SystemConfigurationDTO getBackup();

    SystemConfigurationDTO updateBackup(SystemConfigurationDTO dto);

    void triggerBackup();

    List<SystemConfigurationDTO> getWorkflows();

    SystemConfigurationDTO updateWorkflows(SystemConfigurationDTO dto);

    Object getIntegrations();

    SystemConfigurationDTO updateIntegrations(SystemConfigurationDTO dto);

    void sendTestEmail(java.util.Map<String, String> payload);

    void sendTestSms(java.util.Map<String, String> payload);

    Object updatePayment(String provider,
                         SystemConfigurationDTO dto);
}