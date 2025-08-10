package com.owen.bethecoach.repositories;

import com.owen.bethecoach.models.MatchdayStartingLineup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface MatchdayStartingLineupRepository extends JpaRepository<MatchdayStartingLineup, Long> {
    
    Optional<MatchdayStartingLineup> findByTeamIdAndMatchId(String teamId, String matchId);
    
    @Query("SELECT msl FROM MatchdayStartingLineup msl WHERE msl.teamName = :teamName")
    List<MatchdayStartingLineup> findByTeamName(@Param("teamName") String teamName);
    
    @Query("SELECT msl FROM MatchdayStartingLineup msl WHERE msl.teamName = :teamName AND msl.position = :position")
    List<MatchdayStartingLineup> findByTeamNameAndPosition(@Param("teamName") String teamName, @Param("position") String position);
    
    @Query("SELECT msl FROM MatchdayStartingLineup msl WHERE msl.teamName = :teamName AND msl.isCaptain = true")
    List<MatchdayStartingLineup> findCaptainsByTeamName(@Param("teamName") String teamName);
    
    @Query("SELECT msl FROM MatchdayStartingLineup msl WHERE msl.teamName = :teamName ORDER BY msl.jerseyNumber")
    List<MatchdayStartingLineup> findByTeamNameOrderByJerseyNumber(@Param("teamName") String teamName);
    
    @Query("DELETE FROM MatchdayStartingLineup msl WHERE msl.teamName = :teamName")
    void deleteByTeamName(@Param("teamName") String teamName);
    
    @Query("SELECT msl FROM MatchdayStartingLineup msl WHERE msl.createdAt > :since ORDER BY msl.createdAt DESC")
    List<MatchdayStartingLineup> findRecentLineups(@Param("since") LocalDateTime since);
    
    @Query("SELECT msl FROM MatchdayStartingLineup msl WHERE msl.teamName = :teamName AND msl.playerId = :playerId")
    Optional<MatchdayStartingLineup> findByTeamNameAndPlayerId(@Param("teamName") String teamName, @Param("playerId") Long playerId);
} 