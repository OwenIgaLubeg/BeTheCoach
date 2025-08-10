package com.owen.bethecoach.models;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "user_promo_code_usage")
public class UserPromoCodeUsage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "promo_code_id", nullable = false)
    private PromoCode promoCode;

    @Column(name = "complete_lineups_remaining", nullable = false)
    private Integer completeLineupsRemaining;

    @Column(name = "is_used")
    private Boolean isUsed = false;

    @Column(name = "used_at")
    private LocalDateTime usedAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public boolean hasCompleteLineupsRemaining() {
        return completeLineupsRemaining > 0;
    }

    public void useCompleteLineup() {
        if (hasCompleteLineupsRemaining()) {
            completeLineupsRemaining--;
            if (completeLineupsRemaining == 0) {
                isUsed = true;
                usedAt = LocalDateTime.now();
            }
        }
    }

    public boolean isExpired() {
        return isUsed || completeLineupsRemaining == 0;
    }
} 