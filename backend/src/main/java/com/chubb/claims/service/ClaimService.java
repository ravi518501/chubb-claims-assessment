package com.chubb.claims.service;

import com.chubb.claims.dto.ApiDtos.*;
import com.chubb.claims.entity.*;
import com.chubb.claims.dto.ApiDtos.AdditionalInfoRequest;
import org.springframework.security.access.AccessDeniedException;
import com.chubb.claims.repository.*;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class ClaimService {

 private final ClaimRepository claims;
 private final UserRepository users;
 private final ClaimHistoryRepository history;
 private final KafkaTemplate<String, Object> kafka;

 public ClaimService(
         ClaimRepository claims,
         UserRepository users,
         ClaimHistoryRepository history,
         KafkaTemplate<String, Object> kafka
 ) {
  this.claims = claims;
  this.users = users;
  this.history = history;
  this.kafka = kafka;
 }

 @Transactional
 public ClaimResponse create(CreateClaimRequest r, String email) {

  AppUser claimant = user(email);

  if (claimant.getRole() != Role.CLAIMANT) {
   throw new AccessDeniedException(
           "Only claimants can create claims"
   );
  }

  String ref = "CHB-" + System.currentTimeMillis() + "-"
          + ThreadLocalRandom.current().nextInt(100, 999);

  Claim c = claims.save(new Claim(
          ref,
          claimant,
          r.type(),
          r.incidentDescription(),
          r.incidentDate(),
          r.estimatedAmount()
  ));

  history.save(new ClaimHistory(
          c, claimant, c.getStatus(), "Claim submitted"
  ));

  publish("claim-submitted", c);

  return map(c);
 }

 @Transactional
 public ClaimResponse submitAdditionalInformation(
         String ref,
         AdditionalInfoRequest request,
         String actor) {

  AppUser claimant = user(actor);
  Claim claim = claim(ref);

  // Only the original claimant can provide information.
  if (!claim.getClaimant().getId().equals(claimant.getId())) {
   throw new AccessDeniedException(
           "You can only update your own claim"
   );
  }

  // Information can only be submitted when requested.
  if (claim.getStatus() != ClaimStatus.ADDITIONAL_INFO_REQUIRED) {
   throw new IllegalStateException(
           "Additional information has not been requested"
   );
  }

  claim.submitAdditionalInformation(request.information());

  history.save(new ClaimHistory(
          claim,
          claimant,
          ClaimStatus.UNDER_REVIEW,
          "Claimant submitted additional information"
  ));

  publish("claim-additional-info-submitted", claim);

  return map(claim);
 }

 @Transactional(readOnly = true)
 public List<ClaimResponse> list(String email, boolean officer) {
  List<Claim> data = officer
          ? claims.findAllByOrderByCreatedAtDesc()
          : claims.findByClaimantEmailOrderByCreatedAtDesc(email);

  return data.stream()
          .map(this::map)
          .toList();
 }

 @Transactional(readOnly = true)
 public ClaimResponse get(String ref, String email, boolean officer) {
  Claim c = claim(ref);

  if (!officer && !c.getClaimant().getEmail().equals(email)) {
   throw new NoSuchElementException("Claim not found");
  }

  return map(c);
 }

 @Transactional
 public ClaimResponse assign(String ref, Long officerId, String actor) {
  requireOfficer(actor);
  Claim c = claim(ref);
  if (c.getStatus() != ClaimStatus.SUBMITTED
          && c.getStatus() != ClaimStatus.UNDER_REVIEW) {
   throw new IllegalStateException(
           "Only submitted or under-review claims can be assigned"
   );
  }
  AppUser officer = users.findById(officerId)
          .orElseThrow(() -> new NoSuchElementException("Officer not found"));

  if (officer.getRole() != Role.OFFICER && officer.getRole() != Role.ADMIN) {
   throw new IllegalArgumentException("Selected user is not an officer");
  }

  c.assign(officer);
  history.save(new ClaimHistory(
          c,
          user(actor),
          c.getStatus(),
          "Assigned to " + officer.getFullName()
  ));
  publish("claim-assigned", c);
  return map(c);
 }


 @Transactional
 public ClaimResponse updateStatus(
         String ref,
         StatusRequest r,
         String actor) {

  AppUser officer = user(actor);

  if (officer.getRole() != Role.OFFICER
          && officer.getRole() != Role.ADMIN) {
   throw new AccessDeniedException(
           "Only claims officers can update claim status"
   );
  }

  Claim c = claim(ref);

  if (c.getStatus() != ClaimStatus.UNDER_REVIEW) {
   throw new IllegalStateException(
           "Only claims under review can be updated"
   );
  }

  if (r.status() != ClaimStatus.ADDITIONAL_INFO_REQUIRED) {
   throw new IllegalArgumentException(
           "Only ADDITIONAL_INFO_REQUIRED is allowed through this endpoint"
   );
  }

  c.changeStatus(ClaimStatus.ADDITIONAL_INFO_REQUIRED);

  history.save(new ClaimHistory(
          c,
          officer,
          ClaimStatus.ADDITIONAL_INFO_REQUIRED,
          r.note()
  ));

  publish("claim-status-changed", c);

  return map(c);
 }


 @Transactional
 public ClaimResponse decide(String ref, DecisionRequest r, String actor) {
  requireOfficer(actor);

  if (r.decision() != ClaimStatus.APPROVED
          && r.decision() != ClaimStatus.REJECTED) {
   throw new IllegalArgumentException(
           "Decision must be APPROVED or REJECTED"
   );
  }

  if (r.decision() == ClaimStatus.APPROVED
          && (r.approvedAmount() == null
          || r.approvedAmount().compareTo(BigDecimal.ZERO) <= 0)) {
   throw new IllegalArgumentException(
           "Approved amount must be greater than zero"
   );
  }

  Claim c = claim(ref);

  if (c.getStatus() != ClaimStatus.UNDER_REVIEW) {
   throw new IllegalStateException(
           "Only claims under review can be approved or rejected"
   );
  }

  if (r.decision() == ClaimStatus.REJECTED
          && r.approvedAmount() != null) {
   throw new IllegalArgumentException(
           "Rejected claims cannot have an approved amount"
   );
  }

  c.decide(r.decision(), r.approvedAmount(), r.reason());
  history.save(new ClaimHistory(
          c,
          user(actor),
          r.decision(),
          r.reason()
  ));
  publish("claim-decision-made", c);
  return map(c);
 }

 @Transactional(readOnly = true)
 public List<HistoryResponse> history(
         String ref,
         String email,
         boolean officer
 ) {
  get(ref, email, officer);

  return history.findByClaimReferenceNumberOrderByChangedAtAsc(ref)
          .stream()
          .map(h -> new HistoryResponse(
                  h.getStatus().name(),
                  h.getNote(),
                  h.getChangedBy().getFullName(),
                  h.getChangedAt()
          ))
          .toList();
 }


 @Transactional(readOnly = true)
 public DashboardResponse dashboard() {
  List<Claim> all = claims.findAll();

  BigDecimal exposure = all.stream()
          .filter(c -> c.getStatus() != ClaimStatus.REJECTED
                  && c.getStatus() != ClaimStatus.SETTLED)
          .map(c -> {
           if (c.getStatus() == ClaimStatus.APPROVED) {
            return c.getApprovedAmount() == null
                    ? BigDecimal.ZERO
                    : c.getApprovedAmount();
           }
           return c.getEstimatedAmount();
          })
          .reduce(BigDecimal.ZERO, BigDecimal::add);

  return new DashboardResponse(
          all.size(),
          count(all, ClaimStatus.SUBMITTED),
          count(all, ClaimStatus.UNDER_REVIEW),
          count(all, ClaimStatus.ADDITIONAL_INFO_REQUIRED),
          count(all, ClaimStatus.APPROVED),
          count(all, ClaimStatus.REJECTED),
          exposure
  );
 }


 private long count(List<Claim> all, ClaimStatus status) {
  return all.stream()
          .filter(c -> c.getStatus() == status)
          .count();
 }

 private Claim claim(String ref) {
  return claims.findByReferenceNumber(ref)
          .orElseThrow(() -> new NoSuchElementException(
                  "Claim not found: " + ref
          ));
 }

 private AppUser user(String email) {
  return users.findByEmail(email)
          .orElseThrow(() -> new NoSuchElementException("User not found"));
 }

 private void requireOfficer(String email) {

  Role role = user(email).getRole();

  if (role != Role.OFFICER && role != Role.ADMIN) {
   throw new AccessDeniedException(
           "Only claims officers can perform this action"
   );
  }
 }

 private ClaimResponse map(Claim c) {
  return new ClaimResponse(
          c.getId(),
          c.getReferenceNumber(),
          c.getClaimant().getFullName(),
          c.getClaimant().getEmail(),
          c.getAssignedOfficer() == null
                  ? null
                  : c.getAssignedOfficer().getFullName(),
          c.getType().name(),
          c.getStatus().name(),
          c.getIncidentDescription(),
          c.getIncidentDate(),
          c.getEstimatedAmount(),
          c.getApprovedAmount(),
          c.getDecisionReason(),
          c.getCreatedAt(),
          c.getUpdatedAt(),
          c.getAdditionalInformation()
  );
 }

 private void publish(String event, Claim c) {
  try {
   kafka.send(
           "claims.events",
           c.getReferenceNumber(),
           Map.of(
                   "event", event,
                   "referenceNumber", c.getReferenceNumber(),
                   "status", c.getStatus().name()
           )
   );
  } catch (Exception ignored) {
   // Local assessment remains usable when Kafka is unavailable.
  }
 }

 @Transactional
 public ClaimResponse settle(String ref, String actor) {

  requireOfficer(actor);

  Claim c = claim(ref);

  c.settle();

  history.save(new ClaimHistory(
          c,
          user(actor),
          ClaimStatus.SETTLED,
          "Approved claim successfully settled"
  ));

  publish("claim-settled", c);

  return map(c);
 }

}