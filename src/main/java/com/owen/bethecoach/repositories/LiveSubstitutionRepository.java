package com.owen.bethecoach.repositories;

import com.owen.bethecoach.models.LiveSubstitution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LiveSubstitutionRepository extends JpaRepository<LiveSubstitution, Long> {
    
    Optional<LiveSubstitution> findByTeamIdAndMatchId(String teamId, String matchId);
    
    @Query("SELECT ls FROM LiveSubstitution ls WHERE ls.isActive = true")
    List<LiveSubstitution> findByIsActiveTrue();
    
    @Query("SELECT ls FROM LiveSubstitution ls WHERE ls.teamName = :teamName AND ls.isActive = true")
    List<LiveSubstitution> findByTeamNameAndIsActiveTrue(@Param("teamName") String teamName);
    
    @Query("SELECT ls FROM LiveSubstitution ls WHERE ls.substitutionType = :substitutionType AND ls.isActive = true")
    List<LiveSubstitution> findBySubstitutionTypeAndIsActiveTrue(@Param("substitutionType") String substitutionType);
    
    @Query("SELECT ls FROM LiveSubstitution ls WHERE ls.createdAt > :since ORDER BY ls.createdAt DESC")
    List<LiveSubstitution> findRecentSubstitutions(@Param("since") LocalDateTime since);
    
    @Query("SELECT ls FROM LiveSubstitution ls WHERE ls.teamName = :teamName AND ls.playerOutId = :playerId AND ls.isActive = true")
    List<LiveSubstitution> findSubstitutionsByPlayerOut(@Param("teamName") String teamName, @Param("playerId") Long playerId);
    
    @Query("SELECT ls FROM LiveSubstitution ls WHERE ls.teamName = :teamName AND ls.playerInId = :playerId AND ls.isActive = true")
    List<LiveSubstitution> findSubstitutionsByPlayerIn(@Param("teamName") String teamName, @Param("playerId") Long playerId);
}
