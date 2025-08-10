package com.owen.bethecoach.models;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "rankings")
public class Ranking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Integer totalVotes;

    @Column(nullable = false)
    private Integer weeklyVotes;

    @Column(nullable = false)
    private Integer monthlyVotes;

    @Column(nullable = false)
    private Integer rank;

    @Column(nullable = false)
    private Integer weeklyRank;

    @Column(nullable = false)
    private Integer monthlyRank;

    @Column(nullable = false)
    private String favoriteTeam;

    @Column(nullable = false)
    private LocalDateTime lastUpdated;

    @Column(nullable = false)
    private Boolean isActive = true;

    // Achievement badges
    private Boolean topVoterBadge = false;
    private Boolean consistentVoterBadge = false;
    private Boolean teamSupporterBadge = false;
}
