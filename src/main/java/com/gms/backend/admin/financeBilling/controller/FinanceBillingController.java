package com.gms.backend.admin.financeBilling.controller;

import com.gms.backend.admin.financeBilling.service.FinanceBillingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController("adminFinanceBillingController")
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