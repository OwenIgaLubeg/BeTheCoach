package com.owen.bethecoach.repositories;

import com.owen.bethecoach.models.PaymentTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {
    Optional<PaymentTransaction> findByTransactionId(String transactionId);
    
    List<PaymentTransaction> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    @Query("SELECT t FROM PaymentTransaction t WHERE t.status = 'COMPLETED' " +
           "AND t.createdAt >= :startDate AND t.createdAt <= :endDate")
    List<PaymentTransaction> findCompletedTransactionsInDateRange(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT COUNT(DISTINCT t.user.id) FROM PaymentTransaction t " +
           "WHERE t.status = 'COMPLETED' AND t.createdAt >= :since")
    Long countUniquePayingUsers(@Param("since") LocalDateTime since);
}
