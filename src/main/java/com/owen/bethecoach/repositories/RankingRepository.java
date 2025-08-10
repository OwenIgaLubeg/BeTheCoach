package com.owen.bethecoach.repositories;

import com.owen.bethecoach.models.Ranking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RankingRepository extends JpaRepository<Ranking, Long> {
    Optional<Ranking> findByUserIdAndIsActiveTrue(Long userId);
    
    Page<Ranking> findByIsActiveTrueOrderByRankAsc(Pageable pageable);
    
    Page<Ranking> findByIsActiveTrueOrderByWeeklyRankAsc(Pageable pageable);
    
    Page<Ranking> findByIsActiveTrueOrderByMonthlyRankAsc(Pageable pageable);
    
    @Query("SELECT r FROM Ranking r WHERE r.isActive = true AND r.favoriteTeam = :team ORDER BY r.rank ASC")
    Page<Ranking> findByTeam(@Param("team") String team, Pageable pageable);
    
    @Query("SELECT r FROM Ranking r WHERE r.isActive = true AND r.rank <= 10 ORDER BY r.rank ASC")
    List<Ranking> findTopTenOverall();
    
    @Query("SELECT r FROM Ranking r WHERE r.isActive = true AND r.weeklyRank <= 10 ORDER BY r.weeklyRank ASC")
    List<Ranking> findTopTenWeekly();
    
    @Query("SELECT r FROM Ranking r WHERE r.isActive = true AND r.monthlyRank <= 10 ORDER BY r.monthlyRank ASC")
    List<Ranking> findTopTenMonthly();
    
    @Query("SELECT COUNT(r) FROM Ranking r WHERE r.isActive = true AND r.totalVotes > :votes")
    int countUsersAbove(@Param("votes") Integer votes);
}
