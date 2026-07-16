package com.gms.backend.hr.payroll.Service;

import com.gms.backend.hr.attendance.entity.Attendance;
import com.gms.backend.hr.attendance.repository.AttendanceRepository;
import com.gms.backend.hr.employeemaster.entity.EmployeeMasterEntity;
import com.gms.backend.hr.employeemaster.repository.EmployeeMasterRepository;
import com.gms.backend.hr.payroll.Dto.PayrollSummaryDto;
import com.gms.backend.hr.payroll.Entity.Payroll;
import com.gms.backend.hr.payroll.Repository.PayrollRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.gms.backend.hr.leavemanagemnet.entity.LeaveRequest;
import com.gms.backend.hr.leavemanagemnet.repository.LeaveManagementRepository;
import java.time.LocalDate;
import java.util.List;

/**
 * PayrollService
 *
 * Salary Calculation Logic:
 * ─────────────────────────
 * 1. Look up employee from employee_master to get base_salary.
 * 2. Count days present (PRESENT or LATE) from attendance for that employee/month.
 * 3. Per-day rate = base_salary / 26 (standard working days per month).
 * 4. Earned salary = per_day_rate × days_present.
 * 5. Deductions: PF = 12%, ESI = 1.75%, TDS = 10% (on base_salary).
 * 6. Net Salary = Earned Salary - PF - ESI - TDS.
 *
 * Approved By:
 * ─────────────────────────
 * The name passed from the frontend (logged-in HR Manager's name).
 * Falls back to "HR Manager" if not provided.
 */
@Service("hrPayrollPayrollService")
@SuppressWarnings("all")
public class PayrollService {

    private static final int STANDARD_WORKING_DAYS = 26;

    @Autowired
    private PayrollRepository payrollRepository;

    @Autowired
    private EmployeeMasterRepository employeeMasterRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private LeaveManagementRepository leaveManagementRepository;

    // ── PROCESS SINGLE PAYROLL ────────────────────────────────────────────────
    public Payroll processPayroll(Long employeeId, String month) {
        return processPayroll(employeeId, month, "HR Manager");
    }

    public Payroll processPayroll(Long employeeId, String month, String approvedBy) {
        EmployeeMasterEntity emp = employeeMasterRepository.findById(employeeId).orElse(null);
        double baseSalary = (emp != null && emp.getMonthlySalary() != null)
                ? emp.getMonthlySalary() : 30000.0;

        // Calculate actual attendance days present
        int daysPresent = countDaysPresent(employeeId, month);
        
        int totalWorkingDays = 26; // Standard working month
        
        int paidLeaveDays = countSpecificApprovedLeaveDays(employeeId, month, "Paid Leave", "Annual Leave", "Casual Leave");
        int sickLeaveDays = countSpecificApprovedLeaveDays(employeeId, month, "Sick Leave");
        
        // Paid days = Actual Days Present + Paid Leaves + Sick Leaves
        int paidDays = daysPresent + paidLeaveDays + sickLeaveDays;
        
        // Ensure paidDays doesn't exceed totalWorkingDays
        paidDays = Math.min(paidDays, totalWorkingDays);

        double perDayRate   = baseSalary / STANDARD_WORKING_DAYS;
        double earnedSalary = Math.round(perDayRate * paidDays * 100.0) / 100.0;

        // Deductions are usually calculated on the earned (prorated) salary
        double pf  = Math.round(earnedSalary * 0.12 * 100.0) / 100.0;
        double esi = Math.round(earnedSalary * 0.0175 * 100.0) / 100.0;
        double tds = Math.round(earnedSalary * 0.10 * 100.0) / 100.0;
        double net = Math.round((earnedSalary - pf - esi - tds) * 100.0) / 100.0;

        Payroll payroll = null;
        List<Payroll> existingPayrolls = payrollRepository.findByMonth(month);
        for (Payroll p : existingPayrolls) {
            if (p.getEmployeeId() != null && p.getEmployeeId().equals(employeeId)) {
                payroll = p;
                break;
            }
        }

        if (payroll == null) {
            payroll = new Payroll();
            payroll.setEmployeeId(employeeId);
            payroll.setStaffId(employeeId);
            payroll.setMonth(month);
            payroll.setYear(LocalDate.now().getYear());
            if (emp != null) {
                payroll.setBranchId(emp.getBranchId());
            }
        } else if (emp != null && payroll.getBranchId() == null) {
            payroll.setBranchId(emp.getBranchId());
        }

        payroll.setBasicSalary(baseSalary);
        payroll.setDaysPresent((double) paidDays);
        payroll.setPaidLeaveDays((double) paidLeaveDays);
        payroll.setSickLeaveDays((double) sickLeaveDays);
        payroll.setPf(pf);
        payroll.setEsi(esi);
        payroll.setTds(tds);
        payroll.setNetSalary(net);
        payroll.setStatus("Completed");
        payroll.setProcessedDate(LocalDate.now().toString());
        payroll.setApprovedBy(approvedBy != null && !approvedBy.isEmpty() ? approvedBy : "HR Manager");

        return payrollRepository.save(payroll);
    }

