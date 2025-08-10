package com.owen.bethecoach.repositories;

import com.owen.bethecoach.models.UserVotePackage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserVotePackageRepository extends JpaRepository<UserVotePackage, Long> {
    
    List<UserVotePackage> findByUserIdAndIsActiveTrue(Long userId);
    List<UserVotePackage> findByUserId(Long userId);
    
    @Query("SELECT uvp FROM UserVotePackage uvp WHERE uvp.userId = :userId AND uvp.isActive = true AND uvp.completeLineupsRemaining > 0")
    List<UserVotePackage> findActivePackagesWithCompleteLineups(@Param("userId") Long userId);
    
    @Query("SELECT uvp FROM UserVotePackage uvp WHERE uvp.userId = :userId AND uvp.isActive = true AND uvp.dailyVotesRemaining > 0 AND (uvp.dailyVoteExpiryDate IS NULL OR uvp.dailyVoteExpiryDate >= :today)")
    List<UserVotePackage> findActivePackagesWithDailyVotes(@Param("userId") Long userId, @Param("today") LocalDate today);
    
    @Query("SELECT uvp FROM UserVotePackage uvp WHERE uvp.userId = :userId AND uvp.isActive = true")
    List<UserVotePackage> findPackagesWithSubstitutionVoting(@Param("userId") Long userId);
    
    @Query("SELECT uvp FROM UserVotePackage uvp WHERE uvp.userId = :userId AND uvp.isActive = true")
    List<UserVotePackage> findPackagesWithStadiumEntry(@Param("userId") Long userId);
    
    Optional<UserVotePackage> findByUserIdAndPackageId(Long userId, Long packageId);
    Optional<UserVotePackage> findByUserIdAndVotePackageIdAndIsActiveTrue(Long userId, Long packageId);
} 