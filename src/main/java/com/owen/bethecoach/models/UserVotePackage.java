package com.owen.bethecoach.models;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "user_vote_packages")
public class UserVotePackage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "package_id", nullable = false)
    private VotePackage votePackage;

    @Column(name = "complete_lineups_remaining", nullable = false)
    private Integer completeLineupsRemaining;

    @Column(name = "daily_votes_remaining", nullable = false)
    private Integer dailyVotesRemaining;

    @Column(name = "daily_vote_expiry_date")
    private LocalDate dailyVoteExpiryDate;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "purchased_at")
    private LocalDateTime purchasedAt;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @PrePersist
    protected void onCreate() {
        purchasedAt = LocalDateTime.now();
    }

    public boolean hasCompleteLineupsRemaining() {
        return completeLineupsRemaining > 0;
    }

    public boolean hasDailyVotesRemaining() {
        return dailyVotesRemaining > 0 && 
               (dailyVoteExpiryDate == null || LocalDate.now().isBefore(dailyVoteExpiryDate));
    }

    public void useCompleteLineup() {
        if (hasCompleteLineupsRemaining()) {
            completeLineupsRemaining--;
        }
    }

    public void useDailyVote() {
        if (hasDailyVotesRemaining()) {
            dailyVotesRemaining--;
        }
    }
} 