package com.gms.backend.superadmin.userAccess.service;

import com.gms.backend.superadmin.userAccess.repository.UserJdbcRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service("superadminUseraccessUserServiceImpl")
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserJdbcRepository userRepository;

    @Override
    public List<Map<String, Object>> getUsers() {
        List<Map<String, Object>> rows = userRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            result.add(normalizeRow(row));
        }
        return result;
    }

    @Override
    public Map<String, Object> getUserById(Long userId) {
        Map<String, Object> row = userRepository.findById(userId);
        if (row == null) return null;
        return normalizeRow(row);
    }

    @Override
    public void createUser(String name, String email, String role, String status,
                           String password, boolean mfaEnabled, int accountValidity, Long branchId, String userCode, String phoneNumber) {
        userRepository.create(name, email, role, status, password, mfaEnabled, accountValidity, branchId, userCode, phoneNumber);
    }

    @Override
    public void updateUser(Long userId, Map<String, Object> fields) {
        userRepository.update(userId, fields);
    }

    @Override
    public void changeUserStatus(Long userId, String status) {
        userRepository.updateStatus(userId, status);
    }

    @Override
    public void resetPassword(Long userId) {
        userRepository.resetPassword(userId, null);
    }

    private Map<String, Object> normalizeRow(Map<String, Object> row) {
        Map<String, Object> u = new LinkedHashMap<>();

        u.put("id", bytesToHex(row.get("id")));

        Object fullName = row.get("full_name");
        Object name     = row.get("name");
        u.put("name", (fullName != null && !fullName.toString().isBlank())
            ? fullName : (name != null ? name : ""));

        u.put("email", row.getOrDefault("email", ""));
        u.put("role",  row.getOrDefault("role",  "USER"));

        String statusStr = row.getOrDefault("status", "Active").toString();
        if (statusStr.equalsIgnoreCase("ACTIVE"))   statusStr = "Active";
        if (statusStr.equalsIgnoreCase("INACTIVE")) statusStr = "Inactive";
        if (statusStr.equalsIgnoreCase("LOCKED"))   statusStr = "Locked";
        u.put("status", statusStr);

        Object mfa = row.get("mfa_enabled");
        u.put("mfaEnabled", mfa != null && (Boolean.parseBoolean(mfa.toString()) || mfa.toString().equals("1")));

        Object locked = row.get("is_locked");
        u.put("isLocked", locked != null && (Boolean.parseBoolean(locked.toString()) || locked.toString().equals("1")));
        u.put("lockReason", row.getOrDefault("lock_reason", ""));

        Object validity = row.get("validity_days");
        u.put("accountValidity", validity != null ? validity : 365);
        u.put("validityExpiresAt", row.getOrDefault("validity_expires_at", null));

        u.put("lastLogin",  row.getOrDefault("last_login", row.getOrDefault("updated_at", row.getOrDefault("created_at", null))));
        u.put("createdAt",  row.getOrDefault("created_at", null));

        u.put("userCode",    row.getOrDefault("user_code",    ""));
        u.put("phoneNumber", row.getOrDefault("phone_number", ""));
        Object branchId = row.get("branch_id");
        if (branchId != null) {
            u.put("branches", List.of(branchId));
        } else {
            u.put("branches", Collections.emptyList());
        }

        return u;
    }

    private String bytesToHex(Object val) {
        if (val == null) return "";
        if (val instanceof byte[]) {
            byte[] bytes = (byte[]) val;
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        }
        return val.toString();
    }
}
