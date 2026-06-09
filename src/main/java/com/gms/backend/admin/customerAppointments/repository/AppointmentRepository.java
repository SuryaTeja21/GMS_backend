package com.gms.backend.admin.customerAppointments.repository;

import com.gms.backend.admin.customerAppointments.entity.Appointment;
import com.gms.backend.admin.customerAppointments.entity.Appointment.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    long countByStatus(Status status);

    @Query("""
       SELECT a
       FROM Appointment a
       WHERE LOWER(a.branchName) LIKE LOWER(CONCAT('%', :query, '%'))
          OR LOWER(a.service) LIKE LOWER(CONCAT('%', :query, '%'))
       """)
    List<Appointment> searchByBranchOrService(
            @Param("query") String query);

    List<Appointment> findByStatus(Status status);
}