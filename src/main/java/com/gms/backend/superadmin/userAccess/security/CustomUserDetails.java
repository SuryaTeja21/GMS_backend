package com.gms.backend.superadmin.userAccess.security;

import com.gms.backend.superadmin.userAccess.entity.User;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.UUID;

@Data
public class CustomUserDetails implements UserDetails {

    private UUID id;
    private String email;
    private String password;
    private Collection<? extends GrantedAuthority> authorities;
    private boolean accountNonExpired;
    private boolean accountNonLocked;
    private boolean credentialsNonExpired;
    private boolean enabled;

    public static CustomUserDetails build(User user) {
        String roleSlug = user.getRole() != null ? user.getRole().toLowerCase().replace(" ", "-") : "";
        String authority = "ROLE_" + roleSlug.toUpperCase().replace("-", "_");

        boolean isAccountNonExpired = user.getDeletedAt() == null &&
                (user.getValidityExpiresAt() == null || !user.getValidityExpiresAt().isBefore(LocalDateTime.now()));

        boolean isEnabled = user.getDeletedAt() == null && "ACTIVE".equalsIgnoreCase(user.getStatus());

        return new CustomUserDetails(
                user.getId(),
                user.getEmail(),
                user.getPasswordHash(),
                Collections.singletonList(new SimpleGrantedAuthority(authority)),
                isAccountNonExpired,
                !Boolean.TRUE.equals(user.getIsLocked()),
                true,
                isEnabled
        );
    }

    public CustomUserDetails(UUID id, String email, String password,
                             Collection<? extends GrantedAuthority> authorities,
                             boolean accountNonExpired, boolean accountNonLocked,
                             boolean credentialsNonExpired, boolean enabled) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.authorities = authorities;
        this.accountNonExpired = accountNonExpired;
        this.accountNonLocked = accountNonLocked;
        this.credentialsNonExpired = credentialsNonExpired;
        this.enabled = enabled;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return accountNonExpired;
    }

    @Override
    public boolean isAccountNonLocked() {
        return accountNonLocked;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return credentialsNonExpired;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
