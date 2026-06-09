package com.gms.backend.admin.customerAppointments.controller;

import com.gms.backend.admin.customerAppointments.dto.CreateCustomerDto;
import com.gms.backend.admin.customerAppointments.dto.CustomerDto;
import com.gms.backend.admin.customerAppointments.dto.DropdownDto;
import com.gms.backend.admin.customerAppointments.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    /**
     * Create Customer
     */
    @PostMapping
    public ResponseEntity<CustomerDto> createCustomer(
            @Valid @RequestBody CreateCustomerDto dto) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(customerService.createCustomer(dto));
    }

    /**
     * Customer Table Data
     */
    @GetMapping
    public ResponseEntity<List<CustomerDto>> getAllCustomers() {

        return ResponseEntity.ok(
                customerService.getAllCustomers()
        );
    }

    /**
     * Customer Dropdown
     */
    @GetMapping("/dropdown")
    public ResponseEntity<List<DropdownDto>> getCustomerDropdown() {

        return ResponseEntity.ok(
                customerService.getCustomerDropdown()
        );
    }

    
    @GetMapping("/search")
    public ResponseEntity<List<CustomerDto>> searchCustomers(
            @RequestParam String query) {

        return ResponseEntity.ok(
                customerService.searchCustomers(query)
        );
    }

    @GetMapping("/export")
    public ResponseEntity<List<CustomerDto>> exportCustomers() {

        return ResponseEntity.ok(
                customerService.exportCustomers()
        );
    }
}