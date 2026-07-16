package com.gms.backend.superadmin.systemconfig.repository;

import com.gms.backend.superadmin.systemconfig.entity.SystemSetting;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

@Repository("superadminSystemconfigConfigRepository")
@Transactional
public class ConfigRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public SystemSetting getSystemSetting() {
        java.util.List<SystemSetting> list = entityManager.createQuery(
                        "FROM SuperadminSystemconfigSystemSetting",
                        SystemSetting.class)
                .setMaxResults(1)
                .getResultList();

        if (list.isEmpty()) {
            SystemSetting defaultSetting = SystemSetting.builder()
                    .systemName("GarageOS by Mantha Tech")
                    .supportEmail("support@garageos.com")
                    .timeZone("IST")
                    .dateFormat("DD/MM/YYYY")
                    .dataRetentionPeriod(7)
                    .enableAutoUpdates(true)
                    .sendMaintenanceNotifications(true)
                    .enableDebugMode(false)
                    .sessionTimeout(30)
                    .maxConcurrentSessions(2)
                    .failedLoginAttempts(5)
                    .passwordExpiry(90)
                    .minPasswordLength(8)
                    .requireUppercase(true)
                    .requireNumbers(true)
                    .requireSpecialChars(true)
                    .preventPasswordReuse(true)
                    .backupFrequency("daily")
                    .backupTime("02:00")
                    .backupRetentionPeriod(30)
                    .highPrioritySla(4)
                    .mediumPrioritySla(24)
                    .build();
            return save(defaultSetting);
        }

        return list.get(0);
    }

    public SystemSetting save(SystemSetting setting) {

        // Touch repo compile
        return entityManager.merge(setting);
    }
}