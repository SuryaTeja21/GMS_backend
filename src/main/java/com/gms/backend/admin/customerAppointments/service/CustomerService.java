package com.gms.backend.admin.customerAppointments.service;

import com.gms.backend.admin.customerAppointments.dto.CreateCustomerDto;
import com.gms.backend.admin.customerAppointments.dto.CustomerDto;
import com.gms.backend.admin.customerAppointments.entity.CustomerEntity;
import com.gms.backend.admin.customerAppointments.repository.CustomerRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository repo;

    @Transactional
    public CustomerDto createCustomer(CreateCustomerDto dto) {
        CustomerEntity entity = new CustomerEntity();
        entity.setFirstName(dto.getFirstName());
        entity.setLastName(dto.getLastName());
        entity.setEmail(dto.getEmail());
        entity.setPhone(dto.getPhone());
        CustomerEntity saved = repo.save(entity);
        return toDto(saved);
    }

    @Transactional
    public CustomerDto updateCustomer(Long id, CreateCustomerDto dto) {
        CustomerEntity e = repo.findById(id).orElseThrow(() -> new RuntimeException("Customer not found: " + id));
        e.setFirstName(dto.getFirstName());
        e.setLastName(dto.getLastName());
        e.setEmail(dto.getEmail());
        e.setPhone(dto.getPhone());
        CustomerEntity saved = repo.save(e);
        return toDto(saved);
    }

    @Transactional
    public void deleteCustomer(Long id) {
        repo.deleteById(id);
    }

    public CustomerDto getCustomer(Long id) {
        return repo.findById(id).map(this::toDto).orElseThrow(() -> new RuntimeException("Customer not found: " + id));
    }

    public List<CustomerDto> listAll() {
        return repo.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public CustomerEntity findEntity(Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Customer not found: " + id));
    }

    private CustomerDto toDto(CustomerEntity e) {
        return new CustomerDto(e.getId(), e.getFirstName(), e.getLastName(), e.getEmail(), e.getPhone(), e.getCreatedAt());
    }
}

