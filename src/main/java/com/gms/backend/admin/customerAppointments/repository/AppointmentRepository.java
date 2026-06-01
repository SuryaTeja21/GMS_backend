package com.gms.backend.admin.customerAppointments.repository;

import com.gms.backend.admin.customerAppointments.entity.Appointment;
import com.gms.backend.admin.customerAppointments.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByCustomer(CustomerEntity customer);
}

