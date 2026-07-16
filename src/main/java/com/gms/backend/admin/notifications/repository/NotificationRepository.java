package com.gms.backend.admin.notifications.repository;
import org.springframework.stereotype.Repository;

import com.gms.backend.admin.notifications.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository("adminNotificationRepository")
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    long countByIsRead(boolean isRead);
}