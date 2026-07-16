package com.gms.backend.hr.grievanceandexit.repository;

import com.gms.backend.hr.grievanceandexit.entity.FinalSettlement;
import org.springframework.data.jpa.repository.JpaRepository;

@org.springframework.stereotype.Repository("hrgrievanceandexitFinalSettlementRepository")
public interface FinalSettlementRepository extends JpaRepository<FinalSettlement, Long> {



}
