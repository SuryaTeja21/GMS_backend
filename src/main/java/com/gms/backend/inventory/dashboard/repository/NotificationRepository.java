package com.gms.backend.inventory.dashboard.repository;

import com.gms.backend.inventory.dashboard.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

@org.springframework.stereotype.Repository("inventorydashboardNotificationRepository")
public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    List<Notification> findByIsRead(boolean isRead);
}