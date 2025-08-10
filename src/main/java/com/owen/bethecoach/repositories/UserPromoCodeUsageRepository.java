package com.owen.bethecoach.repositories;

import com.owen.bethecoach.models.UserPromoCodeUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserPromoCodeUsageRepository extends JpaRepository<UserPromoCodeUsage, Long> {
    
    Optional<UserPromoCodeUsage> findByUserIdAndPromoCodeId(Long userId, Long promoCodeId);
    
    List<UserPromoCodeUsage> findByUserIdAndIsUsedFalse(Long userId);
    
    @Query("SELECT upcu FROM UserPromoCodeUsage upcu WHERE upcu.user.id = :userId AND upcu.isUsed = false AND upcu.completeLineupsRemaining > 0")
    List<UserPromoCodeUsage> findActivePromoCodeUsage(@Param("userId") Long userId);
    
    @Query("SELECT COUNT(upcu) FROM UserPromoCodeUsage upcu WHERE upcu.promoCode.id = :promoCodeId")
    int countUsageByPromoCodeId(@Param("promoCodeId") Long promoCodeId);
    
    boolean existsByUserIdAndPromoCodeId(Long userId, Long promoCodeId);
} 