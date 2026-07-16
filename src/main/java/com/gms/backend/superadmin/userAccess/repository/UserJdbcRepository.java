package com.gms.backend.superadmin.userAccess.repository;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.sql.PreparedStatement;
import java.sql.Statement;

import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

/**
 * UserJdbcRepository
 *
 * All JdbcTemplate SQL operations for the 'authentication' and 'user_access' tables.
 *
 * authentication table schema:
 *   id, name, email, role, status, password_hash, mfa_enabled, is_locked,
 *   lock_reason, last_login, totp_secret, created_at, updated_at
 *
 * user_access table schema:
 *   id, name, email, role, validity_days, validity_expires_at, user_code,
 *   phone_number, branch_id, created_at, updated_at
 */
@Repository("superadminUseraccessUserJdbcRepository")
@RequiredArgsConstructor
public class UserJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    @PostConstruct
    public void init() {
        try {
            jdbcTemplate.execute("ALTER TABLE authentication ADD COLUMN totp_secret VARCHAR(255)");
            System.out.println("Added totp_secret column to authentication table");
        } catch (Exception e) {
            // Column might already exist, ignore
        }
    }

    // ── SELECT ALL ────────────────────────────────────────────────────────

    public List<Map<String, Object>> findAll() {
        return jdbcTemplate.queryForList(
            "SELECT a.id, a.name, a.email, a.role, a.status, a.password_hash, a.mfa_enabled, a.is_locked, a.lock_reason, a.last_login, a.created_at, a.updated_at, " +
            "u.validity_days, u.validity_expires_at, u.user_code, u.phone_number, u.branch_id " +
            "FROM authentication a " +
            "LEFT JOIN user_access u ON a.email = u.email " +
            "WHERE a.status != 'Deleted' ORDER BY a.created_at DESC");
    }

    // ── SELECT BY EMAIL ──────────────────────────────────────────────────

    public Map<String, Object> findByEmail(String email) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT a.id, a.name, a.email, a.role, a.status, a.password_hash, a.mfa_enabled, a.is_locked, a.lock_reason, a.last_login, a.created_at, a.updated_at, " +
                "u.validity_days, u.validity_expires_at, u.user_code, u.phone_number, u.branch_id " +
                "FROM authentication a " +
                "LEFT JOIN user_access u ON a.email = u.email " +
                "WHERE a.email = ? LIMIT 1", email);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public Map<String, Object> findByNameOrEmail(String username) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT a.id, a.name, a.email, a.role, a.status, a.password_hash, a.mfa_enabled, a.is_locked, a.lock_reason, a.last_login, a.totp_secret, a.created_at, a.updated_at, " +
                "u.validity_days, u.validity_expires_at, u.user_code, u.phone_number, u.branch_id " +
                "FROM authentication a " +
                "LEFT JOIN user_access u ON a.email = u.email " +
                "WHERE a.email = ? OR a.name = ? LIMIT 1", username, username);
        return rows.isEmpty() ? null : rows.get(0);
    }

    // ── SELECT BY ID ─────────────────────────────────────────────────────

    public Map<String, Object> findById(Long userId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT a.id, a.name, a.email, a.role, a.status, a.password_hash, a.mfa_enabled, a.is_locked, a.lock_reason, a.last_login, a.created_at, a.updated_at, " +
                "u.validity_days, u.validity_expires_at, u.user_code, u.phone_number, u.branch_id " +
                "FROM authentication a " +
                "LEFT JOIN user_access u ON a.email = u.email " +
                "WHERE a.id = ?", userId);
        if (rows.isEmpty()) return null;
        return rows.get(0);
    }

    // ── INSERT ───────────────────────────────────────────────────────────

    public Long create(String name, String email, String role, String status,
                       String password, boolean mfaEnabled, int accountValidity, Long branchId, String userCode, String phoneNumber) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO authentication (name, email, role, status, password_hash, mfa_enabled, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, NOW(), NOW())",
                Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, role);
            ps.setString(4, status != null ? status : "Active");
            ps.setString(5, password);
            ps.setInt(6, mfaEnabled ? 1 : 0);
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();

        // Also insert into user_access
        try {
            jdbcTemplate.update(
                "INSERT INTO user_access (name, email, role, validity_days, branch_id, user_code, phone_number, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, NOW(), NOW())",
                name, email, role, accountValidity > 0 ? accountValidity : 365, branchId, userCode, phoneNumber
            );
        } catch (Exception e) {
            System.err.println("Failed to insert into user_access: " + e.getMessage());
        }

        return key != null ? key.longValue() : null;
    }

    // ── UPDATE (partial / dynamic fields) ────────────────────────────────

    public void updateTotpSecret(Long userId, String totpSecret) {
        jdbcTemplate.update(
            "UPDATE authentication SET totp_secret = ?, updated_at = NOW() WHERE id = ?",
            totpSecret, userId);
    }

    public void updateLastLogin(Long userId) {
        jdbcTemplate.update(
            "UPDATE authentication SET last_login = NOW() WHERE id = ?",
            userId);
    }

    public void update(Long userId, Map<String, Object> fields) {
        List<String> authSet = new ArrayList<>();
        List<Object> authParams = new ArrayList<>();
        
        List<String> userSet = new ArrayList<>();
        List<Object> userParams = new ArrayList<>();

        if (fields.containsKey("name"))            { authSet.add("name = ?"); authParams.add(fields.get("name")); userSet.add("name = ?"); userParams.add(fields.get("name")); }
        if (fields.containsKey("email"))           { authSet.add("email = ?"); authParams.add(fields.get("email")); userSet.add("email = ?"); userParams.add(fields.get("email")); }
        if (fields.containsKey("role"))            { authSet.add("role = ?"); authParams.add(fields.get("role")); userSet.add("role = ?"); userParams.add(fields.get("role")); }
        if (fields.containsKey("status"))          { authSet.add("status = ?"); authParams.add(fields.get("status")); }
        if (fields.containsKey("mfaEnabled"))      { authSet.add("mfa_enabled = ?"); authParams.add(fields.get("mfaEnabled")); }
        if (fields.containsKey("password"))        { authSet.add("password_hash = ?"); authParams.add(fields.get("password")); }
        if (fields.containsKey("isLocked"))        { authSet.add("is_locked = ?"); authParams.add(fields.get("isLocked")); }
        if (fields.containsKey("lockReason"))      { authSet.add("lock_reason = ?"); authParams.add(fields.get("lockReason")); }

        if (fields.containsKey("accountValidity")) { userSet.add("validity_days = ?"); userParams.add(fields.get("accountValidity")); }
        if (fields.containsKey("phoneNumber"))     { userSet.add("phone_number = ?"); userParams.add(fields.get("phoneNumber")); }
        if (fields.containsKey("branchId"))        { userSet.add("branch_id = ?"); userParams.add(fields.get("branchId")); }

        if (!authSet.isEmpty()) {
            authSet.add("updated_at = NOW()");
            authParams.add(userId);
            jdbcTemplate.update("UPDATE authentication SET " + String.join(", ", authSet) + " WHERE id = ?", authParams.toArray());
        }

        if (!userSet.isEmpty()) {
            Map<String, Object> user = findById(userId);
            if (user != null && user.get("email") != null) {
                userSet.add("updated_at = NOW()");
                userParams.add(user.get("email"));
                jdbcTemplate.update("UPDATE user_access SET " + String.join(", ", userSet) + " WHERE email = ?", userParams.toArray());
            }
        }
    }

    // ── STATUS UPDATE ─────────────────────────────────────────────────────

    public void updateStatus(Long userId, String status) {
        jdbcTemplate.update(
            "UPDATE authentication SET status = ?, updated_at = NOW() WHERE id = ?",
            status, userId);
    }

    // ── RESET PASSWORD ────────────────────────────────────────────────────

    public void resetPassword(Long userId, String newPasswordHash) {
        if (newPasswordHash != null && !newPasswordHash.isBlank()) {
            jdbcTemplate.update(
                "UPDATE authentication SET password_hash = ?, updated_at = NOW() WHERE id = ?",
                newPasswordHash, userId);
        } else {
            jdbcTemplate.update(
                "UPDATE authentication SET updated_at = NOW() WHERE id = ?", userId);
        }
    }
}
