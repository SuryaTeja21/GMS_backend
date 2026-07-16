package com.gms.backend.hr.payroll.Dto;

public class PayrollDto {

    private Long employeeId;
    private String month;
    /** Name of the HR Manager approving this payroll run */
    private String approvedBy;

    public Long getEmployeeId() { return employeeId; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }

    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }

    public String getApprovedBy() { return approvedBy; }
    public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }
}