package com.owen.bethecoach.repositories;

import com.owen.bethecoach.models.UserDailyVote;
import com.owen.bethecoach.models.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserDailyVoteRepository extends JpaRepository<UserDailyVote, Long> {
    
    Optional<UserDailyVote> findByUserIdAndTeamIdAndPositionAndVoteDate(
        Long userId, Long teamId, Player.Position position, LocalDate voteDate);
    
    List<UserDailyVote> findByUserIdAndVoteDate(Long userId, LocalDate voteDate);
    
    List<UserDailyVote> findByUserIdAndTeamIdAndVoteDate(Long userId, Long teamId, LocalDate voteDate);
    
    @Query("SELECT udv FROM UserDailyVote udv WHERE udv.user.id = :userId AND udv.voteDate = :voteDate AND udv.votesCast > 0")
    List<UserDailyVote> findVotesCastToday(@Param("userId") Long userId, @Param("voteDate") LocalDate voteDate);
    
    @Query("SELECT COUNT(udv) FROM UserDailyVote udv WHERE udv.user.id = :userId AND udv.team.id = :teamId AND udv.position = :position AND udv.voteDate = :voteDate")
    int countVotesForUserTeamPositionDate(@Param("userId") Long userId, @Param("teamId") Long teamId, 
                                         @Param("position") Player.Position position, @Param("voteDate") LocalDate voteDate);
} 