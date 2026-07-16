package com.gms.backend.admin.financeBilling.service;

import com.gms.backend.admin.financeBilling.dto.*;
import com.gms.backend.admin.financeBilling.entity.Invoice;
import com.gms.backend.admin.financeBilling.entity.Payment;
import com.gms.backend.admin.financeBilling.repository.InvoiceRepository;
import com.gms.backend.admin.financeBilling.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.*;
import java.util.stream.Collectors;

@Service("adminFinanceBillingService")
@RequiredArgsConstructor
@SuppressWarnings("null")
public class FinanceBillingService {

    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;

    public DashboardSummaryResponse getDashboardSummary() {

        List<Invoice> invoices = invoiceRepository.findAll();

        BigDecimal totalRevenue = invoices.stream()
                .filter(i -> "PAID".equals(i.getStatus()))
                .map(Invoice::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal pendingPayments = invoices.stream()
                .filter(i -> "PENDING".equals(i.getStatus()))
                .map(Invoice::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal taxCollected = invoices.stream()
                .map(i -> i.getTaxAmount() == null ? BigDecimal.ZERO : i.getTaxAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal monthlyRevenue = totalRevenue;

        BigDecimal profit = totalRevenue.subtract(taxCollected);

        return new DashboardSummaryResponse(
                totalRevenue,
                monthlyRevenue,
                pendingPayments,
                taxCollected,
                profit
        );
    }

    public List<InvoiceResponse> getAllInvoices() {
        return invoiceRepository.findAll()
                .stream()
                .map(this::convert)
                .collect(Collectors.toList());
    }

    public InvoiceResponse getInvoice(Long id) {
        return convert(invoiceRepository.findById(id).orElseThrow());
    }

    public Map<String,String> createInvoice(CreateInvoiceRequest request) {

        Invoice invoice = Invoice.builder()
                .invoiceNumber("INV-" + String.format("%03d", invoiceRepository.count()+1))
                .customerName(request.getCustomerName())
                .branchName(request.getBranchName())
                .amount(request.getAmount())
                .taxAmount(request.getAmount().multiply(new BigDecimal("0.18")))
                .totalAmount(request.getAmount().multiply(new BigDecimal("1.18")))
                .invoiceDate(request.getInvoiceDate())
                .status("PENDING")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        invoiceRepository.save(invoice);

        return Map.of(
                "message","Invoice Created Successfully",
                "invoiceNumber",invoice.getInvoiceNumber()
        );
    }

    public InvoiceResponse updateInvoice(Long id, CreateInvoiceRequest request) {

        Invoice invoice = invoiceRepository.findById(id).orElseThrow();

        invoice.setCustomerName(request.getCustomerName());
        invoice.setBranchName(request.getBranchName());
        invoice.setAmount(request.getAmount());
        invoice.setInvoiceDate(request.getInvoiceDate());

        invoiceRepository.save(invoice);

        return convert(invoice);
    }

    public void deleteInvoice(Long id) {
        invoiceRepository.deleteById(id);
    }

    public Map<String,String> markPaid(Long id) {

        Invoice invoice = invoiceRepository.findById(id).orElseThrow();

        invoice.setStatus("PAID");
        invoiceRepository.save(invoice);

        Payment payment = Payment.builder()
                .invoiceId(id)
                .amountPaid(invoice.getAmount())
                .paymentDate(invoice.getInvoiceDate())
                .paymentMode("UPI")
                .transactionReference(UUID.randomUUID().toString())
                .createdAt(LocalDateTime.now())
                .build();

        paymentRepository.save(payment);

        return Map.of("message","Invoice marked as paid");
    }

    public List<InvoiceResponse> getPendingInvoices() {
        return invoiceRepository.findByStatus("PENDING")
                .stream()
                .map(this::convert)
                .toList();
    }

    public List<InvoiceResponse> getPaidInvoices() {
        return invoiceRepository.findByStatus("PAID")
                .stream()
                .map(this::convert)
                .toList();
    }

    public Map<String,Object> getMonthlyRevenue() {
        return Map.of(
                "month", Month.from(LocalDateTime.now()).name(),
                "revenue", getDashboardSummary().getMonthlyRevenue()
        );
    }

    public Map<String,Object> getTaxCollected() {
        return Map.of(
                "taxCollected",
                getDashboardSummary().getTaxCollected()
        );
    }

    public Map<String,Object> getProfit() {
        return Map.of(
                "profit",
                getDashboardSummary().getProfit()
        );
    }

    private InvoiceResponse convert(Invoice invoice) {

        return InvoiceResponse.builder()
                .invoiceId(invoice.getInvoiceId())
                .invoiceNumber(invoice.getInvoiceNumber())
                .customerName(invoice.getCustomerName())
                .branchName(invoice.getBranchName())
                .amount(invoice.getAmount())
                .invoiceDate(invoice.getInvoiceDate())
                .status(invoice.getStatus())
                .build();
    }
}