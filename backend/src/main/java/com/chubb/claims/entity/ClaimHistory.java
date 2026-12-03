package com.chubb.claims.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="claim_history")
public class ClaimHistory {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) private Claim claim;
    @ManyToOne(optional=false) private AppUser changedBy;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private ClaimStatus status;
    @Column(length=1000) private String note;
    @Column(nullable=false) private Instant changedAt=Instant.now();
    protected ClaimHistory(){}
    public ClaimHistory(Claim claim, AppUser changedBy, ClaimStatus status, String note){this.claim=claim;this.changedBy=changedBy;this.status=status;this.note=note;}
    public Long getId(){return id;} public Claim getClaim(){return claim;} public AppUser getChangedBy(){return changedBy;} public ClaimStatus getStatus(){return status;} public String getNote(){return note;} public Instant getChangedAt(){return changedAt;}
}
