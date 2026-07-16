package com.gms.backend.hr.attendance.entity;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.gms.backend.hr.employeemaster.entity.EmployeeMasterEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity(name = "HrAttendanceAttendance")
@Table(name = "attendance")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Attendance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "employee_id")
    private EmployeeMasterEntity employee;

    private LocalDate attendanceDate;

    @JsonDeserialize(using = FlexibleLocalDateTimeDeserializer.class)
    private LocalDateTime checkIn;

    @JsonDeserialize(using = FlexibleLocalDateTimeDeserializer.class)
    private LocalDateTime checkOut;

    private String status;

    private Long workingMinutes;

    private Long overtimeMinutes;

    private Long lateMinutes;

    private String remarks;

    private String source;
}
