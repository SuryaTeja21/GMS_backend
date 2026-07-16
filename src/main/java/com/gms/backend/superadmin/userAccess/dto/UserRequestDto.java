package com.gms.backend.superadmin.userAccess.dto;

import lombok.Data;

/**
 * DTO for creating a new user.
 * Field names match the JSON keys sent by the React frontend (users.js).
 */
@Data
public class UserRequestDto {
    private String  name;
    private String  email;
    private String  role;            // e.g. "Admin", "Manager", "Staff"
    private String  status;          // "Active" | "Inactive" | "Locked"
    private String  password;
    private Boolean mfaEnabled;
    private Integer accountValidity; // validity in days
    private String  phoneNumber;
    private Long    branchId;
}
