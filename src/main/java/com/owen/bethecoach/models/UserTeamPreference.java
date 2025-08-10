package com.owen.bethecoach.models;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "user_team_preferences")
public class UserTeamPreference {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "team_id")
    private Team favoriteTeam;

    private boolean receiveNotifications;
}
