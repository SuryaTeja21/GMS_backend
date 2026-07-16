package com.gms.backend.superadmin.dashboard.service;

import com.gms.backend.superadmin.dashboard.entity.*;
import com.gms.backend.superadmin.dashboard.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.gms.backend.superadmin.dashboard.entity.Branch;

import java.util.*;

@Service("superadminDashboardSuperAdminService")
@SuppressWarnings("null")
public class SuperAdminService {

    @Autowired private DashboardOrganizationRepository orgRepo;
    @Autowired private DashboardBranchRepository branchRepo;
    @Autowired private UserRepository userRepo;
    @Autowired private NotificationRepository notificationRepo;
    @Autowired private DashboardApprovalRepository approvalRepo;
    @Autowired private SystemAlertRepository alertRepo;

    // ================= DASHBOARD (14) =================

    public Map<String, Object> dashboardSummary() {
        Map<String,Object> m=new HashMap<>();
        m.put("org",orgRepo.count());
        m.put("branches",branchRepo.count());
        m.put("users",userRepo.count());
        return m;
    }

    public Map<String,Object> totalRevenue(){return Map.of("revenue",5000000);}

    public List<Map<String,Object>> revenueTrend(){
        return List.of(Map.of("month","Jan","val",1000));
    }

    public List<Map<String,Object>> revenueByBranch(){
        return List.of(Map.of("branch","Hyd","rev",2000));
    }

    public List<Map<String,Object>> topBranches(){
        return List.of(Map.of("branch","Hyd","score",95));
    }

    public Map<String,Object> profitSummary(){
        return Map.of("profit",1000,"loss",200);
    }

    public Map<String,Object> expenseSummary(){
        return Map.of("expense",500);
    }

    public Map<String,Object> systemHealth(){
        return Map.of("status","UP","db","CONNECTED");
    }

    public Map<String,Object> live(){
        return Map.of("activeJobs",10);
    }

    public Map<String,Object> systemMetrics(){
        return Map.of("cpu","60%");
    }

    public Map<String,Object> autoRefresh(){
        return Map.of("enabled",true);
    }

    public Map<String,Object> updateAutoRefresh(Map<String,Object> r){
        return r;
    }

    public Map<String,Object> dailyReport(){
        return Map.of("sales",1000);
    }

    public String exportReport(){
        return "exported";
    }

    // ================= ORGANIZATION (5) =================

    public List<Organization> getOrganizations(){
        return orgRepo.findAll();
    }

    public Organization getOrg(Long id){
        Objects.requireNonNull(id, "ID cannot be null");
        return orgRepo.findById(id).orElseThrow();
    }

    public Organization createOrg(Organization o){
        Objects.requireNonNull(o, "Organization cannot be null");
        return orgRepo.save(o);
    }

    public Organization updateOrg(Long id,Organization o){
        Organization ex=getOrg(id);
        ex.setName(o.getName());
        ex.setStatus(o.getStatus());
        return orgRepo.save(ex);
    }

    public String deleteOrg(Long id){
        Objects.requireNonNull(id, "ID cannot be null");
        orgRepo.deleteById(id);
        return "deleted";
    }

    // ================= USERS (3) =================

    public List<String> getAllUsers(){
        List<String> l=new ArrayList<>();
        userRepo.findAll().forEach(u->l.add(u.getName()));
        return l;
    }

    public String getUser(Long id){
        Objects.requireNonNull(id, "ID cannot be null");
        return userRepo.findById(id).map(User::getName).orElse("NA");
    }

    public String createUser(Map<String,Object> r){
        return "created";
    }

    // ================= BRANCHES (4) =================

    public List<String> getBranches(){
        List<String> l=new ArrayList<>();
        branchRepo.findAll().forEach(b->l.add(b.getBranchName()));
        return l;
    }

    public String getBranch(Long id){
        Objects.requireNonNull(id, "ID cannot be null");
        return branchRepo.findById(id).map(Branch::getBranchName).orElse("NA");
    }

    public String createBranch(Map<String,Object> r){return "created";}
    public String updateBranch(Long id,Map<String,Object> r){return "updated";}

    // ================= NOTIFICATIONS (5) =================

    public List<String> notifications(){
        List<String> l=new ArrayList<>();
        notificationRepo.findAll().forEach(n->l.add(n.getTitle()));
        return l;
    }

    public Map<String,Object> unreadCount(){
        return Map.of("count",notificationRepo.countByReadStatusFalse());
    }

    public String markRead(Long id){return "read";}
    public String markUnread(Long id){return "unread";}
    public String deleteNotification(Long id){return "deleted";}

    // ================= APPROVALS (4) =================

    public List<String> approvals(){
        List<String> l=new ArrayList<>();
        approvalRepo.findAll().forEach(a->l.add(a.getStatus()));
        return l;
    }

    public Map<String,Object> approvalCount(){
        return Map.of("count",approvalRepo.countByStatus("PENDING"));
    }

    public String approve(Long id){return "approved";}
    public String reject(Long id){return "rejected";}

    // ================= ALERTS (3) =================

    public List<Map<String,Object>> alerts(){
        List<Map<String,Object>> l=new ArrayList<>();
        for(SystemAlert a:alertRepo.findAll()){
            Map<String,Object> m=new HashMap<>();
            m.put("id",a.getId());
            m.put("title",a.getTitle());
            m.put("severity",a.getSeverity());
            l.add(m);
        }
        return l;
    }

    public String alertAction(Long id){return "done";}

    // ================= SYSTEM (3) =================

    public String logout(){return "logged out";}
    public String updateSystemConfig(Map<String,Object> r){return "updated";}

    public Map<String,Object> search(String q){
        return Map.of("result",q);
    }
}