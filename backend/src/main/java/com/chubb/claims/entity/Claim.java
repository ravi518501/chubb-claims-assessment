package com.chubb.claims.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity @Table(name="claims", indexes={@Index(name="idx_claim_reference", columnList="referenceNumber", unique=true), @Index(name="idx_claim_status", columnList="status")})
public class Claim {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, unique=true) private String referenceNumber;
    @ManyToOne(optional=false, fetch=FetchType.LAZY) private AppUser claimant;
    @ManyToOne(fetch=FetchType.LAZY) private AppUser assignedOfficer;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private ClaimType type;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private ClaimStatus status = ClaimStatus.SUBMITTED;
    @Column(nullable=false) private String incidentDescription;
    @Column(nullable=false) private LocalDate incidentDate;
    @Column(nullable=false, precision=14, scale=2) private BigDecimal estimatedAmount;
    @Column(precision=14, scale=2) private BigDecimal approvedAmount;
    private String decisionReason;
    @Column(length = 3000)
    private String additionalInformation;
    @Column(nullable=false) private Instant createdAt = Instant.now();
    @Column(nullable=false) private Instant updatedAt = Instant.now();
    @Version private Long version;
    protected Claim() {}
    public Claim(String referenceNumber, AppUser claimant, ClaimType type, String incidentDescription, LocalDate incidentDate, BigDecimal estimatedAmount) { this.referenceNumber=referenceNumber; this.claimant=claimant; this.type=type; this.incidentDescription=incidentDescription; this.incidentDate=incidentDate; this.estimatedAmount=estimatedAmount; }
    @PreUpdate void onUpdate(){updatedAt=Instant.now();}
    public void assign(AppUser officer){assignedOfficer=officer; if(status==ClaimStatus.SUBMITTED) status=ClaimStatus.UNDER_REVIEW;}
    public void changeStatus(ClaimStatus next){status=next;}
    public void decide(ClaimStatus decision, BigDecimal amount, String reason){status=decision; approvedAmount=amount; decisionReason=reason;}
    public Long getId(){return id;} public String getReferenceNumber(){return referenceNumber;} public AppUser getClaimant(){return claimant;} public AppUser getAssignedOfficer(){return assignedOfficer;} public ClaimType getType(){return type;} public ClaimStatus getStatus(){return status;} public String getIncidentDescription(){return incidentDescription;} public LocalDate getIncidentDate(){return incidentDate;} public BigDecimal getEstimatedAmount(){return estimatedAmount;} public BigDecimal getApprovedAmount(){return approvedAmount;} public String getDecisionReason(){return decisionReason;} public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
    public void submitAdditionalInformation(String information) {
        this.additionalInformation = information;
        this.status = ClaimStatus.UNDER_REVIEW;
    }
    public String getAdditionalInformation() {
        return additionalInformation;
    }

    public void settle() {
        if (status != ClaimStatus.APPROVED) {
            throw new IllegalStateException(
                    "Only approved claims can be settled"
            );
        }

        status = ClaimStatus.SETTLED;
    }
}