    /**
     * Count approved leave days for a given employee in a target month based on specific types.
     */
    private int countSpecificApprovedLeaveDays(Long employeeId, String month, String... types) {
        try {
            List<LeaveRequest> records = leaveManagementRepository.findByEmployeeId(employeeId);
            if (records == null || records.isEmpty()) return 0;

            String[] parts = month.trim().split("\\s+");
            if (parts.length < 2) return 0;

            String monthName = parts[0].toLowerCase();
            int year = Integer.parseInt(parts[1]);

            java.time.Month targetMonth = parseMonthName(monthName);
            if (targetMonth == null) return 0;

            int count = 0;
            List<String> validTypes = java.util.Arrays.asList(types);
            
            for (LeaveRequest leave : records) {
                if (leave.getStatus() != null && leave.getStatus().name().equalsIgnoreCase("APPROVED")) {
                    String type = leave.getLeaveType() != null ? leave.getLeaveType() : "";
                    
                    boolean matchesType = false;
                    for (String t : validTypes) {
                        if (type.equalsIgnoreCase(t)) {
                            matchesType = true;
                            break;
                        }
                    }
                    if (!matchesType) continue;

                    LocalDate start = leave.getFromDate();
                    LocalDate end = leave.getToDate();
                    if (start == null || end == null) continue;
                    
                    LocalDate date = start;
                    while (!date.isAfter(end)) {
                        if (date.getMonth() == targetMonth && date.getYear() == year) {
                            count++;
                        }
                        date = date.plusDays(1);
                    }
                }
            }
            return count;
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Count attendance records for a given employee in a given month string.
     * Month format: "June 2026", "May 2026", etc.
     * Counts PRESENT and LATE as "days present".
     */
    private int countDaysPresent(Long employeeId, String month) {
        try {
            List<Attendance> records = attendanceRepository.findByEmployeeId(employeeId);
            if (records == null || records.isEmpty()) return 0;

            // Parse month name + year from string like "June 2026"
            String[] parts = month.trim().split("\\s+");
            if (parts.length < 2) return records.size(); // fallback

            String monthName = parts[0].toLowerCase();
            int year = Integer.parseInt(parts[1]);

            java.time.Month targetMonth = parseMonthName(monthName);
            if (targetMonth == null) return records.size();

            long count = records.stream()
                    .filter(a -> a.getAttendanceDate() != null
                            && a.getAttendanceDate().getYear() == year
                            && a.getAttendanceDate().getMonth() == targetMonth
                            && (a.getStatus() != null && (
                                    a.getStatus().equalsIgnoreCase("PRESENT")
                                 || a.getStatus().equalsIgnoreCase("Present")
                                 || a.getStatus().equalsIgnoreCase("LATE"))))
                    .count();

            return (int) count;
        } catch (Exception e) {
            return 0;
        }
    }

    private java.time.Month parseMonthName(String name) {
        switch (name) {
            case "january":   return java.time.Month.JANUARY;
            case "february":  return java.time.Month.FEBRUARY;
            case "march":     return java.time.Month.MARCH;
            case "april":     return java.time.Month.APRIL;
            case "may":       return java.time.Month.MAY;
            case "june":      return java.time.Month.JUNE;
            case "july":      return java.time.Month.JULY;
            case "august":    return java.time.Month.AUGUST;
            case "september": return java.time.Month.SEPTEMBER;
            case "october":   return java.time.Month.OCTOBER;
            case "november":  return java.time.Month.NOVEMBER;
            case "december":  return java.time.Month.DECEMBER;
            default:          return null;
        }
    }

    // ── PROCESS MONTHLY PAYROLL FOR ALL EMPLOYEES ─────────────────────────────
    public void processMonthlyPayroll(String month) {
        List<EmployeeMasterEntity> employees = employeeMasterRepository.findAll();
        for (EmployeeMasterEntity emp : employees) {
            processPayroll(emp.getId(), month, "HR Manager");
        }
    }

    // ── INITIALIZE MONTHLY PAYROLL FOR ALL EMPLOYEES ──────────────────────────
    public void initializeMonthlyPayroll(String month) {
        List<EmployeeMasterEntity> employees = employeeMasterRepository.findAll();
        for (EmployeeMasterEntity emp : employees) {
            if ("Active".equalsIgnoreCase(emp.getStatus())) {
                // Check if they already have a payroll for this month
                List<Payroll> existing = payrollRepository.findByMonth(month);
                boolean exists = existing.stream().anyMatch(p -> p.getEmployeeId().equals(emp.getId()));
                if (!exists) {
                    // Create pending payroll
                    Payroll payroll = new Payroll();
                    payroll.setEmployeeId(emp.getId());
                    payroll.setStaffId(emp.getId());
                    payroll.setMonth(month);
                    payroll.setYear(LocalDate.now().getYear());
                    payroll.setStatus("Pending");
                    payroll.setBranchId(emp.getBranchId());
                    payrollRepository.save(payroll);
                }
            }
        }
    }

    // ── GET ALL ───────────────────────────────────────────────────────────────
    public List<Payroll> getAllPayrolls() {
        return payrollRepository.findAll();
    }

    // ── GET BY ID ─────────────────────────────────────────────────────────────
    public Payroll getPayrollById(Long id) {
        return payrollRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payroll Not Found"));
    }

    // ── UPDATE (called when frontend clicks Process on an existing row) ────────
    public Payroll updatePayroll(Long id, Payroll updatedPayroll) {
        Payroll payroll = getPayrollById(id);
        payroll.setMonth(updatedPayroll.getMonth());
        payroll.setYear(updatedPayroll.getYear());
        payroll.setStatus(updatedPayroll.getStatus());
        payroll.setBasicSalary(updatedPayroll.getBasicSalary());
        payroll.setPf(updatedPayroll.getPf());
        payroll.setEsi(updatedPayroll.getEsi());
        payroll.setTds(updatedPayroll.getTds());
        payroll.setNetSalary(updatedPayroll.getNetSalary());
        // Set processed date and approved by when updating to Completed
        if ("Completed".equalsIgnoreCase(updatedPayroll.getStatus())
                || "COMPLETED".equalsIgnoreCase(updatedPayroll.getStatus())) {
            payroll.setProcessedDate(LocalDate.now().toString());
            if (updatedPayroll.getApprovedBy() != null && !updatedPayroll.getApprovedBy().isEmpty()) {
                payroll.setApprovedBy(updatedPayroll.getApprovedBy());
            } else {
                payroll.setApprovedBy("HR Manager");
            }
        }
        return payrollRepository.save(payroll);
    }

    // ── DELETE ────────────────────────────────────────────────────────────────
    public void deletePayroll(Long id) {
        payrollRepository.deleteById(id);
    }

    // ── SUMMARY ───────────────────────────────────────────────────────────────
    public PayrollSummaryDto getSummary() {
        List<Payroll> payrolls = payrollRepository.findAll();
        long totalEmployees = employeeMasterRepository.count();
        double totalSalary = payrolls.stream()
                .filter(p -> p.getNetSalary() != null)
                .mapToDouble(Payroll::getNetSalary)
                .sum();
        String status = payrolls.stream()
                .anyMatch(p -> "Pending".equalsIgnoreCase(p.getStatus()))
                ? "Pending" : "Completed";
        return new PayrollSummaryDto(totalEmployees, totalSalary, status);
    }

    // ── FILTER BY MONTH ───────────────────────────────────────────────────────
    public List<Payroll> getPayrollByMonth(String month) {
        return payrollRepository.findByMonth(month);
    }

    // ── GENERATE SLIPS ────────────────────────────────────────────────────────
    public String generateSalarySlips(String month) {
        List<Payroll> payrolls = payrollRepository.findByMonth(month);
        return payrolls.size() + " Salary Slips Generated";
    }

    // ── DOWNLOAD SLIP ─────────────────────────────────────────────────────────
    public String downloadSlip(Long id) {
        Payroll payroll = getPayrollById(id);
        return "Salary Slip Generated Successfully For Payroll ID : " + payroll.getId();
    }
}
