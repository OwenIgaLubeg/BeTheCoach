package com.owen.bethecoach.repositories;

import com.owen.bethecoach.models.Quiz;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    Page<Quiz> findByIsActiveTrueAndExpiresAtAfterOrderByCreatedAtDesc(
        LocalDateTime now, Pageable pageable);

    @Query("SELECT q FROM Quiz q WHERE q.isActive = true AND q.expiresAt > :now " +
           "AND (q.teamCategory = :team OR q.teamCategory = 'All Teams')")
    Page<Quiz> findActiveQuizzesByTeam(
        @Param("team") String team,
        @Param("now") LocalDateTime now,
        Pageable pageable);

    @Query("SELECT q FROM Quiz q WHERE q.isActive = true AND q.expiresAt > :now " +
           "AND q.category = :category")
    Page<Quiz> findActiveQuizzesByCategory(
        @Param("category") String category,
        @Param("now") LocalDateTime now,
        Pageable pageable);

    @Query("SELECT q FROM Quiz q WHERE q.isActive = true AND q.expiresAt > :now " +
           "AND q.difficultyLevel = :level")
    Page<Quiz> findActiveQuizzesByDifficulty(
        @Param("level") Integer level,
        @Param("now") LocalDateTime now,
        Pageable pageable);

    @Query("SELECT DISTINCT q.category FROM Quiz q WHERE q.isActive = true")
    List<String> findAllActiveCategories();

    @Query("SELECT DISTINCT q.teamCategory FROM Quiz q WHERE q.isActive = true")
    List<String> findAllActiveTeamCategories();
}
