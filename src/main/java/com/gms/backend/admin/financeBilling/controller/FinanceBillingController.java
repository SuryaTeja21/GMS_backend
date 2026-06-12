package com.gms.backend.admin.financeBilling.controller;

import com.gms.backend.admin.financeBilling.dto.CreateInvoiceRequest;
import com.gms.backend.admin.financeBilling.service.FinanceBillingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/finance")
@RequiredArgsConstructor
public class FinanceBillingController {

    private final FinanceBillingService service;

    @GetMapping("/dashboard-summary")
    public Object dashboardSummary() {
        return service.getDashboardSummary();
    }

    @GetMapping("/invoices")
    public Object invoices() {
        return service.getAllInvoices();
    }

    @GetMapping("/invoices/{id}")
    public Object invoice(@PathVariable Long id) {
        return service.getInvoice(id);
    }

    @PostMapping("/invoices")
    public Object createInvoice(
            @RequestBody CreateInvoiceRequest request) {
        return service.createInvoice(request);
    }

    @PutMapping("/invoices/{id}")
    public Object updateInvoice(
            @PathVariable Long id,
            @RequestBody CreateInvoiceRequest request) {
        return service.updateInvoice(id, request);
    }

    @DeleteMapping("/invoices/{id}")
    public void deleteInvoice(@PathVariable Long id) {
        service.deleteInvoice(id);
    }

    @PutMapping("/invoices/{id}/mark-paid")
    public Object markPaid(@PathVariable Long id) {
        return service.markPaid(id);
    }

    @GetMapping("/invoices/pending")
    public Object pendingInvoices() {
        return service.getPendingInvoices();
    }

    @GetMapping("/invoices/paid")
    public Object paidInvoices() {
        return service.getPaidInvoices();
    }

    @GetMapping("/reports/monthly-revenue")
    public Object monthlyRevenue() {
        return service.getMonthlyRevenue();
    }

    @GetMapping("/reports/tax-collected")
    public Object taxCollected() {
        return service.getTaxCollected();
    }

    @GetMapping("/reports/profit")
    public Object profit() {
        return service.getProfit();
    }
}