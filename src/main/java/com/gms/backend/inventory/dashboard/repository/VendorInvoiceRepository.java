package com.gms.backend.inventory.dashboard.repository;

import com.gms.backend.inventory.dashboard.entity.VendorInvoice;
import org.springframework.data.jpa.repository.JpaRepository;

@org.springframework.stereotype.Repository("inventorydashboardVendorInvoiceRepository")
public interface VendorInvoiceRepository extends JpaRepository<VendorInvoice, Long> {

    Long countByPaymentStatus(String paymentStatus);
}
