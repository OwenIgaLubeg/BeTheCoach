package com.owen.bethecoach.repositories;

import com.owen.bethecoach.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByPhoneNumber(String phoneNumber);
    boolean existsByEmail(String email);
    boolean existsByPhoneNumber(String phoneNumber);
    
    @Query("SELECT u FROM User u WHERE u.email = :email AND u.emailVerificationCode = :code AND u.verificationCodeExpiresAt > :now")
    Optional<User> findByEmailAndVerificationCode(@Param("email") String email, @Param("code") String code, @Param("now") LocalDateTime now);
    
    @Query("SELECT u FROM User u WHERE u.phoneNumber = :phoneNumber AND u.phoneVerificationCode = :code AND u.verificationCodeExpiresAt > :now")
    Optional<User> findByPhoneAndVerificationCode(@Param("phoneNumber") String phoneNumber, @Param("code") String code, @Param("now") LocalDateTime now);
    
    List<User> findByIsEmailVerifiedFalse();
    List<User> findByIsPhoneVerifiedFalse();
    
    @Query("SELECT u FROM User u WHERE u.isActive = true ORDER BY u.totalVotesCast DESC")
    List<User> findTopVoters();
    
    @Query("SELECT u FROM User u WHERE u.isActive = true ORDER BY u.quizPoints DESC")
    List<User> findTopQuizPerformers();
}
