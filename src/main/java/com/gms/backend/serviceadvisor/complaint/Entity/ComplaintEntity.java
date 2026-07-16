package com.gms.backend.serviceadvisor.complaint.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity(name = "ServiceadvisorComplaintComplaintEntity")
@Table(name = "complaints")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplaintEntity {

    @Id
    @Column( nullable = false, length = 30)
    private String complaintId;

    @Column( unique = true)
    private String complaintNumber;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column( nullable = false, length = 100)
    private String customerName;

    @Column( length = 50)
    private String category;

    @Column( length = 20)
    private String severity;

    @Column( columnDefinition = "TEXT")
    private String description;

    @Column( length = 30)
    private String status;

    private LocalDate filedOn;
}