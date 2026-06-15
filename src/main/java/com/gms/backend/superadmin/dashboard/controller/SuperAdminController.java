package com.gms.backend.superadmin.dashboard.controller;

import com.gms.backend.superadmin.dashboard.entity.Organization;
import com.gms.backend.superadmin.dashboard.service.SuperAdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/super-admin")
@CrossOrigin("*")
public class SuperAdminController {

    @Autowired
    private SuperAdminService service;

    // ================= DASHBOARD =================

    @GetMapping("/dashboard/summary") public Map<String,Object> dashboardSummary(){return service.dashboardSummary();}
    @GetMapping("/dashboard/total-revenue") public Map<String,Object> totalRevenue(){return service.totalRevenue();}
    @GetMapping("/dashboard/revenue-trend") public List<Map<String,Object>> revenueTrend(){return service.revenueTrend();}
    @GetMapping("/dashboard/revenue-by-branch") public List<Map<String,Object>> revenueByBranch(){return service.revenueByBranch();}
    @GetMapping("/dashboard/top-branches") public List<Map<String,Object>> topBranches(){return service.topBranches();}
    @GetMapping("/dashboard/profit-summary") public Map<String,Object> profitSummary(){return service.profitSummary();}
    @GetMapping("/dashboard/expense-summary") public Map<String,Object> expenseSummary(){return service.expenseSummary();}
    @GetMapping("/dashboard/system-health") public Map<String,Object> systemHealth(){return service.systemHealth();}
    @GetMapping("/dashboard/live") public Map<String,Object> live(){return service.live();}
    @GetMapping("/dashboard/system-metrics") public Map<String,Object> systemMetrics(){return service.systemMetrics();}
    @GetMapping("/dashboard/auto-refresh") public Map<String,Object> autoRefresh(){return service.autoRefresh();}
    @PutMapping("/dashboard/auto-refresh") public Map<String,Object> updateAuto(@RequestBody Map<String,Object> r){return service.updateAutoRefresh(r);}
    @GetMapping("/reports/daily") public Map<String,Object> daily(){return service.dailyReport();}
    @GetMapping("/reports/export") public String export(){return service.exportReport();}

    // ================= ORGANIZATION =================

    @GetMapping("/organizations") public List<Organization> orgs(){return service.getOrganizations();}
    @GetMapping("/organizations/{id}") public Organization org(@PathVariable Long id){return service.getOrg(id);}
    @PostMapping("/organizations") public Organization create(@RequestBody Organization o){return service.createOrg(o);}
    @PutMapping("/organizations/{id}") public Organization update(@PathVariable Long id,@RequestBody Organization o){return service.updateOrg(id,o);}
    @DeleteMapping("/organizations/{id}") public String delete(@PathVariable Long id){return service.deleteOrg(id);}

    // ================= USERS =================

    @GetMapping("/users")
    public List<String> getAllUsers() {
        return service.getAllUsers();
    }

    @GetMapping("/users/{id}")
    public String getUser(@PathVariable Long id) {
        return service.getUser(id);
    }

    @PostMapping("/users")
    public String createUser(@RequestBody Map<String, Object> req) {
        return service.createUser(req);
    }
    // ================= BRANCHES =================

    @GetMapping("/branches") public List<String> branches(){return service.getBranches();}
    @GetMapping("/branches/{id}") public String branch(@PathVariable Long id){return service.getBranch(id);}
    @PostMapping("/branches") public String createBranch(@RequestBody Map<String,Object> r){return service.createBranch(r);}
    @PutMapping("/branches/{id}") public String updateBranch(@PathVariable Long id,@RequestBody Map<String,Object> r){return service.updateBranch(id,r);}

    // ================= NOTIFICATIONS =================

    @GetMapping("/notifications") public List<String> notes(){return service.notifications();}
    @GetMapping("/notifications/unread-count") public Map<String,Object> unread(){return service.unreadCount();}
    @PutMapping("/notifications/{id}/read") public String read(@PathVariable Long id){return service.markRead(id);}
    @PutMapping("/notifications/{id}/unread") public String unreadN(@PathVariable Long id){return service.markUnread(id);}
    @DeleteMapping("/notifications/{id}") public String del(@PathVariable Long id){return service.deleteNotification(id);}

    // ================= APPROVALS =================

    @GetMapping("/approvals") public List<String> approvals(){return service.approvals();}
    @GetMapping("/approvals/count") public Map<String,Object> approvalCount(){return service.approvalCount();}
    @PutMapping("/approvals/{id}/approve") public String approve(@PathVariable Long id){return service.approve(id);}
    @PutMapping("/approvals/{id}/reject") public String reject(@PathVariable Long id){return service.reject(id);}

    // ================= ALERTS =================

    @GetMapping("/alerts") public List<Map<String,Object>> alerts(){return service.alerts();}
    @PutMapping("/alerts/{id}/action") public String action(@PathVariable Long id){return service.alertAction(id);}

    // ================= SYSTEM =================

    @PostMapping("/logout") public String logout(){return service.logout();}
    @PutMapping("/system/config") public String config(@RequestBody Map<String,Object> r){return service.updateSystemConfig(r);}
    @GetMapping("/search") public Map<String,Object> search(@RequestParam String q){return service.search(q);}
}