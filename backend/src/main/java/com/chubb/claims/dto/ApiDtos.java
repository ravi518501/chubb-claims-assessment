package com.chubb.claims.dto;

import com.chubb.claims.entity.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public final class ApiDtos {
  private ApiDtos() {}
  public record RegisterRequest(@NotBlank String fullName,@Email @NotBlank String email,@NotBlank @Size(min=8) String password,@NotNull Role role) {}
  public record LoginRequest(@Email @NotBlank String email,@NotBlank String password) {}
  public record AuthResponse(String token, Long userId, String fullName, String email, Role role) {}
  public record CreateClaimRequest(@NotNull ClaimType type,@NotBlank @Size(max=3000) String incidentDescription,@NotNull LocalDate incidentDate,@NotNull @DecimalMin("0.01") BigDecimal estimatedAmount) {}
  public record AssignRequest(@NotNull Long officerId) {}
  public record StatusRequest(@NotNull ClaimStatus status,@Size(max=1000) String note) {}
  public record AdditionalInfoRequest(
          @NotBlank @Size(max = 3000) String information
  ) {}
  public record DecisionRequest(@NotNull ClaimStatus decision, BigDecimal approvedAmount,@NotBlank @Size(max=1000) String reason) {}
  public record ClaimResponse(Long id,String referenceNumber,String claimantName,String claimantEmail,String assignedOfficer,String type,String status,String incidentDescription,LocalDate incidentDate,BigDecimal estimatedAmount,BigDecimal approvedAmount,String decisionReason,Instant createdAt,Instant updatedAt,
                              String additionalInformation) {}
  public record HistoryResponse(String status,String note,String changedBy,Instant changedAt) {}
  public record DashboardResponse(long totalClaims,long submitted,long underReview,long additionalInfoRequired,long approved,long rejected,BigDecimal outstandingLiability) {}
public record OfficerOption(Long id, String fullName, String email) {}
  public record MessageResponse(String message) {}
}
