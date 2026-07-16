package com.gms.backend.customer.controller;

import com.gms.backend.customer.service.CustomerPortalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@RestController
@RequestMapping("/api/customer")
public class CustomerPortalController {

    @Autowired
    private CustomerPortalService service;

    private String getUsername() {
        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            return SecurityContextHolder.getContext().getAuthentication().getName();
        }
        return "customer";
    }

    @Autowired
    private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    @GetMapping("/testdb")
    public ResponseEntity<Map<String, Object>> testDb() {
        Map<String, Object> result = new HashMap<>();
        try {
            result.put("reviews_schema", jdbcTemplate.queryForList("SHOW COLUMNS FROM reviews"));
            result.put("reviews_data", jdbcTemplate.queryForList("SELECT * FROM reviews LIMIT 5"));
            result.put("tickets_schema", jdbcTemplate.queryForList("SHOW COLUMNS FROM support_tickets"));
            result.put("tickets_data", jdbcTemplate.queryForList("SELECT * FROM support_tickets LIMIT 5"));
        } catch (Exception e) {
            result.put("error", e.getMessage());
        }
        return ResponseEntity.ok(result);
    }

    // ── BOOKING ──

    @GetMapping("/gms/branches")
    public ResponseEntity<List<Map<String, Object>>> getBranches(@RequestParam(required = false) String query) {
        return ResponseEntity.ok(service.getBranches(query));
    }

    @GetMapping("/gms/services")
    public ResponseEntity<List<Map<String, Object>>> getServices(
            @RequestParam(required = false) Long branchId) {
        return ResponseEntity.ok(service.getServices(branchId));
    }

    @PostMapping("/gms/booking/select-branch")
    public ResponseEntity<Map<String, Object>> selectBranch(@RequestBody Map<String, Object> body) {
        Map<String, Object> req = new HashMap<>(body);
        req.put("username", getUsername());
        return ResponseEntity.ok(service.selectBranch(req));
    }

    @PostMapping("/gms/booking/select-services")
    public ResponseEntity<Map<String, Object>> selectServices(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(service.selectServices(body));
    }

    @PostMapping("/gms/booking/select-slot")
    public ResponseEntity<Map<String, Object>> selectSlot(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(service.selectSlot(body));
    }

    @PostMapping("/gms/booking/confirm")
    public ResponseEntity<Map<String, Object>> confirmBooking(@RequestBody Map<String, Object> body) {
        Map<String, Object> req = new HashMap<>(body);
        req.put("username", getUsername());
        return ResponseEntity.ok(service.confirmBooking(req));
    }

    // ── DASHBOARD ──

    @GetMapping("/dashboard/summary")
    public ResponseEntity<Map<String, Object>> getDashboardSummary() {
        return ResponseEntity.ok(service.getDashboardSummary(getUsername()));
    }

    @GetMapping("/dashboard/spending-history")
    public ResponseEntity<List<Map<String, Object>>> getSpendingHistory() {
        return ResponseEntity.ok(service.getSpendingHistory(getUsername()));
    }

    @GetMapping("/dashboard/service-breakdown")
    public ResponseEntity<List<Map<String, Object>>> getServiceBreakdown() {
        return ResponseEntity.ok(service.getServiceBreakdown(getUsername()));
    }

    @GetMapping("/services/recent")
    public ResponseEntity<List<Map<String, Object>>> getRecentServices() {
        return ResponseEntity.ok(service.getRecentServices(getUsername()));
    }

    @GetMapping("/user/vehicles")
    public ResponseEntity<List<Map<String, Object>>> getUserVehicles() {
        return ResponseEntity.ok(service.getUserVehicles(getUsername()));
    }

    @GetMapping("/user/vehicles/{id}")
    public ResponseEntity<List<Map<String, Object>>> getUserVehiclesById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getUserVehiclesById(id));
    }

    @GetMapping("/user/profile")
    public ResponseEntity<Map<String, Object>> getUserProfile() {
        return ResponseEntity.ok(service.getUserProfile(getUsername()));
    }

    @GetMapping("/notifications")
    public ResponseEntity<List<Map<String, Object>>> getNotifications() {
        return ResponseEntity.ok(service.getNotifications(getUsername()));
    }

    // ── REVIEWS & SUPPORT TICKETS ──

    @GetMapping("/reviews")
    public ResponseEntity<List<Map<String, Object>>> getReviews(@RequestParam Long customerId) {
        return ResponseEntity.ok(service.getReviews(customerId));
    }

    @PostMapping("/reviews")
    public ResponseEntity<Map<String, Object>> submitReview(@RequestBody Map<String, Object> reviewData) {
        return ResponseEntity.ok(service.submitReview(reviewData));
    }

    @GetMapping("/tickets")
    public ResponseEntity<List<Map<String, Object>>> getTickets(@RequestParam Long customerId) {
        return ResponseEntity.ok(service.getTickets(customerId));
    }

    @GetMapping("/tickets/{id}")
    public ResponseEntity<Map<String, Object>> getTicketById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getTicketById(id));
    }

    @PostMapping("/tickets")
    public ResponseEntity<Map<String, Object>> createTicket(@RequestBody Map<String, Object> ticketData) {
        return ResponseEntity.ok(service.createTicket(ticketData));
    }

    @PutMapping("/tickets/{id}")
    public ResponseEntity<Map<String, Object>> updateTicket(@PathVariable Long id, @RequestBody Map<String, Object> ticketData) {
        return ResponseEntity.ok(service.updateTicket(id, ticketData));
    }

    @DeleteMapping("/tickets/{id}")
    public ResponseEntity<Void> deleteTicket(@PathVariable Long id) {
        service.deleteTicket(id);
        return ResponseEntity.ok().build();
    }

    // ── JOBS ──

    @GetMapping("/jobs")
    public ResponseEntity<List<Map<String, Object>>> getJobs() {
        return ResponseEntity.ok(service.getJobs(getUsername()));
    }

    @GetMapping("/jobs/{id}")
    public ResponseEntity<Map<String, Object>> getJobById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getJobById(id));
    }

    // ── INVOICES ──

    @GetMapping("/invoices")
    public ResponseEntity<List<Map<String, Object>>> getInvoices() {
        return ResponseEntity.ok(service.getInvoices(getUsername()));
    }

    @GetMapping("/invoices/summary")
    public ResponseEntity<Map<String, Object>> getInvoicesSummary() {
        return ResponseEntity.ok(service.getInvoicesSummary(getUsername()));
    }

    @GetMapping("/invoices/statement")
    public ResponseEntity<List<Map<String, Object>>> getInvoiceStatement() {
        return ResponseEntity.ok(service.getInvoiceStatement(getUsername()));
    }

    @GetMapping("/invoices/{id}/download")
    public ResponseEntity<Map<String, Object>> getInvoiceDownload(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        response.put("invoiceId", id);
        response.put("downloadUrl", "/api/invoices/" + id + "/pdf");
        response.put("status", "Available");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/invoices/{id}/pay")
    public ResponseEntity<Map<String, Object>> payInvoice(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        String paymentMethod = body.get("paymentMethod") != null ? body.get("paymentMethod").toString() : "Card";
        return ResponseEntity.ok(service.payInvoice(id, paymentMethod));
    }

    // ── PROFILE ──

    @GetMapping("/profile/{id}")
    public ResponseEntity<Map<String, Object>> getProfile(@PathVariable Long id) {
        return ResponseEntity.ok(service.getProfile(id));
    }

    @PutMapping("/profile/{id}")
    public ResponseEntity<Map<String, Object>> updateProfile(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        return ResponseEntity.ok(service.updateProfile(id, data));
    }

    @PutMapping("/profile/change-password/{id}")
    public ResponseEntity<Map<String, Object>> changePassword(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        return ResponseEntity.ok(service.changePassword(id, data));
    }

    @PutMapping("/profile/two-factor")
    public ResponseEntity<Map<String, Object>> toggleTwoFactor(@RequestParam boolean enabled) {
        return ResponseEntity.ok(service.toggleTwoFactor(getUsername(), enabled));
    }

    @PostMapping("/profile/upload-image")
    public ResponseEntity<Map<String, Object>> uploadProfileImage(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "Success");
        response.put("imageUrl", "/uploads/profile_" + System.currentTimeMillis() + "_" + file.getOriginalFilename());
        return ResponseEntity.ok(response);
    }

    // ── REPORTS ──

    @GetMapping("/reports/service-history")
    public ResponseEntity<List<Map<String, Object>>> getServiceHistory(@RequestParam(defaultValue = "6") int months) {
        return ResponseEntity.ok(service.getServiceHistory(getUsername(), months));
    }

    @GetMapping("/reports/monthly-spending")
    public ResponseEntity<List<Map<String, Object>>> getMonthlySpending(@RequestParam(defaultValue = "6") int months) {
        return ResponseEntity.ok(service.getMonthlySpending(getUsername(), months));
    }

    @DeleteMapping("/reports/service-history/{id}")
    public ResponseEntity<Void> deleteServiceHistory(@PathVariable Long id) {
        service.deleteServiceHistory(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/reports/service-history/{id}")
    public ResponseEntity<Map<String, Object>> updateServiceHistory(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        return ResponseEntity.ok(service.updateServiceHistory(id, data));
    }

    @PutMapping("/reports/service-history/{id}/rating")
    public ResponseEntity<Map<String, Object>> updateServiceRating(@PathVariable Long id, @RequestParam int rating) {
        return ResponseEntity.ok(service.updateServiceRating(id, rating));
    }

    @GetMapping("/reports/receipt/{id}")
    public ResponseEntity<Map<String, Object>> getReceipt(@PathVariable Long id) {
        return ResponseEntity.ok(service.getReceiptDetails(id));
    }
}
