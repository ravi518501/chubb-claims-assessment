package com.chubb.claims.service;

import com.chubb.claims.entity.AppUser;
import com.chubb.claims.entity.Claim;
import com.chubb.claims.entity.ClaimStatus;
import com.chubb.claims.entity.ClaimType;
import com.chubb.claims.entity.Role;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ClaimStatusTest {

    private AppUser createClaimant() {
        return new AppUser(
                "customer@test.com",
                "encoded-password",
                "Test Claimant",
                Role.CLAIMANT
        );
    }

    private Claim createClaim() {
        return new Claim(
                "CHB-TEST-001",
                createClaimant(),
                ClaimType.MOTOR,
                "Vehicle accident damage",
                LocalDate.of(2026, 12, 1),
                new BigDecimal("50000.00")
        );
    }

    @Test
    void newClaimShouldHaveSubmittedStatus() {
        Claim claim = createClaim();

        assertEquals(ClaimStatus.SUBMITTED, claim.getStatus());
    }

    @Test
    void assigningOfficerShouldMoveClaimToUnderReview() {
        Claim claim = createClaim();

        AppUser officer = new AppUser(
                "officer@test.com",
                "encoded-password",
                "Test Officer",
                Role.OFFICER
        );

        claim.assign(officer);

        assertEquals(ClaimStatus.UNDER_REVIEW, claim.getStatus());
        assertEquals(officer, claim.getAssignedOfficer());
    }

    @Test
    void requestingAdditionalInformationShouldUpdateStatus() {
        Claim claim = createClaim();

        claim.changeStatus(ClaimStatus.ADDITIONAL_INFO_REQUIRED);

        assertEquals(
                ClaimStatus.ADDITIONAL_INFO_REQUIRED,
                claim.getStatus()
        );
    }

    @Test
    void submittingAdditionalInformationShouldReturnClaimToUnderReview() {
        Claim claim = createClaim();

        claim.changeStatus(ClaimStatus.ADDITIONAL_INFO_REQUIRED);
        claim.submitAdditionalInformation("Repair estimate and photographs");

        assertEquals(ClaimStatus.UNDER_REVIEW, claim.getStatus());
        assertEquals(
                "Repair estimate and photographs",
                claim.getAdditionalInformation()
        );
    }

    @Test
    void approvedClaimShouldBeEligibleForSettlement() {
        Claim claim = createClaim();

        claim.changeStatus(ClaimStatus.UNDER_REVIEW);
        claim.decide(
                ClaimStatus.APPROVED,
                new BigDecimal("45000.00"),
                "Claim approved after assessment"
        );

        assertEquals(ClaimStatus.APPROVED, claim.getStatus());
        assertEquals(
                new BigDecimal("45000.00"),
                claim.getApprovedAmount()
        );

        claim.settle();

        assertEquals(ClaimStatus.SETTLED, claim.getStatus());
    }

    @Test
    void rejectedClaimShouldNotBeSettled() {
        Claim claim = createClaim();

        claim.changeStatus(ClaimStatus.UNDER_REVIEW);
        claim.decide(
                ClaimStatus.REJECTED,
                null,
                "Insufficient evidence"
        );

        assertEquals(ClaimStatus.REJECTED, claim.getStatus());

        assertThrows(
                IllegalStateException.class,
                claim::settle
        );
    }
}