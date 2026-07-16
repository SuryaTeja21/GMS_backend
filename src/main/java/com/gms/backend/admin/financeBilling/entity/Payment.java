package com.gms.backend.admin.financeBilling.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity(name = "AdminFinancebillingPayment")
@Table(name = "payment")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentId;

    private Long invoiceId;

    private BigDecimal amountPaid;

    private LocalDate paymentDate;

    private String paymentMode;

    private String transactionReference;

    private LocalDateTime createdAt;
}