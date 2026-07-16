package com.gms.backend.hr.payroll.Entity;

import jakarta.persistence.*;

@Entity(name = "HrPayrollPayroll")
@Table(name = "payroll")
public class Payroll {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // FK → employee_master.id  (staff table is DROPPED — use employee_id only)
    @Column(name = "employee_id")
    private Long employeeId;

    // To satisfy DB constraint since staff_id column still exists and is NOT NULL
    @Column(name = "staff_id")
    private Long staffId;

    @Column(name = "month")
    private String month;

    @Column(name = "year")
    private Integer year;

    @Column(name = "basic_salary")
    private Double basicSalary;

    @Column(name = "pf")
    private Double pf;

    @Column(name = "esi")
    private Double esi;

    @Column(name = "tds")
    private Double tds;

    @Column(name = "net_salary")
    private Double netSalary;

    @Column(name = "status")
    private String status;

    // Days present in that month (from attendance table)
    @Column(name = "allowances")
    private Double daysPresent;  // reusing allowances column to store days present

    // Set when HR processes the payroll
    @Column(name = "processed_date")
    private String processedDate;

    // Name of the HR Manager who approved
    @Column(name = "approved_by")
    private String approvedBy;

    @Column(name = "paid_leave_days")
    private Double paidLeaveDays;

    @Column(name = "sick_leave_days")
    private Double sickLeaveDays;

    // ── DB columns that exist but are NOT used in business logic ───────────────
    @Transient private Long organizationId;
    @Column(name = "branch_id")
    private Long branchId;
    @Transient private Double basePay;
    @Transient private Double netPay;
    @Transient private String paymentStatus;
    @Transient private Double grossSalary;
    @Transient private String payrollMonth;
    @Transient private String paymentDate;
    @Transient private String paymentMethod;
    @Transient private Double bonus;
    @Transient private Double deductions;

    // =========================
    // GETTERS & SETTERS
    // =========================

    public Long getId() { return id; }

    public Long getEmployeeId() { return employeeId; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }

    public Long getStaffId() { return staffId; }
    public void setStaffId(Long staffId) { this.staffId = staffId; }

    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public Double getBasicSalary() { return basicSalary; }
    public void setBasicSalary(Double basicSalary) { this.basicSalary = basicSalary; }

    public Double getPf() { return pf; }
    public void setPf(Double pf) { this.pf = pf; }

    public Double getEsi() { return esi; }
    public void setEsi(Double esi) { this.esi = esi; }

    public Double getTds() { return tds; }
    public void setTds(Double tds) { this.tds = tds; }

    public Double getNetSalary() { return netSalary; }
    public void setNetSalary(Double netSalary) { this.netSalary = netSalary; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Double getDaysPresent() { return daysPresent; }
    public void setDaysPresent(Double daysPresent) { this.daysPresent = daysPresent; }

    public String getProcessedDate() { return processedDate; }
    public void setProcessedDate(String processedDate) { this.processedDate = processedDate; }

    public String getApprovedBy() { return approvedBy; }
    public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }

    public Double getPaidLeaveDays() { return paidLeaveDays; }
    public void setPaidLeaveDays(Double paidLeaveDays) { this.paidLeaveDays = paidLeaveDays; }

    public Double getSickLeaveDays() { return sickLeaveDays; }
    public void setSickLeaveDays(Double sickLeaveDays) { this.sickLeaveDays = sickLeaveDays; }

    public Long getBranchId() { return branchId; }
    public void setBranchId(Long branchId) { this.branchId = branchId; }

    // @Transient getters/setters
}