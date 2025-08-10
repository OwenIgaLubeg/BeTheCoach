package com.owen.bethecoach.models;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "live_substitutions")
public class LiveSubstitution {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "matchday_team_id", nullable = false)
    private MatchdayTeam matchdayTeam;

    @ManyToOne
    @JoinColumn(name = "player_out_id", nullable = false)
    private Player playerOut;

    @ManyToOne
    @JoinColumn(name = "player_in_id", nullable = false)
    private Player playerIn;

    @Column(name = "substitution_time")
    private Integer substitutionTime; // Minute of substitution

    @Column(name = "is_processed")
    private Boolean isProcessed = false;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public void markAsProcessed() {
        isProcessed = true;
        processedAt = LocalDateTime.now();
    }

    public String getPlayerOutFullName() {
        return playerOut.getFirstName() + " " + playerOut.getLastName();
    }

    public String getPlayerInFullName() {
        return playerIn.getFirstName() + " " + playerIn.getLastName();
    }
}
