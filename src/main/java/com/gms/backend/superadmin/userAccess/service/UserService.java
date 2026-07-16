package com.gms.backend.superadmin.userAccess.service;

import java.util.List;
import java.util.Map;

/**
 * UserService contract.
 * All query logic lives in the implementation; controller stays thin.
 */
public interface UserService {

    /** GET /api/super-admin/users */
    List<Map<String, Object>> getUsers();

    /** GET /api/super-admin/users/{userId} */
    Map<String, Object> getUserById(Long userId);

    /** POST /api/super-admin/users */
    void createUser(String name, String email, String role, String status,
                    String password, boolean mfaEnabled, int accountValidity, Long branchId, String userCode, String phoneNumber);

    /** PUT /api/super-admin/users/{userId} */
    void updateUser(Long userId, Map<String, Object> fields);

    /** PUT /api/super-admin/users/{userId}/status */
    void changeUserStatus(Long userId, String status);

    /** PUT /api/super-admin/users/{userId}/reset-password */
    void resetPassword(Long userId);
}
