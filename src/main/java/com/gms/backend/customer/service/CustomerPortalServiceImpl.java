package com.gms.backend.customer.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service("customerPortalServiceImpl")
public class CustomerPortalServiceImpl implements CustomerPortalService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // Temporary storage for booking sessions in progress
    private final Map<Long, Map<String, Object>> bookingSessions = new ConcurrentHashMap<>();

    // ── HELPERS ──

    private String resolveEmail(String username) {
        if ("customer".equalsIgnoreCase(username)) {
            try {
                List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT email FROM customers WHERE id = 1 LIMIT 1");
                if (!rows.isEmpty()) return (String) rows.get(0).get("email");
            } catch (Exception e) {}
        }
        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                    "SELECT email FROM admin WHERE name = ? OR email = ? LIMIT 1", username, username);
            if (!rows.isEmpty()) {
                return (String) rows.get(0).get("email");
            }
        } catch (Exception e) {
            System.err.println("Error resolving email: " + e.getMessage());
        }
        return username;
    }

    private Long resolveCustomerId(String username) {
        if ("customer".equalsIgnoreCase(username)) return 1L;
        String email = resolveEmail(username);
        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                    "SELECT id FROM customers WHERE email = ? LIMIT 1", email);
            if (!rows.isEmpty()) {
                return ((Number) rows.get(0).get("id")).longValue();
            }
        } catch (Exception e) {
            System.err.println("Error resolving customer ID: " + e.getMessage());
        }
        return 1L; // Fallback so UI never breaks
    }

    private String resolveCustomerIdAsString(String username) {
        Long id = resolveCustomerId(username);
        return id != null ? String.valueOf(id) : null;
    }

    private String resolveCustomerName(String username) {
        if ("customer".equalsIgnoreCase(username)) {
            try {
                List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT full_name FROM customers WHERE id = 1 LIMIT 1");
                if (!rows.isEmpty()) return (String) rows.get(0).get("full_name");
            } catch (Exception e) {}
        }
        String email = resolveEmail(username);
        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                    "SELECT full_name FROM customers WHERE email = ? LIMIT 1", email);
            if (!rows.isEmpty()) {
                Object name = rows.get(0).get("full_name");
                return name != null ? name.toString() : null;
            }
        } catch (Exception e) {
            System.err.println("Error resolving customer name: " + e.getMessage());
        }
        return null;
    }

    // ── BOOKING ──

    @Override
    public List<Map<String, Object>> getBranches(String query) {
        try {
            String sql = "SELECT branch_id as id, branch_name as branchName, address as branchAddress, " +
                         "rating as branchRating, city as branchCity, pincode as branchZipCode FROM branch_master";
            List<Object> params = new ArrayList<>();
            if (query != null && !query.trim().isEmpty()) {
                sql += " WHERE branch_name LIKE ? OR city LIKE ?";
                params.add("%" + query.trim() + "%");
                params.add("%" + query.trim() + "%");
            }
            return jdbcTemplate.queryForList(sql, params.toArray());
        } catch (Exception e) {
            System.err.println("Error fetching branches: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public List<Map<String, Object>> getServices(Long branchId) {
        // If a branchId is given, fetch services from branch_master.services column
        if (branchId != null) {
            try {
                List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                        "SELECT services, labor_rate as laborRate FROM branch_master WHERE branch_id = ? LIMIT 1", branchId);
                if (!rows.isEmpty()) {
                    Object servicesObj = rows.get(0).get("services");
                    Double laborRate = rows.get(0).get("laborRate") instanceof Number
                            ? ((Number) rows.get(0).get("laborRate")).doubleValue() : 500.0;
                    if (servicesObj != null && !servicesObj.toString().isBlank()) {
                        String[] serviceNames = servicesObj.toString().split(",");
                        List<Map<String, Object>> result = new ArrayList<>();
                        for (int i = 0; i < serviceNames.length; i++) {
                            String name = serviceNames[i].trim();
                            if (!name.isEmpty()) {
                                Map<String, Object> service = new HashMap<>();
                                service.put("id", i + 1);
                                service.put("serviceName", name);
                                service.put("servicePrice", laborRate);
                                service.put("serviceDuration", "1h");
                                result.add(service);
                            }
                        }
                        if (!result.isEmpty()) return result;
                    }
                }
            } catch (Exception e) {
                System.err.println("Error fetching branch services: " + e.getMessage());
            }
        }
        // Fallback: generic services list
        List<Map<String, Object>> fallback = new ArrayList<>();
        String[][] defaults = {
            {"General Service", "1500", "2h"},
            {"Oil Change", "500", "45m"},
            {"Brake Inspection", "800", "1h"},
            {"Wheel Alignment", "600", "1h"},
            {"AC Service", "1200", "1.5h"},
            {"Car Wash & Detailing", "400", "1h"}
        };
        for (int i = 0; i < defaults.length; i++) {
            Map<String, Object> s = new HashMap<>();
            s.put("id", i + 1);
            s.put("serviceName", defaults[i][0]);
            s.put("servicePrice", Double.parseDouble(defaults[i][1]));
            s.put("serviceDuration", defaults[i][2]);
            fallback.add(s);
        }
        return fallback;
    }

    @Override
    public Map<String, Object> selectBranch(Map<String, Object> body) {
        Long bookingId = System.currentTimeMillis();
        Map<String, Object> session = new ConcurrentHashMap<>(body);
        session.put("id", bookingId);
        bookingSessions.put(bookingId, session);
        return session;
    }

    @Override
    public Map<String, Object> selectServices(Map<String, Object> body) {
        Long bookingId = Long.valueOf(body.get("bookingId").toString());
        Map<String, Object> session = bookingSessions.get(bookingId);
        if (session != null) {
            session.putAll(body);
        }
        return session != null ? session : body;
    }

    @Override
    public Map<String, Object> selectSlot(Map<String, Object> body) {
        Long bookingId = Long.valueOf(body.get("bookingId").toString());
        Map<String, Object> session = bookingSessions.get(bookingId);
        if (session != null) {
            session.putAll(body);
        }
        return session != null ? session : body;
    }

    @Override
    public Map<String, Object> confirmBooking(Map<String, Object> body) {
        Long bookingId = Long.valueOf(body.get("bookingId").toString());
        Map<String, Object> session = bookingSessions.remove(bookingId);
        if (session == null) {
            return Collections.singletonMap("status", "Booking session not found");
        }

        // On confirm, insert booking details into appointments table
        try {
            Long customerId = resolveCustomerId(session.get("username") != null ? session.get("username").toString() : "customer");
            
            // Resolve vehicle
            Long vehicleId = null;
            String vehicleName = "N/A";
            if (customerId != null) {
                List<Map<String, Object>> vehicles = jdbcTemplate.queryForList(
                        "SELECT id, CONCAT(make, ' ', model) as name FROM vehicles WHERE customer_id = ? LIMIT 1", customerId);
                if (!vehicles.isEmpty()) {
                    vehicleId = ((Number) vehicles.get(0).get("id")).longValue();
                    vehicleName = (String) vehicles.get(0).get("name");
                }
            }

            String serviceType = "General Service";
            if (session.get("serviceIds") != null) {
                serviceType = "Custom Package";
            }

            String dateStr = session.get("date") != null ? session.get("date").toString() : LocalDate.now().toString();
            String timeStr = session.get("time") != null ? session.get("time").toString() : "10:00:00";
            if (timeStr.length() == 5) timeStr += ":00"; // convert HH:mm to HH:mm:ss

            Long branchId = session.get("branchId") != null ? Long.valueOf(session.get("branchId").toString()) : null;
            String branchName = session.get("branchName") != null ? session.get("branchName").toString() : "Default Branch";

            jdbcTemplate.update(
                "INSERT INTO appointments (customer_id, vehicle_id, service_type, appointment_date, appointment_time, status, created_at, updated_at, branch_id, branch_name, vehicle_name, service) " +
                "VALUES (?, ?, ?, ?, ?, 'Scheduled', NOW(), NOW(), ?, ?, ?, ?)",
                customerId, vehicleId, serviceType, dateStr, timeStr, branchId, branchName, vehicleName, serviceType
            );

            session.put("status", "Confirmed");
            return session;
        } catch (Exception e) {
            System.err.println("Error saving booking appointment: " + e.getMessage());
            session.put("status", "Confirmed (Offline Mode)");
            return session;
        }
    }

    // ── DASHBOARD ──

    @Override
    public Map<String, Object> getDashboardSummary(String username) {
        Long customerId = resolveCustomerId(username);
        Map<String, Object> summary = new HashMap<>();
        
        if (customerId == null) {
            summary.put("loyaltyPoints", 0);
            summary.put("totalSpent", 0.0);
            summary.put("upcoming", 0);
            summary.put("activeJobs", 0);
            return summary;
        }

        try {
            // Loyalty points
            List<Map<String, Object>> customerRow = jdbcTemplate.queryForList(
                    "SELECT loyalty_points FROM customers WHERE id = ?", customerId);
            summary.put("loyaltyPoints", customerRow.isEmpty() ? 0 : customerRow.get(0).get("loyalty_points"));

            // Total spent
            List<Map<String, Object>> spentRow = jdbcTemplate.queryForList(
                    "SELECT SUM(total_amount) as total FROM invoices WHERE customer_id = ? AND payment_status = 'PAID'", customerId);
            Object total = spentRow.isEmpty() ? 0.0 : spentRow.get(0).get("total");
            summary.put("totalSpent", total != null ? ((Number) total).doubleValue() : 0.0);

            // Upcoming appointments
            List<Map<String, Object>> upcomingRow = jdbcTemplate.queryForList(
                    "SELECT COUNT(*) as count FROM appointments WHERE customer_id = ? AND appointment_date >= CURDATE() AND status != 'Cancelled'", customerId);
            summary.put("upcoming", upcomingRow.isEmpty() ? 0 : upcomingRow.get(0).get("count"));

            // Active jobs
            List<Map<String, Object>> activeRow = jdbcTemplate.queryForList(
                    "SELECT COUNT(*) as count FROM job_cards WHERE customer_id = ? AND status != 'Completed' AND status != 'Delivered'", customerId);
            summary.put("activeJobs", activeRow.isEmpty() ? 0 : activeRow.get(0).get("count"));

        } catch (Exception e) {
            System.err.println("Error getting dashboard summary: " + e.getMessage());
        }

        return summary;
    }

    @Override
    public List<Map<String, Object>> getSpendingHistory(String username) {
        Long customerId = resolveCustomerId(username);
        if (customerId == null) return Collections.emptyList();

        try {
            return jdbcTemplate.queryForList(
                    "SELECT DATE_FORMAT(invoice_date, '%b') as month, SUM(total_amount) as amount " +
                    "FROM invoices " +
                    "WHERE customer_id = ? AND payment_status = 'PAID' " +
                    "GROUP BY MONTH(invoice_date), DATE_FORMAT(invoice_date, '%b') " +
                    "ORDER BY MONTH(invoice_date)", customerId);
        } catch (Exception e) {
            System.err.println("Error getting spending history: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public List<Map<String, Object>> getServiceBreakdown(String username) {
        Long customerId = resolveCustomerId(username);
        if (customerId == null) return Collections.emptyList();

        try {
            return jdbcTemplate.queryForList(
                    "SELECT service_type as type, COUNT(*) as count " +
                    "FROM appointments " +
                    "WHERE customer_id = ? " +
                    "GROUP BY service_type", customerId);
        } catch (Exception e) {
            System.err.println("Error getting service breakdown: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public List<Map<String, Object>> getRecentServices(String username) {
        Long customerId = resolveCustomerId(username);
        if (customerId == null) return Collections.emptyList();

        try {
            return jdbcTemplate.queryForList(
                    "SELECT a.id, a.service as serviceName, a.appointment_date as date, a.status, " +
                    "COALESCE(i.total_amount, 0.0) as price " +
                    "FROM appointments a " +
                    "LEFT JOIN invoices i ON i.job_card_id = CAST(a.id AS CHAR) " +
                    "WHERE a.customer_id = ? " +
                    "ORDER BY a.appointment_date DESC " +
                    "LIMIT 5", customerId);
        } catch (Exception e) {
            System.err.println("Error getting recent services: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public List<Map<String, Object>> getUserVehicles(String username) {
        Long customerId = resolveCustomerId(username);
        if (customerId == null) return Collections.emptyList();

        try {
            return jdbcTemplate.queryForList(
                    "SELECT id, make, model, reg_no as number, year, vin FROM vehicles WHERE customer_id = ?", customerId);
        } catch (Exception e) {
            System.err.println("Error getting user vehicles: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public List<Map<String, Object>> getUserVehiclesById(Long customerId) {
        if (customerId == null) return Collections.emptyList();

        try {
            return jdbcTemplate.queryForList(
                    "SELECT id, make, model, reg_no as number, year, vin FROM vehicles WHERE customer_id = ?", customerId);
        } catch (Exception e) {
            System.err.println("Error getting user vehicles by ID: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public Map<String, Object> getUserProfile(String username) {
        Long customerId = resolveCustomerId(username);
        if (customerId == null) return Collections.emptyMap();
        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                    "SELECT full_name as name, email, phone_number as phone FROM customers WHERE id = ? LIMIT 1", customerId);
            return rows.isEmpty() ? Collections.emptyMap() : rows.get(0);
        } catch (Exception e) {
            System.err.println("Error getting user profile: " + e.getMessage());
            return Collections.emptyMap();
        }
    }

    @Override
    public List<Map<String, Object>> getNotifications(String username) {
        Map<String, Object> user = getCustomerUser(username);
        if (user == null) return Collections.emptyList();
        Long userId = ((Number) user.get("id")).longValue();

        try {
            return jdbcTemplate.queryForList(
                    "SELECT message, created_at as time FROM notifications WHERE user_id = ? ORDER BY created_at DESC LIMIT 10", userId);
        } catch (Exception e) {
            System.err.println("Error getting notifications: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    private Map<String, Object> getCustomerUser(String username) {
        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                    "SELECT * FROM admin WHERE name = ? OR email = ? LIMIT 1", username, username);
            if (!rows.isEmpty()) return rows.get(0);
        } catch (Exception e) {
            System.err.println("Error finding customer user: " + e.getMessage());
        }
        return null;
    }

    // ── REVIEWS & TICKETS ──

    @Override
    public List<Map<String, Object>> getReviews(Long customerId) {
        try {
            return jdbcTemplate.queryForList(
                    "SELECT id, overall_rating as rating, comments, feedback_date as date, service_name as serviceName " +
                    "FROM customer_feedback WHERE customer_id = ? ORDER BY created_at DESC", customerId);
        } catch (Exception e) {
            System.err.println("Error getting reviews: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public Map<String, Object> submitReview(Map<String, Object> reviewData) {
        try {
            Long customerId = Long.valueOf(reviewData.get("customerId").toString());
            String comments = reviewData.get("comments") != null ? reviewData.get("comments").toString() : "";
            int overall = reviewData.get("overallRating") != null ? Integer.parseInt(reviewData.get("overallRating").toString()) : 5;
            int advisor = reviewData.get("advisorRating") != null ? Integer.parseInt(reviewData.get("advisorRating").toString()) : 5;
            int tech = reviewData.get("mechanicRating") != null ? Integer.parseInt(reviewData.get("mechanicRating").toString()) : 5;
            String branch = reviewData.get("branchName") != null ? reviewData.get("branchName").toString() : "Default Branch";
            String serviceName = reviewData.get("serviceName") != null ? reviewData.get("serviceName").toString() : "General Maintenance";

            // Find assigned mechanic from job cards
            String assignedMechanic = "Unknown";
            try {
                List<Map<String, Object>> jobCards = jdbcTemplate.queryForList(
                    "SELECT mechanic_name FROM job_cards WHERE customer_id = ? AND service_requirements LIKE ? AND mechanic_name IS NOT NULL ORDER BY completed_on DESC LIMIT 1",
                    customerId, "%" + serviceName + "%"
                );
                if (!jobCards.isEmpty() && jobCards.get(0).get("mechanic_name") != null) {
                    assignedMechanic = (String) jobCards.get(0).get("mechanic_name");
                }
            } catch (Exception e) {
                System.err.println("Error finding mechanic for review: " + e.getMessage());
            }

            final String mechanicNameFinal = assignedMechanic;
            org.springframework.jdbc.support.KeyHolder keyHolder = new org.springframework.jdbc.support.GeneratedKeyHolder();
            
            jdbcTemplate.update(new org.springframework.jdbc.core.PreparedStatementCreator() {
                @Override
                public java.sql.PreparedStatement createPreparedStatement(java.sql.Connection connection) throws java.sql.SQLException {
                    java.sql.PreparedStatement ps = connection.prepareStatement(
                        "INSERT INTO customer_feedback (customer_id, overall_rating, advisor_rating, mechanic_rating, comments, branch_name, service_name, feedback_date, created_at, mechanic_name) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, CURDATE(), NOW(), ?)",
                        java.sql.Statement.RETURN_GENERATED_KEYS);
                    ps.setLong(1, customerId);
                    ps.setInt(2, overall);
                    ps.setInt(3, advisor);
                    ps.setInt(4, tech);
                    ps.setString(5, comments);
                    ps.setString(6, branch);
                    ps.setString(7, serviceName);
                    ps.setString(8, mechanicNameFinal);
                    return ps;
                }
            }, keyHolder);
            
            if (keyHolder.getKey() != null) {
                reviewData.put("id", keyHolder.getKey().longValue());
            }
            reviewData.put("date", new java.util.Date().toString());
            return reviewData;
        } catch (Exception e) {
            System.err.println("Error submitting review: " + e.getMessage());
            return reviewData;
        }
    }

    @Override
    public List<Map<String, Object>> getTickets(Long customerId) {
        try {
            return jdbcTemplate.queryForList(
                    "SELECT complaint_id as id, complaint_number as ticketId, category as type, description, status, filed_on as dateCreated " +
                    "FROM register_complaint WHERE customer_id = ? ORDER BY filed_on DESC", customerId);
        } catch (Exception e) {
            System.err.println("Error getting tickets: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public Map<String, Object> getTicketById(Long id) {
        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                    "SELECT complaint_id as id, complaint_number as ticketId, category as type, description, status, filed_on as dateCreated " +
                    "FROM register_complaint WHERE complaint_id = ?", String.valueOf(id));
            return rows.isEmpty() ? Collections.emptyMap() : rows.get(0);
        } catch (Exception e) {
            System.err.println("Error getting ticket by ID: " + e.getMessage());
            return Collections.emptyMap();
        }
    }

    @Override
    public Map<String, Object> createTicket(Map<String, Object> ticketData) {
        try {
            Long customerId = Long.valueOf(ticketData.get("customerId").toString());
            String type = ticketData.get("issueType") != null ? ticketData.get("issueType").toString() 
                        : ticketData.get("type") != null ? ticketData.get("type").toString() : "General Query";
            String desc = ticketData.get("description") != null ? ticketData.get("description").toString() : "";
            String displayId = "TCK-" + System.currentTimeMillis();

            org.springframework.jdbc.support.KeyHolder keyHolder = new org.springframework.jdbc.support.GeneratedKeyHolder();
            
            jdbcTemplate.update(new org.springframework.jdbc.core.PreparedStatementCreator() {
                @Override
                public java.sql.PreparedStatement createPreparedStatement(java.sql.Connection connection) throws java.sql.SQLException {
                    java.sql.PreparedStatement ps = connection.prepareStatement(
                        "INSERT INTO register_complaint (complaint_id, customer_id, customer_name, category, description, status, complaint_number, filed_on, complaint_type) " +
                        "VALUES (?, ?, 'Customer', ?, ?, 'Open', ?, CURDATE(), ?)",
                        java.sql.Statement.RETURN_GENERATED_KEYS);
                    ps.setString(1, "CMP-" + System.currentTimeMillis());
                    ps.setLong(2, customerId);
                    ps.setString(3, type);
                    ps.setString(4, desc);
                    ps.setString(5, displayId);
                    ps.setString(6, type);
                    return ps;
                }
            }, keyHolder);
            
            if (keyHolder.getKey() != null) {
                ticketData.put("id", keyHolder.getKey().longValue());
            }
            ticketData.put("ticketId", displayId);
            ticketData.put("status", "Open");
            ticketData.put("type", type); // Needed for UI to match getTickets format
            ticketData.put("dateCreated", new java.util.Date().toString());
            return ticketData;
        } catch (Exception e) {
            System.err.println("Error creating ticket: " + e.getMessage());
            return ticketData;
        }
    }

    @Override
    public Map<String, Object> updateTicket(Long id, Map<String, Object> ticketData) {
        try {
            String status = ticketData.get("status") != null ? ticketData.get("status").toString() : "Open";
            jdbcTemplate.update(
                "UPDATE register_complaint SET status = ? WHERE complaint_id = ?", status, String.valueOf(id));
            return ticketData;
        } catch (Exception e) {
            System.err.println("Error updating ticket: " + e.getMessage());
            return ticketData;
        }
    }

    @Override
    public void deleteTicket(Long id) {
        try {
            jdbcTemplate.update("DELETE FROM register_complaint WHERE complaint_id = ?", String.valueOf(id));
        } catch (Exception e) {
            System.err.println("Error deleting ticket: " + e.getMessage());
        }
    }

    // ── JOBS ──

    @Override
    public List<Map<String, Object>> getJobs(String username) {
        String customerId = resolveCustomerIdAsString(username);
        String customerName = resolveCustomerName(username);

        try {
            if (customerId != null || customerName != null) {
                return jdbcTemplate.queryForList(
                        "SELECT id, job_card_id AS jobNo, " +
                        "vehicle_details AS vehicle, " +
                        "customer_name AS customer, " +
                        "mechanic_name AS mechanic, " +
                        "service_requirements AS services, " +
                        "customer_complaints AS complaints, " +
                        "status, priority, progress, " +
                        "expected_time AS expectedTime, " +
                        "created_at AS date " +
                        "FROM job_cards " +
                        "WHERE customer_id = ? OR customer_name = ? " +
                        "ORDER BY created_at DESC",
                        customerId != null ? customerId : "-1",
                        customerName != null ? customerName : "");
            } else {
                // For default 'customer' login with no matched DB customer, return all jobs for demo UI
                return jdbcTemplate.queryForList(
                        "SELECT id, job_card_id AS jobNo, " +
                        "vehicle_details AS vehicle, " +
                        "customer_name AS customer, " +
                        "mechanic_name AS mechanic, " +
                        "service_requirements AS services, " +
                        "customer_complaints AS complaints, " +
                        "status, priority, progress, " +
                        "expected_time AS expectedTime, " +
                        "created_at AS date " +
                        "FROM job_cards " +
                        "ORDER BY created_at DESC"
                );
            }
        } catch (Exception e) {
            System.err.println("Error getting jobs: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public Map<String, Object> getJobById(Long id) {
        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                    "SELECT id, job_card_id AS jobNo, " +
                    "vehicle_details AS vehicle, " +
                    "customer_name AS customer, " +
                    "mechanic_name AS mechanic, " +
                    "service_requirements AS services, " +
                    "customer_complaints AS complaints, " +
                    "status, priority, progress, " +
                    "expected_time AS expectedTime, " +
                    "created_at AS date " +
                    "FROM job_cards WHERE id = ?", id);
            return rows.isEmpty() ? Collections.emptyMap() : rows.get(0);
        } catch (Exception e) {
            System.err.println("Error getting job by ID: " + e.getMessage());
            return Collections.emptyMap();
        }
    }

    // ── INVOICES ──

    @Override
    public List<Map<String, Object>> getInvoices(String username) {
        Long customerId = resolveCustomerId(username);
        if (customerId == null) return Collections.emptyList();

        try {
            return jdbcTemplate.queryForList(
                    "SELECT id, invoice_id as invoiceNo, total_amount as amount, paid_amount as paid, " +
                    "payment_status as status, invoice_date as date, vehicle_name as vehicle, vehicle_number as vehicleNo " +
                    "FROM invoices WHERE customer_id = ? ORDER BY invoice_date DESC", customerId);
        } catch (Exception e) {
            System.err.println("Error getting invoices: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public Map<String, Object> getInvoicesSummary(String username) {
        Long customerId = resolveCustomerId(username);
        Map<String, Object> summary = new HashMap<>();

        if (customerId == null) {
            summary.put("totalOutstanding", 0.0);
            summary.put("totalPaid", 0.0);
            summary.put("totalInvoiced", 0.0);
            return summary;
        }

        try {
            List<Map<String, Object>> totalRow = jdbcTemplate.queryForList(
                    "SELECT SUM(total_amount) as total FROM invoices WHERE customer_id = ?", customerId);
            List<Map<String, Object>> paidRow = jdbcTemplate.queryForList(
                    "SELECT SUM(total_amount) as total FROM invoices WHERE customer_id = ? AND payment_status = 'PAID'", customerId);

            double totalAmt = totalRow.isEmpty() || totalRow.get(0).get("total") == null ? 0.0 : ((Number) totalRow.get(0).get("total")).doubleValue();
            double paidAmt = paidRow.isEmpty() || paidRow.get(0).get("total") == null ? 0.0 : ((Number) paidRow.get(0).get("total")).doubleValue();

            summary.put("totalOutstanding", totalAmt - paidAmt);
            summary.put("totalPaid", paidAmt);
            summary.put("totalInvoiced", totalAmt);
        } catch (Exception e) {
            System.err.println("Error fetching invoice summary: " + e.getMessage());
        }

        return summary;
    }

    @Override
    public List<Map<String, Object>> getInvoiceStatement(String username) {
        Long customerId = resolveCustomerId(username);
        if (customerId == null) return Collections.emptyList();

        try {
            return jdbcTemplate.queryForList(
                    "SELECT payment_date as date, payment_method as description, paid_amount as amount, invoice_number as reference " +
                    "FROM invoices WHERE customer_id = ? AND payment_status = 'PAID' ORDER BY payment_date DESC", customerId);
        } catch (Exception e) {
            System.err.println("Error fetching invoice statement: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public Map<String, Object> payInvoice(Long id, String paymentMethod) {
        try {
            jdbcTemplate.update(
                "UPDATE invoices SET payment_status = 'PAID', paid_amount = total_amount, payment_method = ?, payment_date = CURDATE() WHERE id = ?",
                paymentMethod, id);
            return jdbcTemplate.queryForMap("SELECT * FROM invoices WHERE id = ?", id);
        } catch (Exception e) {
            System.err.println("Error paying invoice: " + e.getMessage());
            return Collections.singletonMap("status", "Failed to pay invoice");
        }
    }

    // ── PROFILE ──

    @Override
    public Map<String, Object> getProfile(Long id) {
        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                    "SELECT id, full_name as name, email, phone_number as phone, address, customer_type as type, loyalty_points as loyaltyPoints, two_factor_enabled as twoFactorEnabled " +
                    "FROM customers WHERE id = ?", id);
            return rows.isEmpty() ? Collections.emptyMap() : rows.get(0);
        } catch (Exception e) {
            System.err.println("Error getting customer profile: " + e.getMessage());
            return Collections.emptyMap();
        }
    }

    @Override
    public Map<String, Object> updateProfile(Long id, Map<String, Object> data) {
        try {
            String name = data.get("name") != null ? data.get("name").toString() : "";
            String phone = data.get("phone") != null ? data.get("phone").toString() : "";
            String address = data.get("address") != null ? data.get("address").toString() : "";

            jdbcTemplate.update(
                "UPDATE customers SET full_name = ?, phone_number = ?, address = ?, updated_at = NOW() WHERE id = ?",
                name, phone, address, id);
            return getProfile(id);
        } catch (Exception e) {
            System.err.println("Error updating customer profile: " + e.getMessage());
            return data;
        }
    }

    @Override
    public Map<String, Object> changePassword(Long id, Map<String, Object> data) {
        try {
            String newPassword = data.get("newPassword") != null ? data.get("newPassword").toString() : "";
            // Retrieve customer email to match with admin table
            List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT email FROM customers WHERE id = ?", id);
            if (!rows.isEmpty()) {
                String email = (String) rows.get(0).get("email");
                jdbcTemplate.update(
                    "UPDATE admin SET password_hash = ?, updated_at = NOW() WHERE email = ?", newPassword, email);
            }
            return Collections.singletonMap("status", "Password updated successfully");
        } catch (Exception e) {
            System.err.println("Error updating password: " + e.getMessage());
            return Collections.singletonMap("status", "Password update failed");
        }
    }

    @Override
    public Map<String, Object> toggleTwoFactor(String username, boolean enabled) {
        String email = resolveEmail(username);
        try {
            jdbcTemplate.update(
                "UPDATE customers SET two_factor_enabled = ?, updated_at = NOW() WHERE email = ?", enabled, email);
            jdbcTemplate.update(
                "UPDATE admin SET mfa_enabled = ?, updated_at = NOW() WHERE email = ?", enabled ? 1 : 0, email);
            return Collections.singletonMap("twoFactorEnabled", enabled);
        } catch (Exception e) {
            System.err.println("Error toggling two factor: " + e.getMessage());
            return Collections.singletonMap("twoFactorEnabled", false);
        }
    }

    // Reports Implementation
    @Override
    public List<Map<String, Object>> getServiceHistory(String username, int months) {
        Long customerId = resolveCustomerId(username);
        if (customerId == null) return Collections.emptyList();
        try {
            return jdbcTemplate.queryForList(
                "SELECT a.id, a.appointment_date as date, COALESCE(a.service, a.service_type) as serviceName, " +
                "COALESCE(a.branch_name, 'Main Branch') as branch, COALESCE(i.total_amount, 0.0) as amount, " +
                "COALESCE(r.overall_rating, 0) as rating " +
                "FROM appointments a " +
                "LEFT JOIN invoices i ON i.job_card_id = CAST(a.id AS CHAR) " +
                "LEFT JOIN reviews r ON r.customer_id = a.customer_id AND r.service_name = a.service " +
                "WHERE a.customer_id = ? AND a.appointment_date >= DATE_SUB(CURDATE(), INTERVAL ? MONTH) " +
                "ORDER BY a.appointment_date DESC",
                customerId, months
            );
        } catch (Exception e) {
            System.err.println("Error getting service history: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public List<Map<String, Object>> getMonthlySpending(String username, int months) {
        Long customerId = resolveCustomerId(username);
        if (customerId == null) return Collections.emptyList();
        try {
            return jdbcTemplate.queryForList(
                "SELECT DATE_FORMAT(invoice_date, '%b') as month, SUM(total_amount) as amount " +
                "FROM invoices " +
                "WHERE customer_id = ? AND payment_status = 'PAID' AND invoice_date >= DATE_SUB(CURDATE(), INTERVAL ? MONTH) " +
                "GROUP BY MONTH(invoice_date), DATE_FORMAT(invoice_date, '%b') " +
                "ORDER BY MONTH(invoice_date) ASC",
                customerId, months
            );
        } catch (Exception e) {
            System.err.println("Error getting monthly spending: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public void deleteServiceHistory(Long id) {
        try {
            jdbcTemplate.update("DELETE FROM appointments WHERE id = ?", id);
        } catch (Exception e) {
            System.err.println("Error deleting service history: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> updateServiceHistory(Long id, Map<String, Object> data) {
        try {
            String serviceName = (String) data.get("serviceName");
            String branchName = (String) data.get("branch");
            jdbcTemplate.update(
                "UPDATE appointments SET service = ?, branch_name = ?, updated_at = NOW() WHERE id = ?",
                serviceName, branchName, id
            );
            Double amount = data.get("amount") != null ? ((Number) data.get("amount")).doubleValue() : null;
            if (amount != null) {
                jdbcTemplate.update(
                    "UPDATE invoices SET total_amount = ? WHERE job_card_id = CAST(? AS CHAR)",
                    amount, id
                );
            }
        } catch (Exception e) {
            System.err.println("Error updating service history: " + e.getMessage());
        }
        return data;
    }

    @Override
    public Map<String, Object> updateServiceRating(Long id, int rating) {
        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT customer_id, service, branch_name FROM appointments WHERE id = ?", id);
            if (!rows.isEmpty()) {
                Long customerId = ((Number) rows.get(0).get("customer_id")).longValue();
                String serviceName = (String) rows.get(0).get("service");
                String branchName = (String) rows.get(0).get("branch_name");
                
                // Find assigned mechanic from job cards
                String assignedMechanic = "Unknown";
                try {
                    List<Map<String, Object>> jobCards = jdbcTemplate.queryForList(
                        "SELECT mechanic_name FROM job_cards WHERE customer_id = ? AND service_requirements LIKE ? AND mechanic_name IS NOT NULL ORDER BY completed_on DESC LIMIT 1",
                        customerId, "%" + serviceName + "%"
                    );
                    if (!jobCards.isEmpty() && jobCards.get(0).get("mechanic_name") != null) {
                        assignedMechanic = (String) jobCards.get(0).get("mechanic_name");
                    }
                } catch (Exception e) {
                    System.err.println("Error finding mechanic for updateServiceRating: " + e.getMessage());
                }
                
                int updated = jdbcTemplate.update(
                    "UPDATE reviews SET overall_rating = ?, mechanic_name = ? WHERE customer_id = ? AND service_name = ?",
                    rating, assignedMechanic, customerId, serviceName
                );
                if (updated == 0) {
                    jdbcTemplate.update(
                        "INSERT INTO reviews (customer_id, overall_rating, advisor_rating, mechanic_rating, comments, branch_name, service_name, feedback_date, created_at, mechanic_name) " +
                        "VALUES (?, ?, 5, 5, 'Rated from reports page', ?, ?, CURDATE(), NOW(), ?)",
                        customerId, rating, branchName, serviceName, assignedMechanic
                    );
                }
            }
        } catch (Exception e) {
            System.err.println("Error updating service rating: " + e.getMessage());
        }
        return Collections.singletonMap("rating", rating);
    }

    @Override
    public Map<String, Object> getReceiptDetails(Long id) {
        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT i.id, i.invoice_id as invoiceNo, i.total_amount as amount, i.payment_status as status, i.invoice_date as date " +
                "FROM invoices i WHERE i.job_card_id = CAST(? AS CHAR) LIMIT 1", id);
            return rows.isEmpty() ? Collections.emptyMap() : rows.get(0);
        } catch (Exception e) {
            System.err.println("Error getting receipt details: " + e.getMessage());
            return Collections.emptyMap();
        }
    }
}
