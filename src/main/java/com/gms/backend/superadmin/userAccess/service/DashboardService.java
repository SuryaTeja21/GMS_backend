package com.gms.backend.superadmin.userAccess.service;

import com.gms.backend.superadmin.userAccess.dto.DashboardStatsResponse;
import com.gms.backend.superadmin.userAccess.repository.LoginSessionRepository;
import com.gms.backend.superadmin.userAccess.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final UserRepository userRepository;
    private final LoginSessionRepository loginSessionRepository;

    public DashboardStatsResponse getUserStats() {
        LocalDateTime fifteenMinutesAgo = LocalDateTime.now().minusMinutes(15);
        long activeNow = loginSessionRepository.countRecentlyActive(fifteenMinutesAgo);

        return DashboardStatsResponse.builder()
                .totalUsers(userRepository.countByDeletedAtIsNull())
                .activeNow(activeNow)
                .mfaEnabled(userRepository.countByMfaEnabledTrueAndDeletedAtIsNull())
                .lockedAccounts(userRepository.countByIsLockedTrueAndDeletedAtIsNull())
                .build();
    }
}
