package com.gms.backend.serviceadvisor.customers.repository;

import com.gms.backend.serviceadvisor.customers.entity.CustomerPreference;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


@org.springframework.stereotype.Repository("serviceadvisorcustomersCustomerPreferenceRepository")
public interface CustomerPreferenceRepository extends JpaRepository<CustomerPreference, Long> {
    List<CustomerPreference> findByCustomerId(Long customerId);
}