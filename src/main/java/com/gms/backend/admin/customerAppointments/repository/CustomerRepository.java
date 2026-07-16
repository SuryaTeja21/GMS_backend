package com.gms.backend.admin.customerAppointments.repository;

import com.gms.backend.admin.customerAppointments.entity.CustomerEntity;
import com.gms.backend.admin.customerAppointments.entity.CustomerEntity.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
@Repository("adminCustomerRepository")
public interface CustomerRepository extends JpaRepository<CustomerEntity, Long> {

    Optional<CustomerEntity> findByName(String name);

    long countByStatus(Status status);
    @Query("""
       SELECT c
       FROM #{#entityName} c
       WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :query, '%'))
          OR LOWER(c.email) LIKE LOWER(CONCAT('%', :query, '%'))
          OR c.phone LIKE CONCAT('%', :query, '%')
       """)
    List<CustomerEntity> searchByNameEmailOrPhone(
            @Param("query") String query);

    List<CustomerEntity> findByStatus(Status status);
}