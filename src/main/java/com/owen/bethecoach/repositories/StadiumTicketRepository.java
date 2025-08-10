package com.owen.bethecoach.repositories;

import com.owen.bethecoach.models.StadiumTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface StadiumTicketRepository extends JpaRepository<StadiumTicket, Long> {
    
    List<StadiumTicket> findByUserId(Long userId);
    
    Optional<StadiumTicket> findByTicketNumber(String ticketNumber);
    
    List<StadiumTicket> findByUserIdAndIsUsedFalse(Long userId);
    
    @Query("SELECT st FROM StadiumTicket st WHERE st.user.id = :userId AND st.isUsed = false AND (st.expiresAt IS NULL OR st.expiresAt > :now)")
    List<StadiumTicket> findValidTicketsForUser(@Param("userId") Long userId, @Param("now") LocalDateTime now);
    
    @Query("SELECT st FROM StadiumTicket st WHERE st.ticketType = 'PLATINUM_PACKAGE' AND st.user.id = :userId AND st.isUsed = false")
    List<StadiumTicket> findPlatinumPackageTickets(@Param("userId") Long userId);
    
    boolean existsByTicketNumber(String ticketNumber);
} 