package com.gms.backend.admin.financeBilling.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CreateInvoiceRequest {

    private String customerName;
    private String branchName;
    private BigDecimal amount;
    private LocalDate invoiceDate;
}