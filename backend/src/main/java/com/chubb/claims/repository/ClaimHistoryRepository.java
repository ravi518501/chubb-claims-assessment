package com.chubb.claims.repository;
import com.chubb.claims.entity.ClaimHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ClaimHistoryRepository extends JpaRepository<ClaimHistory,Long>{ List<ClaimHistory> findByClaimReferenceNumberOrderByChangedAtAsc(String referenceNumber); }
