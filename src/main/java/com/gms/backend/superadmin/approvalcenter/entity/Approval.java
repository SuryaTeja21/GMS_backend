package com.gms.backend.superadmin.approvalcenter.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity(name = "SuperadminApprovalcenterApproval")
@Table(name = "approvals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Approval {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    private String requestType;


    private Long organizationId;


    private Long requesterId;

    @Column(columnDefinition = "json")
    private String payload;


    private String status;


    private Long approverId;

    @Column(columnDefinition = "TEXT")
    private String comments;


    private LocalDateTime createdAt;


    private String priority;


    private String branch;
}