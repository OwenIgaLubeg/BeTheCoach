package com.owen.bethecoach.models;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MatchdayTeam {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String teamId;
    private String matchId;
    private LocalDateTime matchKickoff;
    
    @OneToMany(mappedBy = "matchdayTeam", cascade = CascadeType.ALL)
    private List<MatchdayPlayer> selectedPlayers;

    @OneToOne(cascade = CascadeType.ALL)
    private User headCoach;

    @OneToOne(cascade = CascadeType.ALL)
    private User assistantCoach;

    private boolean isFinalized;
    private LocalDateTime lastUpdateTime;
    private LocalDateTime votingEndTime; // 2 days before kickoff

    @PrePersist
    @PreUpdate
    private void updateTimestamp() {
        lastUpdateTime = LocalDateTime.now();
        if (matchKickoff != null && votingEndTime == null) {
            votingEndTime = matchKickoff.minusDays(2);
        }
    }
}
