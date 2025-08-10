package com.owen.bethecoach.repositories;

import com.owen.bethecoach.models.MatchdayTeam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MatchdayTeamRepository extends JpaRepository<MatchdayTeam, Long> {
    Optional<MatchdayTeam> findByTeamName(String teamName);
    List<MatchdayTeam> findByIsHomeTeam(boolean isHomeTeam);
    List<MatchdayTeam> findAllByOrderByCreatedAtDesc();
}
