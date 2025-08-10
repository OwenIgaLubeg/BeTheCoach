package com.owen.bethecoach.repositories;

import com.owen.bethecoach.models.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PlayerRepository extends JpaRepository<Player, Long> {
    List<Player> findByTeamId(Long teamId);
    List<Player> findByPosition(String position);
    
    @Query("SELECT p FROM Player p WHERE p.team.id = ?1 AND p.position = ?2")
    List<Player> findByTeamAndPosition(Long teamId, String position);
    
    @Query("SELECT p FROM Player p WHERE p.team.name = ?1 ORDER BY p.jerseyNumber")
    List<Player> findByTeamNameOrderByJerseyNumber(String teamName);
    
    @Query("SELECT p FROM Player p WHERE p.team.id = ?1 ORDER BY p.jerseyNumber")
    List<Player> findByTeamIdOrderByJerseyNumber(Long teamId);
    
    @Query("SELECT p FROM Player p WHERE p.team.id = ?1 AND p.position = ?2 ORDER BY p.jerseyNumber")
    List<Player> findByTeamIdAndPositionOrderByJerseyNumber(Long teamId, String position);
    
    @Query("SELECT p, COUNT(v) as voteCount FROM Player p LEFT JOIN Vote v ON v.playerId = p.id " +
           "WHERE p.position = ?1 GROUP BY p ORDER BY voteCount DESC")
    List<Object[]> findPlayersWithVoteCountByPosition(String position);
}
