package com.gms.backend.superadmin.dashboard.repository;

import com.gms.backend.superadmin.dashboard.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository("superadminDashboardNotificationRepository")
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    long countByReadStatusFalse();
}