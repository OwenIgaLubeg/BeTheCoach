package com.owen.bethecoach.models;

import lombok.Data;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "payment_transactions")
public class PaymentTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "package_id")
    private VotePackage votePackage;

    @Column(name = "amount_usd", precision = 10, scale = 2)
    private BigDecimal amountUsd;

    @Column(name = "amount_tsh", precision = 10, scale = 2)
    private BigDecimal amountTsh;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false)
    private PaymentMethod paymentMethod;

    @Column(name = "transaction_id", unique = true)
    private String transactionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionStatus status;

    @Column(name = "payment_gateway_response", columnDefinition = "TEXT")
    private String paymentGatewayResponse;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum PaymentMethod {
        VISA, MASTERCARD, TIGO_MONEY, AIRTEL_MONEY
    }

    public enum TransactionStatus {
        PENDING, COMPLETED, FAILED, REFUNDED
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public String getDisplayAmount() {
        if (amountUsd != null) {
            return "$" + amountUsd;
        } else if (amountTsh != null) {
            return "Tshs " + amountTsh;
        }
        return "N/A";
    }

    public boolean isSuccessful() {
        return status == TransactionStatus.COMPLETED;
    }
}
