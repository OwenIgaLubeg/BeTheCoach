package com.owen.bethecoach.repositories;

import com.owen.bethecoach.models.PromoCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PromoCodeRepository extends JpaRepository<PromoCode, Long> {
    Optional<PromoCode> findByCodeAndIsActiveTrue(String code);
    
    List<PromoCode> findByIsActiveTrueAndExpiresAtAfter(LocalDateTime now);
    
    @Query("SELECT p FROM PromoCode p WHERE p.isActive = true AND p.expiresAt > :now " +
           "AND (p.maxUses IS NULL OR p.currentUses < p.maxUses)")
    List<PromoCode> findValidPromoCodes(@Param("now") LocalDateTime now);
    
    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END FROM PromoCode p " +
           "WHERE p.code = :code AND p.isActive = true AND p.expiresAt > :now " +
           "AND (p.maxUses IS NULL OR p.currentUses < p.maxUses)")
    boolean isValidPromoCode(@Param("code") String code, @Param("now") LocalDateTime now);
    
    @Query("SELECT p FROM PromoCode p WHERE p.code = :code AND p.isActive = true AND p.expiresAt > :now " +
           "AND (p.maxUses IS NULL OR p.currentUses < p.maxUses)")
    Optional<PromoCode> findValidPromoCodeByCode(@Param("code") String code, @Param("now") LocalDateTime now);
    
    List<PromoCode> findByIsActiveTrue();
    
    @Query("SELECT p FROM PromoCode p WHERE p.currentUses >= p.maxUses")
    List<PromoCode> findExhaustedPromoCodes();
}
