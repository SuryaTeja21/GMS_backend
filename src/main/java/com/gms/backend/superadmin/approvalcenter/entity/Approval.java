package com.gms.backend.superadmin.approvalcenter.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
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

    @Column(name = "request_type")
    private String requestType;

    @Column(name = "organization_id")
    private Long organizationId;

    @Column(name = "requester_id")
    private Long requesterId;

    @Column(columnDefinition = "json")
    private String payload;

    @Column(name = "status")
    private String status;

    @Column(name = "approver_id")
    private Long approverId;

    @Column(columnDefinition = "TEXT")
    private String comments;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "priority")
    private String priority;

    @Column(name = "branch")
    private String branch;
}