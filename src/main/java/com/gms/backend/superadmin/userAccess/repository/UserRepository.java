package com.gms.backend.superadmin.userAccess.repository;

/**
 * @deprecated Replaced by {@link UserJdbcRepository} to avoid Spring bean
 * name conflict with the JPA UserRepository.
 * Long create(String name, String email, String role, String status,
 *             String password, boolean mfaEnabled, int accountValidity, Long branchId, String userCode, String phoneNumber);
 * This file is not a Spring bean.
 */
public class UserRepository {
    // intentionally empty — use UserJdbcRepository instead
}
