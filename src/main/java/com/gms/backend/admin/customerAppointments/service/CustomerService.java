package com.gms.backend.admin.customerAppointments.service;

import com.gms.backend.admin.customerAppointments.dto.CreateCustomerDto;
import com.gms.backend.admin.customerAppointments.dto.CustomerDto;
import com.gms.backend.admin.customerAppointments.dto.DropdownDto;
import com.gms.backend.admin.customerAppointments.entity.CustomerEntity;
import com.gms.backend.admin.customerAppointments.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service("adminCustomerService")
@RequiredArgsConstructor
@Transactional
@SuppressWarnings("all")
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerDto createCustomer(CreateCustomerDto dto) {

        CustomerEntity customer = new CustomerEntity();

        customer.setName(dto.getName());
        customer.setVehicle(dto.getVehicle());
        customer.setPhone(dto.getPhone());
        customer.setEmail(dto.getEmail());

        CustomerEntity saved =
                customerRepository.save(customer);

        return mapToDto(saved);
    }

    public List<CustomerDto> getAllCustomers() {

        return customerRepository.findAll()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<DropdownDto> getCustomerDropdown() {

        return customerRepository.findAll()
                .stream()
                .map(customer ->
                        new DropdownDto(
                                customer.getId(),
                                customer.getName()
                        )
                )
                .collect(Collectors.toList());
    }


    public CustomerEntity getCustomerEntity(Long id) {

        return customerRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Customer not found : " + id
                        ));
    }

    public void incrementAppointmentCount(Long customerId) {

        CustomerEntity customer =
                getCustomerEntity(customerId);

        customer.setAppointments(
                customer.getAppointments() + 1
        );

        customerRepository.save(customer);
    }

    public List<CustomerDto> searchCustomers(String query) {

        return customerRepository
                .searchByNameEmailOrPhone(query)
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    public List<CustomerDto> exportCustomers() {

        return customerRepository
                .findAll()
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    private CustomerDto mapToDto(CustomerEntity customer) {

        return new CustomerDto(
                customer.getId(),
                customer.getName(),
                customer.getVehicle(),
                customer.getPhone(),
                customer.getEmail(),
                customer.getAppointments(),
                customer.getLastVisit(),
                customer.getStatus().name()
        );
    }
}