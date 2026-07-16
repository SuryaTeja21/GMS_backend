package com.gms.backend.admin.notifications.controller;

import com.gms.backend.admin.notifications.dto.NotificationRequest;
import com.gms.backend.admin.notifications.dto.NotificationResponse;
import com.gms.backend.admin.notifications.dto.NotificationStatusRequest;
import com.gms.backend.admin.notifications.service.NotificationService;
import javax.sql.DataSource;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController("adminNotificationController")
@RequestMapping("/api/admin/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final DataSource dataSource;

    public NotificationController(NotificationService notificationService, DataSource dataSource) {
        this.notificationService = notificationService;
        this.dataSource = dataSource;
    }

    @GetMapping("/schema")
    public ResponseEntity<List<Map<String, String>>> getNotificationsSchema() throws SQLException {
        try (Connection connection = dataSource.getConnection();
             ResultSet columns = connection.getMetaData().getColumns(connection.getCatalog(), null, "notifications", null)) {
            List<Map<String, String>> result = new ArrayList<>();
            while (columns.next()) {
                Map<String, String> row = new HashMap<>();
                row.put("column_name", columns.getString("COLUMN_NAME"));
                row.put("type", columns.getString("TYPE_NAME"));
                row.put("nullable", String.valueOf(columns.getInt("NULLABLE") == ResultSetMetaData.columnNullable));
                result.add(row);
            }
            return ResponseEntity.ok(result);
        }
    }

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getAllNotifications(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type) {
        return ResponseEntity.ok(notificationService.getAllNotifications(status, type));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getStats() {
        return ResponseEntity.ok(notificationService.getNotificationStats());
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificationResponse> getNotification(@PathVariable Long id) {
        return ResponseEntity.ok(notificationService.getNotification(id));
    }

    @PostMapping
    public ResponseEntity<NotificationResponse> createNotification(@Valid @RequestBody NotificationRequest request) {
        return ResponseEntity.ok(notificationService.createNotification(request));
    }

    @PutMapping("/{id}/mark-read")
    public ResponseEntity<NotificationResponse> markAsRead(@PathVariable Long id) {
        return ResponseEntity.ok(notificationService.markAsRead(id));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<NotificationResponse> updateStatus(@PathVariable Long id,
                                                             @RequestBody NotificationStatusRequest request) {
        return ResponseEntity.ok(notificationService.updateNotificationStatus(id, request.getStatus()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotification(@PathVariable Long id) {
        notificationService.deleteNotification(id);
        return ResponseEntity.noContent().build();
    }
}