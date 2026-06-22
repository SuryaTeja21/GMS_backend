package com.gms.backend.superadmin.userAccess.repository;

import com.gms.backend.superadmin.userAccess.entity.UserBranchAccess;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface UserBranchAccessRepository extends JpaRepository<UserBranchAccess, UUID> {

    @Modifying
    @Query("DELETE FROM UserBranchAccess uba WHERE uba.userId = :userId")
    void deleteByUserId(@Param("userId") UUID userId);

    List<UserBranchAccess> findByUserId(UUID userId);
}
