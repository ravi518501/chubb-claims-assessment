package com.chubb.claims.repository;
import com.chubb.claims.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface ClaimRepository extends JpaRepository<Claim,Long>{ Optional<Claim> findByReferenceNumber(String referenceNumber); List<Claim> findByClaimantEmailOrderByCreatedAtDesc(String email); List<Claim> findAllByOrderByCreatedAtDesc(); long countByStatus(ClaimStatus status); }
