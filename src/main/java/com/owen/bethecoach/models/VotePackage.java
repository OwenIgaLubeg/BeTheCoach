package com.owen.bethecoach.models;

import lombok.Data;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "vote_packages")
public class VotePackage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PackageName name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "price_usd", nullable = false, precision = 10, scale = 2)
    private BigDecimal priceUsd;

    @Column(name = "price_tsh", nullable = false, precision = 10, scale = 2)
    private BigDecimal priceTsh;

    @Column(name = "complete_lineup_votes", nullable = false)
    private Integer completeLineupVotes;

    @Column(name = "daily_votes_after_complete", nullable = false)
    private Integer dailyVotesAfterComplete;

    @Column(name = "daily_vote_duration_days", nullable = false)
    private Integer dailyVoteDurationDays;

    @Column(name = "allows_substitution_voting")
    private Boolean allowsSubstitutionVoting = false;

    @Column(name = "includes_stadium_entry")
    private Boolean includesStadiumEntry = false;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt;

    @Column(name = "updated_at")
    private java.time.LocalDateTime updatedAt;

    public enum PackageName {
        SILVER, GOLD, PLATINUM
    }

    @PrePersist
    protected void onCreate() {
        createdAt = java.time.LocalDateTime.now();
        updatedAt = java.time.LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = java.time.LocalDateTime.now();
    }

    public String getDisplayName() {
        return name.name() + " Package";
    }

    public String getPriceDisplay() {
        return "$" + priceUsd + " / Tshs " + priceTsh;
    }
}
