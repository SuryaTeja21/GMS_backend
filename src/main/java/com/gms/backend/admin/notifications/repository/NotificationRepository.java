package com.gms.backend.admin.notifications.repository;

import com.gms.backend.admin.notifications.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    long countByIsRead(boolean isRead);
}
