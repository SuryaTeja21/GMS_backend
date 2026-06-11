package com.gms.backend.superadmin.systemconfig.service;





import com.gms.backend.superadmin.systemconfig.dto.SystemConfigurationDTO;

import java.util.List;

public interface SystemConfigurationService {

    SystemConfigurationDTO getGeneral();

    SystemConfigurationDTO updateGeneral(SystemConfigurationDTO dto);

    SystemConfigurationDTO getSecurity();

    SystemConfigurationDTO updateSecurity(SystemConfigurationDTO dto);

    SystemConfigurationDTO getBackup();

    void triggerBackup();

    List<SystemConfigurationDTO> getWorkflows();

    Object getIntegrations();

    void sendTestEmail(String email);

    void sendTestSms(String mobile);

    Object updatePayment(String provider,
                         SystemConfigurationDTO dto);
}