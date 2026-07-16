package com.gms.backend.hr.payroll.Service;

import com.gms.backend.hr.employeemaster.entity.EmployeeMasterEntity;
import com.gms.backend.hr.employeemaster.repository.EmployeeMasterRepository;
import com.gms.backend.hr.payroll.Entity.Payroll;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.Optional;

@Service
public class PdfService {

    @Autowired
    private EmployeeMasterRepository employeeRepository;

    public byte[] generateSalarySlipPdf(Payroll payroll) throws Exception {
        Document document = new Document(PageSize.A4);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, out);
        
        document.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Font.BOLD);
        Font subTitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Font.BOLD);
        Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.NORMAL);
        Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Font.BOLD);

        // Header (Company Name)
        Paragraph companyName = new Paragraph("Mantha Tech Solutions Pvt Ltd.", titleFont);
        companyName.setAlignment(Element.ALIGN_CENTER);
        document.add(companyName);
        
        Paragraph address = new Paragraph("D.No:1-85/3/A, 4th Floor, Narsingi- Gandipet Main Road\nGandipet Mandal, Hyderabad - 500075.", normalFont);
        address.setAlignment(Element.ALIGN_CENTER);
        document.add(address);
        
        document.add(new Paragraph("\n"));
        
        Paragraph title = new Paragraph("Payslip for the month of " + payroll.getMonth(), subTitleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);
        
        document.add(new Paragraph("\n"));

        // Employee Info
        EmployeeMasterEntity emp = null;
        if (payroll.getEmployeeId() != null) {
            Optional<EmployeeMasterEntity> empOpt = employeeRepository.findById(payroll.getEmployeeId());
            if (empOpt.isPresent()) {
                emp = empOpt.get();
            }
        }

        PdfPTable infoTable = new PdfPTable(4);
        infoTable.setWidthPercentage(100);
        infoTable.setSpacingBefore(10f);
        infoTable.setSpacingAfter(10f);

        addCellToTable(infoTable, "Employee No", boldFont);
        addCellToTable(infoTable, emp != null && emp.getUserCode() != null ? emp.getUserCode() : String.valueOf(payroll.getEmployeeId()), normalFont);
        addCellToTable(infoTable, "Employee Name", boldFont);
        addCellToTable(infoTable, emp != null && emp.getFullName() != null ? emp.getFullName() : "-", normalFont);

        addCellToTable(infoTable, "Department", boldFont);
        addCellToTable(infoTable, "Operations", normalFont); // Hardcoded or from DB
        addCellToTable(infoTable, "Date Of joining", boldFont);
        addCellToTable(infoTable, emp != null && emp.getJoiningDate() != null ? emp.getJoiningDate() : "-", normalFont);

        addCellToTable(infoTable, "Designation", boldFont);
        addCellToTable(infoTable, emp != null && emp.getRole() != null ? emp.getRole() : "-", normalFont);
        addCellToTable(infoTable, "Days Present", boldFont);
        addCellToTable(infoTable, String.valueOf(payroll.getDaysPresent() != null ? payroll.getDaysPresent() : 0), normalFont);

        addCellToTable(infoTable, "Bank A/C", boldFont);
        addCellToTable(infoTable, emp != null && emp.getBankAccountNumber() != null ? emp.getBankAccountNumber() : "-", normalFont);
        addCellToTable(infoTable, "IFSC Code", boldFont);
        addCellToTable(infoTable, emp != null && emp.getIfscCode() != null ? emp.getIfscCode() : "-", normalFont);

        addCellToTable(infoTable, "Paid Leave", boldFont);
        addCellToTable(infoTable, String.valueOf(payroll.getPaidLeaveDays() != null ? payroll.getPaidLeaveDays() : 0), normalFont);
        addCellToTable(infoTable, "PAN Number", boldFont);
        addCellToTable(infoTable, emp != null && emp.getPanNumber() != null ? emp.getPanNumber() : "-", normalFont);
        addCellToTable(infoTable, "Sick Leave", boldFont);
        addCellToTable(infoTable, String.valueOf(payroll.getSickLeaveDays() != null ? payroll.getSickLeaveDays() : 0), normalFont);

        document.add(infoTable);

        // Earnings and Deductions Table
        PdfPTable salaryTable = new PdfPTable(2);
        salaryTable.setWidthPercentage(100);
        
        PdfPCell earningCellHeader = new PdfPCell(new Phrase("Earnings", boldFont));
        earningCellHeader.setHorizontalAlignment(Element.ALIGN_CENTER);
        earningCellHeader.setBackgroundColor(new java.awt.Color(200, 200, 200));
        salaryTable.addCell(earningCellHeader);

        PdfPCell deductionCellHeader = new PdfPCell(new Phrase("Deductions", boldFont));
        deductionCellHeader.setHorizontalAlignment(Element.ALIGN_CENTER);
        deductionCellHeader.setBackgroundColor(new java.awt.Color(200, 200, 200));
        salaryTable.addCell(deductionCellHeader);

        // Basic details
        PdfPTable earnings = new PdfPTable(2);
        addAmountRow(earnings, "Basic Salary", payroll.getBasicSalary(), normalFont);
        addAmountRow(earnings, "Special Allowances", 0.0, normalFont);
        
        PdfPTable deductions = new PdfPTable(2);
        addAmountRow(deductions, "Provident Fund", payroll.getPf(), normalFont);
        addAmountRow(deductions, "ESI", payroll.getEsi(), normalFont);
        addAmountRow(deductions, "TDS", payroll.getTds(), normalFont);

        PdfPCell cellEarnings = new PdfPCell(earnings);
        cellEarnings.setBorder(Rectangle.NO_BORDER);
        salaryTable.addCell(cellEarnings);

        PdfPCell cellDeductions = new PdfPCell(deductions);
        cellDeductions.setBorder(Rectangle.NO_BORDER);
        salaryTable.addCell(cellDeductions);

        // Totals
        PdfPCell totalEarnCell = new PdfPCell(new Phrase("Total Earnings: " + payroll.getBasicSalary(), boldFont));
        totalEarnCell.setPadding(8f);
        salaryTable.addCell(totalEarnCell);

        double totalDeduct = (payroll.getPf() != null ? payroll.getPf() : 0) + 
                             (payroll.getEsi() != null ? payroll.getEsi() : 0) + 
                             (payroll.getTds() != null ? payroll.getTds() : 0);
        PdfPCell totalDedCell = new PdfPCell(new Phrase("Total Deductions: " + totalDeduct, boldFont));
        totalDedCell.setPadding(8f);
        salaryTable.addCell(totalDedCell);

        document.add(salaryTable);
        
        document.add(new Paragraph("\n"));
        
        Paragraph netAmount = new Paragraph("Net Amount: " + payroll.getNetSalary(), boldFont);
        document.add(netAmount);
        
        document.add(new Paragraph("\n\n"));
        
        Paragraph footer = new Paragraph("THIS IS A SYSTEM GENERATED PAY SLIP, DOES NOT REQUIRE ANY SIGNATURE AND/OR COMPANY SEAL", FontFactory.getFont(FontFactory.HELVETICA, 8, Font.NORMAL));
        footer.setAlignment(Element.ALIGN_CENTER);
        document.add(footer);
        
        document.close();
        
        return out.toByteArray();
    }

    private void addCellToTable(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(4f);
        table.addCell(cell);
    }
    
    private void addAmountRow(PdfPTable table, String label, Double amount, Font font) {
        PdfPCell c1 = new PdfPCell(new Phrase(label, font));
        c1.setBorder(Rectangle.NO_BORDER);
        PdfPCell c2 = new PdfPCell(new Phrase(amount != null ? String.valueOf(amount) : "0.0", font));
        c2.setBorder(Rectangle.NO_BORDER);
        c2.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(c1);
        table.addCell(c2);
    }
}
