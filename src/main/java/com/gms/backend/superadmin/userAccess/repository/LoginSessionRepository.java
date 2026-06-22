package com.gms.backend.superadmin.userAccess.repository;

import com.gms.backend.superadmin.userAccess.entity.LoginSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LoginSessionRepository extends JpaRepository<LoginSession, UUID> {

    Optional<LoginSession> findBySessionToken(String sessionToken);

    long countByIsActiveTrue();

    @Query("SELECT COUNT(DISTINCT ls.userId) FROM LoginSession ls WHERE ls.isActive = true AND ls.lastActiveAt >= :since")
    long countRecentlyActive(@Param("since") LocalDateTime since);

    @Modifying
    @Query("UPDATE LoginSession ls SET ls.isActive = false, ls.expiresAt = :now WHERE ls.userId = :userId AND ls.isActive = true")
    void invalidateUserSessions(@Param("userId") UUID userId, @Param("now") LocalDateTime now);

    default void invalidateUserSessions(UUID userId) {
        invalidateUserSessions(userId, LocalDateTime.now());
    }
}
