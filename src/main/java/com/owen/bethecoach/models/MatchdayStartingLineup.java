package com.owen.bethecoach.models;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "matchday_starting_lineups")
public class MatchdayStartingLineup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "matchday_team_id", nullable = false)
    private MatchdayTeam matchdayTeam;

    @ManyToOne
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Player.Position position;

    @Column(name = "formation_position")
    private String formationPosition; // e.g., "GK", "LB", "CB", "RB", "CM", "LW", "RW", "ST"

    @Column(name = "vote_count")
    private Integer voteCount = 0;

    @Column(name = "is_selected")
    private Boolean isSelected = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public void incrementVoteCount() {
        voteCount++;
    }

    public String getPlayerFullName() {
        return player.getFirstName() + " " + player.getLastName();
    }

    public String getDisplayPosition() {
        return position.name() + (formationPosition != null ? " (" + formationPosition + ")" : "");
    }
} 