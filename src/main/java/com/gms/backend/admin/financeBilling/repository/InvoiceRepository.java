package com.gms.backend.admin.financeBilling.repository;

import com.gms.backend.admin.financeBilling.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    List<Invoice> findByStatus(String status);
}