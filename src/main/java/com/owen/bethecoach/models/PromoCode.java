package com.owen.bethecoach.models;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "promo_codes")
public class PromoCode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "complete_lineup_votes", nullable = false)
    private Integer completeLineupVotes = 3; // Default 3 complete lineups

    @Column(name = "max_uses")
    private Integer maxUses;

    @Column(name = "current_uses")
    private Integer currentUses = 0;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public boolean isValid() {
        return isActive &&
               LocalDateTime.now().isBefore(expiresAt) &&
               (maxUses == null || currentUses < maxUses);
    }

    public void incrementUses() {
        if (currentUses == null) {
            currentUses = 1;
        } else {
            currentUses++;
        }
    }

    public boolean canBeUsed() {
        return isValid() && (maxUses == null || currentUses < maxUses);
    }
}
