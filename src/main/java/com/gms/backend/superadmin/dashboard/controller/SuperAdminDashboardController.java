package com.gms.backend.superadmin.dashboard.controller;

import com.gms.backend.superadmin.organizations.entity.Branch;
import com.gms.backend.superadmin.organizations.repository.BranchRepository;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController("superadminDashboardSuperAdminDashboardController")
@RequestMapping("/api/super-admin")
@RequiredArgsConstructor

public class SuperAdminDashboardController {

    private final BranchRepository branchRepository;

    // In-memory states for quick demo / dashboard controls
    private static volatile boolean autoRefresh = true;
    private static volatile int refreshInterval = 30;

    // Static nested classes for data transfers
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AutoRefreshSettings {
        private boolean enabled;
        private int interval_seconds;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BranchRevenueResponse {
        private String branch;
        private double revenue;
        private String status;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LiveOperationResponse {
        private String label;
        private String value;
        private String color;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AlertResponse {
        private Long id;
        private String severity;
        private String title;
        private String description;
        private String created_at;
        private String action_status;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NotificationResponse {
        private Long id;
        private String title;
        private String message;
        private boolean is_read;
        private String created_at;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NotificationsWrapper {
        private List<NotificationResponse> list;
        private long unreadCount;
    }

    // Seed mock data collections
    private static final List<AlertResponse> alerts = new ArrayList<>(Arrays.asList(
        new AlertResponse(1L, "CRITICAL", "Database backup failed at Chennai Marina branch", "Database backup failed at Chennai Marina branch", LocalDateTime.now().minusMinutes(5).toString(), "Investigate"),
        new AlertResponse(2L, "WARNING", "High API latency detected in North Region", "High API latency detected in North Region", LocalDateTime.now().minusMinutes(12).toString(), "Monitor"),
        new AlertResponse(3L, "INFO", "New branch registration: Jaipur Pink City", "New branch registration: Jaipur Pink City", LocalDateTime.now().minusHours(1).toString(), "Review")
    ));

    private static final List<NotificationResponse> notifications = new ArrayList<>(Arrays.asList(
        new NotificationResponse(1L, "High Priority Approval", "Capital expense request for ₹2,50,000 requires immediate attention", false, LocalDateTime.now().minusMinutes(5).toString()),
        new NotificationResponse(2L, "Branch Activated", "Jaipur Pink City branch is now live and operational", false, LocalDateTime.now().minusHours(1).toString()),
        new NotificationResponse(3L, "New User Added", "Amit Sharma has been added as Regional Manager", false, LocalDateTime.now().minusHours(2).toString()),
        new NotificationResponse(4L, "System Alert", "Database backup scheduled for tonight at 2:00 AM", true, LocalDateTime.now().minusHours(3).toString()),
        new NotificationResponse(5L, "Organization Updated", "AutoCare India updated their tax information", true, LocalDateTime.now().minusHours(5).toString())
    ));

    // 1. Auto Refresh Settings
    @GetMapping("/dashboard/auto-refresh")
    public ResponseEntity<AutoRefreshSettings> getAutoRefreshSettings() {
        return ResponseEntity.ok(new AutoRefreshSettings(autoRefresh, refreshInterval));
    }

    @PutMapping("/dashboard/auto-refresh")
    public ResponseEntity<AutoRefreshSettings> updateAutoRefreshSettings(@RequestBody AutoRefreshSettings settings) {
        autoRefresh = settings.isEnabled();
        refreshInterval = settings.getInterval_seconds();
        return ResponseEntity.ok(new AutoRefreshSettings(autoRefresh, refreshInterval));
    }

    // 2. Refresh Dashboard
    @PostMapping("/dashboard/refresh")
    public ResponseEntity<Map<String, String>> refreshDashboard() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Dashboard data refreshed successfully");
        return ResponseEntity.ok(response);
    }

    // 3. Revenue by branch
    @GetMapping("/dashboard/revenue-by-branch")
    public ResponseEntity<List<BranchRevenueResponse>> getRevenueByBranch() {
        List<Branch> dbBranches = branchRepository.findAll();
        List<BranchRevenueResponse> list = new ArrayList<>();
        if (dbBranches.isEmpty()) {
            list.add(new BranchRevenueResponse("Mumbai Main", 750000.0, "high"));
            list.add(new BranchRevenueResponse("Chennai Marina", 450000.0, "medium"));
            list.add(new BranchRevenueResponse("Jaipur Pink City", 280000.0, "low"));
            list.add(new BranchRevenueResponse("Delhi NCR", 920000.0, "high"));
        } else {
            for (int i = 0; i < dbBranches.size(); i++) {
                Branch b = dbBranches.get(i);
                double revenue = 250000.0 + (i * 180000.0) % 700000.0;
                String status = revenue > 600000.0 ? "high" : (revenue > 300000.0 ? "medium" : "low");
                list.add(new BranchRevenueResponse(b.getBranchName(), revenue, status));
            }
        }
        return ResponseEntity.ok(list);
    }

    // 4. Export Revenue Report
    @GetMapping("/dashboard/revenue-by-branch/export")
    public ResponseEntity<byte[]> exportRevenueReport(@RequestParam(defaultValue = "csv") String format) {
        List<Branch> dbBranches = branchRepository.findAll();
        StringBuilder csv = new StringBuilder("Branch,Revenue,Status\n");
        if (dbBranches.isEmpty()) {
            csv.append("Mumbai Main,750000.0,high\n");
            csv.append("Chennai Marina,450000.0,medium\n");
            csv.append("Jaipur Pink City,280000.0,low\n");
            csv.append("Delhi NCR,920000.0,high\n");
        } else {
            for (int i = 0; i < dbBranches.size(); i++) {
                Branch b = dbBranches.get(i);
                double revenue = 250000.0 + (i * 180000.0) % 700000.0;
                String status = revenue > 600000.0 ? "high" : (revenue > 300000.0 ? "medium" : "low");
                csv.append(String.format("%s,%.1f,%s\n", b.getBranchName(), revenue, status));
            }
        }
        byte[] bytes = csv.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=revenue_report.csv")
                .contentType(org.springframework.http.MediaType.parseMediaType("text/csv"))
                .body(bytes);
    }

    // 5. Live Operations
    @GetMapping("/dashboard/live-operations")
    public ResponseEntity<List<LiveOperationResponse>> getLiveOperations() {
        List<LiveOperationResponse> ops = Arrays.asList(
            new LiveOperationResponse("Jobs In Progress", "47", "blue"),
            new LiveOperationResponse("Customers Waiting", "12", "orange"),
            new LiveOperationResponse("Inventory Alerts", "8", "red"),
            new LiveOperationResponse("Active Users", "324", "green")
        );
        return ResponseEntity.ok(ops);
    }

    // 6. System Alerts
    @GetMapping("/system-alerts")
    public ResponseEntity<List<AlertResponse>> getSystemAlerts() {
        return ResponseEntity.ok(alerts);
    }

    @PutMapping("/system-alerts/{alertId}/action")
    public ResponseEntity<Map<String, String>> updateAlertAction(@PathVariable Long alertId, @RequestBody Map<String, String> body) {
        String actionStatus = body.get("actionStatus");
        for (AlertResponse alert : alerts) {
            if (alert.getId().equals(alertId)) {
                alert.setAction_status(actionStatus);
                break;
            }
        }
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Alert action updated successfully");
        return ResponseEntity.ok(response);
    }

    // 7. Notifications
    @GetMapping("/notifications")
    public ResponseEntity<NotificationsWrapper> getNotifications() {
        long unreadCount = notifications.stream().filter(n -> !n.is_read()).count();
        return ResponseEntity.ok(new NotificationsWrapper(notifications, unreadCount));
    }

    @PutMapping("/notifications/{id}/read")
    public ResponseEntity<Map<String, String>> markNotificationAsRead(@PathVariable Long id) {
        for (NotificationResponse notification : notifications) {
            if (notification.getId().equals(id)) {
                notification.set_read(true);
                break;
            }
        }
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Notification marked as read");
        return ResponseEntity.ok(response);
    }

    @PutMapping("/notifications/read-all")
    public ResponseEntity<Map<String, String>> markAllNotificationsAsRead() {
        for (NotificationResponse notification : notifications) {
            notification.set_read(true);
        }
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "All notifications marked as read");
        return ResponseEntity.ok(response);
    }

    // 8. Quick Actions
    @GetMapping("/quick-actions")
    public ResponseEntity<List<Map<String, String>>> getQuickActions() {
        List<Map<String, String>> actions = new ArrayList<>();
        actions.add(createQuickAction("Create Organization", "Add new organization", "Plus", "bg-blue-50", "text-primary"));
        actions.add(createQuickAction("Create Branch", "Add new branch location", "FolderPlus", "bg-purple-50", "text-purple-600"));
        actions.add(createQuickAction("Create User", "Add new admin user", "UserPlus", "bg-green-50", "text-green-600"));
        actions.add(createQuickAction("View Approvals", "12 pending requests", "ClipboardCheck", "bg-orange-50", "text-orange-600"));
        actions.add(createQuickAction("Export Reports", "Download audit logs", "Download", "bg-muted", "text-foreground"));
        return ResponseEntity.ok(actions);
    }

    private Map<String, String> createQuickAction(String label, String description, String icon, String iconBg, String iconColor) {
        Map<String, String> map = new HashMap<>();
        map.put("label", label);
        map.put("description", description);
        map.put("icon", icon);
        map.put("iconBg", iconBg);
        map.put("iconColor", iconColor);
        return map;
    }

    // 9. Global Search
    @GetMapping("/search")
    public ResponseEntity<List<Map<String, String>>> globalSearch(@RequestParam("q") String query) {
        return ResponseEntity.ok(Collections.emptyList());
    }
}
