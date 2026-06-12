package com.gms.backend.admin.financeBilling.repository;

import com.gms.backend.admin.financeBilling.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
}