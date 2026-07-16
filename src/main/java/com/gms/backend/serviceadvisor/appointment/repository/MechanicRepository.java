package com.gms.backend.serviceadvisor.appointment.repository;

import com.gms.backend.serviceadvisor.appointment.model.Mechanic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository("saAppointmentMechanicRepository")
public interface MechanicRepository extends JpaRepository<Mechanic, Long> {
}