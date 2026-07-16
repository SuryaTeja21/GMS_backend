package com.gms.backend.customer.service;

import java.util.List;
import java.util.Map;

public interface CustomerPortalService {
    
    // Booking
    List<Map<String, Object>> getBranches(String query);
    List<Map<String, Object>> getServices(Long branchId);
    Map<String, Object> selectBranch(Map<String, Object> body);
    Map<String, Object> selectServices(Map<String, Object> body);
    Map<String, Object> selectSlot(Map<String, Object> body);
    Map<String, Object> confirmBooking(Map<String, Object> body);

    // Dashboard
    Map<String, Object> getDashboardSummary(String username);
    List<Map<String, Object>> getSpendingHistory(String username);
    List<Map<String, Object>> getServiceBreakdown(String username);
    List<Map<String, Object>> getRecentServices(String username);
    List<Map<String, Object>> getUserVehicles(String username);
    List<Map<String, Object>> getUserVehiclesById(Long customerId);
    Map<String, Object> getUserProfile(String username);
    List<Map<String, Object>> getNotifications(String username);

    // Reviews & Tickets
    List<Map<String, Object>> getReviews(Long customerId);
    Map<String, Object> submitReview(Map<String, Object> reviewData);
    List<Map<String, Object>> getTickets(Long customerId);
    Map<String, Object> getTicketById(Long id);
    Map<String, Object> createTicket(Map<String, Object> ticketData);
    Map<String, Object> updateTicket(Long id, Map<String, Object> ticketData);
    void deleteTicket(Long id);

    // Jobs
    List<Map<String, Object>> getJobs(String username);
    Map<String, Object> getJobById(Long id);

    // Invoices
    List<Map<String, Object>> getInvoices(String username);
    Map<String, Object> getInvoicesSummary(String username);
    List<Map<String, Object>> getInvoiceStatement(String username);
    Map<String, Object> payInvoice(Long id, String paymentMethod);

    // Profile
    Map<String, Object> getProfile(Long id);
    Map<String, Object> updateProfile(Long id, Map<String, Object> data);
    Map<String, Object> changePassword(Long id, Map<String, Object> data);
    Map<String, Object> toggleTwoFactor(String username, boolean enabled);

    // Reports
    List<Map<String, Object>> getServiceHistory(String username, int months);
    List<Map<String, Object>> getMonthlySpending(String username, int months);
    void deleteServiceHistory(Long id);
    Map<String, Object> updateServiceHistory(Long id, Map<String, Object> data);
    Map<String, Object> updateServiceRating(Long id, int rating);
    Map<String, Object> getReceiptDetails(Long id);
}
