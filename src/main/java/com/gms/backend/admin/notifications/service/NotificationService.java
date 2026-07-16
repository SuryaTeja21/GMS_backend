package com.gms.backend.admin.notifications.service;

import com.gms.backend.admin.notifications.dto.NotificationRequest;
import com.gms.backend.admin.notifications.dto.NotificationResponse;
import com.gms.backend.admin.notifications.entity.Notification;
import com.gms.backend.admin.notifications.repository.NotificationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service("adminNotificationService")
public class NotificationService {

    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    public List<NotificationResponse> getAllNotifications(String status, String type) {
        Boolean filterRead = parseStatus(status);
        return repository.findAll().stream()
                .filter(notification -> filterRead == null || notification.getIsRead().equals(filterRead))
                .filter(notification -> type == null || notification.getType().toLowerCase().contains(type.toLowerCase()))
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public NotificationResponse getNotification(Long id) {
        return repository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found with id " + id));
    }

    public NotificationResponse createNotification(NotificationRequest request) {
        Notification notification = Notification.builder()
                .type(request.getType())
                .message(request.getMessage())
                .isRead(request.getIsRead() != null ? request.getIsRead() : false)
                .createdAt(LocalDateTime.now())
                .build();
        return toResponse(repository.save(notification));
    }

    public NotificationResponse markAsRead(Long id) {
        Notification notification = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found with id " + id));
        notification.setIsRead(true);
        return toResponse(repository.save(notification));
    }

    public NotificationResponse updateNotificationStatus(Long id, String status) {
        Boolean isRead = parseStatus(status);
        if (isRead == null) {
            throw new IllegalArgumentException("Status must be Read or Unread");
        }
        Notification notification = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found with id " + id));
        notification.setIsRead(isRead);
        return toResponse(repository.save(notification));
    }

    public void deleteNotification(Long id) {
        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("Notification not found with id " + id);
        }
        repository.deleteById(id);
    }

    public Map<String, Long> getNotificationStats() {
        long total = repository.count();
        long unread = repository.countByIsRead(false);
        long read = repository.countByIsRead(true);
        return Map.of(
                "totalNotifications", total,
                "read", read,
                "unread", unread
        );
    }

    private Boolean parseStatus(String status) {
        if (status == null) {
            return null;
        }
        if (status.equalsIgnoreCase("read")) {
            return true;
        }
        if (status.equalsIgnoreCase("unread")) {
            return false;
        }
        return null;
    }

    private NotificationResponse toResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .type(notification.getType())
                .message(notification.getMessage())
                .createdAt(notification.getCreatedAt())
                .isRead(notification.getIsRead())
                .build();
    }
}