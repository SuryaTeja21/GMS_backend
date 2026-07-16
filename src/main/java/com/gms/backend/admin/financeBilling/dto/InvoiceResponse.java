package com.gms.backend.admin.financeBilling.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class InvoiceResponse {

    private Long invoiceId;
    private String invoiceNumber;
    private String customerName;
    private String branchName;
    private BigDecimal amount;
    private LocalDate invoiceDate;
    private String status;
}