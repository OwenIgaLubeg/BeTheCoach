package com.owen.bethecoach.models;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "coaching_staff_candidates")
public class CoachingStaffCandidate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Position position;

    @Column(name = "total_votes_cast")
    private Integer totalVotesCast = 0;

    @Column(name = "is_selected")
    private Boolean isSelected = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public enum Position {
        HEAD_COACH, ASSISTANT_COACH
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public void incrementVotesCast() {
        totalVotesCast++;
    }

    public String getDisplayName() {
        return user.getFullName() + " - " + position.name().replace("_", " ");
    }
} 