package com.gms.backend.hr.payroll.Controller;

import com.gms.backend.hr.payroll.Dto.PayrollDto;
import com.gms.backend.hr.payroll.Dto.PayrollSummaryDto;
import com.gms.backend.hr.payroll.Entity.Payroll;
import com.gms.backend.hr.payroll.Service.PayrollService;
import com.gms.backend.hr.employeemaster.entity.EmployeeMasterEntity;
import com.gms.backend.hr.employeemaster.repository.EmployeeMasterRepository;
import com.gms.backend.hr.payroll.Service.EmailService;
import com.gms.backend.hr.payroll.Service.PdfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.Map;
import java.util.List;

@RestController("hrPayrollPayrollController")
@RequestMapping("/api/payroll")
public class PayrollController {

    @Autowired
    private PayrollService payrollService;

    @Autowired
    private PdfService pdfService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private EmployeeMasterRepository employeeRepository;

    // PROCESS SINGLE EMPLOYEE — reads approvedBy from request body
    @PostMapping("/process")
    public Payroll processPayroll(@RequestBody PayrollDto dto) {
        return payrollService.processPayroll(
                dto.getEmployeeId(),
                dto.getMonth(),
                dto.getApprovedBy()
        );
    }

    // PROCESS ENTIRE MONTH
    @PostMapping("/process-month")
    public String processMonthlyPayroll(@RequestParam String month) {
        payrollService.processMonthlyPayroll(month);
        return "Payroll Processed Successfully";
    }

    @PostMapping("/initialize-month/{month}")
    public ResponseEntity<Map<String, String>> initializeMonthlyPayroll(@PathVariable String month) {
        payrollService.initializeMonthlyPayroll(month);
        Map<String, String> response = new java.util.HashMap<>();
        response.put("message", "Monthly Payroll Initialized Successfully");
        return ResponseEntity.ok(response);
    }

    // GET ALL
    @GetMapping
    public List<Payroll> getAllPayrolls() {
        return payrollService.getAllPayrolls();
    }

    // GET BY ID
    @GetMapping("/{id}")
    public Payroll getPayrollById(@PathVariable Long id) {
        return payrollService.getPayrollById(id);
    }

    // MONTH FILTER
    @GetMapping("/month/{month}")
    public List<Payroll> getPayrollByMonth(@PathVariable String month) {
        return payrollService.getPayrollByMonth(month);
    }

    // SUMMARY
    @GetMapping("/summary")
    public PayrollSummaryDto getSummary() {
        return payrollService.getSummary();
    }

    // UPDATE — used when clicking "Process" on an existing Pending row
    @PutMapping("/{id}")
    public Payroll updatePayroll(@PathVariable Long id, @RequestBody Payroll payroll) {
        return payrollService.updatePayroll(id, payroll);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public String deletePayroll(@PathVariable Long id) {
        payrollService.deletePayroll(id);
        return "Payroll Deleted Successfully";
    }

    // GENERATE SLIPS
    @PostMapping("/generate-slips/{month}")
    public String generateSlips(@PathVariable String month) {
        return payrollService.generateSalarySlips(month);
    }

    // DOWNLOAD PDF SLIP
    @GetMapping("/slip/{id}")
    public ResponseEntity<byte[]> downloadPdfSlip(@PathVariable Long id) {
        try {
            Payroll payroll = payrollService.getPayrollById(id);
            if (payroll == null) return ResponseEntity.notFound().build();
            
            byte[] pdfBytes = pdfService.generateSalarySlipPdf(payroll);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "Salary_Slip_" + payroll.getMonth().replace(" ", "_") + ".pdf");
            
            return ResponseEntity.ok().headers(headers).body(pdfBytes);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // EMAIL PDF SLIP
    @PostMapping("/email-slip/{id}")
    public ResponseEntity<String> emailPdfSlip(@PathVariable Long id) {
        try {
            Payroll payroll = payrollService.getPayrollById(id);
            if (payroll == null) return ResponseEntity.badRequest().body("Payroll not found");

            Optional<EmployeeMasterEntity> empOpt = employeeRepository.findById(payroll.getEmployeeId());
            if (empOpt.isEmpty() || empOpt.get().getEmail() == null) {
                return ResponseEntity.badRequest().body("Employee email not found");
            }

            byte[] pdfBytes = pdfService.generateSalarySlipPdf(payroll);
            String toEmail = empOpt.get().getEmail();
            String subject = "Salary Slip for " + payroll.getMonth();
            String body = "Dear " + empOpt.get().getFullName() + ",\n\nPlease find attached your salary slip for " + payroll.getMonth() + ".\n\nBest Regards,\nHR Team";
            
            emailService.sendEmailWithAttachment(toEmail, subject, body, pdfBytes, "Salary_Slip_" + payroll.getMonth().replace(" ", "_") + ".pdf");
            
            return ResponseEntity.ok("Email sent successfully to " + toEmail);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Failed to send email");
        }
    }
}