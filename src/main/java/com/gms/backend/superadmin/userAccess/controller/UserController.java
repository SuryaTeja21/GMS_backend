package com.gms.backend.superadmin.userAccess.controller;

import com.gms.backend.superadmin.userAccess.dto.UserRequestDto;
import com.gms.backend.superadmin.userAccess.dto.UserStatusDto;
import com.gms.backend.superadmin.userAccess.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController("superadminUseraccessUserController")
@RequestMapping("/api/super-admin")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/users")
    public ResponseEntity<?> getUsers() {
        try {
            return ResponseEntity.ok(userService.getUsers());
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<?> getUserById(@PathVariable Long userId) {
        try {
            Map<String, Object> user = userService.getUserById(userId);
            if (user == null) {
                return ResponseEntity.status(404).body(Map.of("error", "User not found"));
            }
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/users")
    public ResponseEntity<?> createUser(@RequestBody UserRequestDto dto) {
        try {
            userService.createUser(
                dto.getName(),
                dto.getEmail(),
                dto.getRole() != null ? dto.getRole() : "Admin",
                dto.getStatus() != null ? dto.getStatus() : "Active",
                dto.getPassword() != null ? dto.getPassword() : "",
                dto.getMfaEnabled() != null && dto.getMfaEnabled(),
                dto.getAccountValidity() != null ? dto.getAccountValidity() : 365,
                dto.getBranchId(),
                "",
                dto.getPhoneNumber()
            );
            return ResponseEntity.ok(Map.of("message", "User created successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/users/{userId}")
    public ResponseEntity<?> updateUser(
            @PathVariable Long userId,
            @RequestBody Map<String, Object> body) {
        try {
            userService.updateUser(userId, body);
            return ResponseEntity.ok(Map.of("message", "User updated successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/users/{userId}/status")
    public ResponseEntity<?> changeUserStatus(
            @PathVariable Long userId,
            @RequestBody UserStatusDto dto) {
        try {
            userService.changeUserStatus(userId, dto.getStatus());
            return ResponseEntity.ok(Map.of("message", "User status updated to " + dto.getStatus()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/users/{userId}/reset-password")
    public ResponseEntity<?> resetPassword(@PathVariable Long userId) {
        try {
            userService.resetPassword(userId);
            return ResponseEntity.ok(Map.of("message", "Password reset email triggered for user " + userId));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }
}
