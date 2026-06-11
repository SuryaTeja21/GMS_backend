package com.gms.backend.superadmin.systemconfig.repository;

import com.gms.backend.superadmin.systemconfig.entity.SystemSetting;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

@Repository
@Transactional
public class ConfigRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public SystemSetting getSystemSetting() {

        return entityManager.createQuery(
                        "FROM SystemSetting",
                        SystemSetting.class)
                .setMaxResults(1)
                .getSingleResult();
    }

    public SystemSetting save(SystemSetting setting) {

        return entityManager.merge(setting);
    }
}