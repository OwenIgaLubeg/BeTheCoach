package com.owen.bethecoach.repositories;

import com.owen.bethecoach.models.LiveSubstitutionVote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LiveSubstitutionVoteRepository extends JpaRepository<LiveSubstitutionVote, Long> {
    
    @Query("SELECT lsv FROM LiveSubstitutionVote lsv WHERE lsv.userId = :userId AND lsv.substitutionId = :substitutionId")
    Optional<LiveSubstitutionVote> findByUserIdAndSubstitutionId(@Param("userId") Long userId, @Param("substitutionId") Long substitutionId);
    
    @Query("SELECT COUNT(lsv) FROM LiveSubstitutionVote lsv WHERE lsv.substitutionId = :substitutionId AND lsv.voteType = :voteType")
    long countBySubstitutionIdAndVoteType(@Param("substitutionId") Long substitutionId, @Param("voteType") String voteType);
    
    @Query("SELECT lsv FROM LiveSubstitutionVote lsv WHERE lsv.substitutionId = :substitutionId")
    List<LiveSubstitutionVote> findBySubstitutionId(@Param("substitutionId") Long substitutionId);
    
    @Query("SELECT lsv FROM LiveSubstitutionVote lsv WHERE lsv.userId = :userId")
    List<LiveSubstitutionVote> findByUserId(@Param("userId") Long userId);
    
    @Query("SELECT lsv FROM LiveSubstitutionVote lsv WHERE lsv.votedAt > :since ORDER BY lsv.votedAt DESC")
    List<LiveSubstitutionVote> findRecentVotes(@Param("since") LocalDateTime since);
    
    @Query("SELECT lsv FROM LiveSubstitutionVote lsv WHERE lsv.substitutionId = :substitutionId AND lsv.voteType = :voteType ORDER BY lsv.votedAt DESC")
    List<LiveSubstitutionVote> findBySubstitutionIdAndVoteTypeOrderByVotedAtDesc(@Param("substitutionId") Long substitutionId, @Param("voteType") String voteType);
}
