package com.owen.bethecoach.repositories;

import com.owen.bethecoach.models.QuizAttempt;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    List<QuizAttempt> findByUserIdAndQuizId(Long userId, Long quizId);

    Page<QuizAttempt> findByUserIdOrderByStartTimeDesc(Long userId, Pageable pageable);

    @Query("SELECT COUNT(a) FROM QuizAttempt a WHERE a.quiz.id = :quizId AND a.passed = true")
    long countPassedAttempts(@Param("quizId") Long quizId);

    @Query("SELECT COUNT(a) FROM QuizAttempt a WHERE a.quiz.id = :quizId")
    long countTotalAttempts(@Param("quizId") Long quizId);

    @Query("SELECT AVG(a.score) FROM QuizAttempt a WHERE a.quiz.id = :quizId AND a.completed = true")
    Double getAverageScore(@Param("quizId") Long quizId);

    Optional<QuizAttempt> findFirstByUserIdAndQuizIdAndCompletedTrueOrderByScoreDesc(
        Long userId, Long quizId);

    @Query("SELECT a FROM QuizAttempt a WHERE a.quiz.id = :quizId AND a.completed = true " +
           "ORDER BY a.score DESC, a.endTime ASC")
    Page<QuizAttempt> findTopScores(@Param("quizId") Long quizId, Pageable pageable);

    @Query("SELECT COUNT(DISTINCT a.user.id) FROM QuizAttempt a WHERE a.quiz.id = :quizId")
    long countUniqueParticipants(@Param("quizId") Long quizId);
}
