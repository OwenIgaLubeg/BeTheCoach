package com.owen.bethecoach.services;

import com.owen.bethecoach.models.*;
import com.owen.bethecoach.repositories.*;
import com.stripe.Stripe;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class PaymentService {

    @Value("${stripe.secret.key:sk_test_placeholder}")
    private String stripeSecretKey;

    @Value("${mobile.money.api.key:mobile_money_placeholder}")
    private String mobileMoneyApiKey;

    @Autowired
    private PaymentTransactionRepository transactionRepository;

    @Autowired
    private VotePackageRepository votePackageRepository;

    @Autowired
    private UserRepository userRepository;

    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeSecretKey;
    }

    @Transactional
    public boolean processPayment(PaymentTransaction transaction) {
        try {
            // Simulate payment processing
            // In production, this would integrate with actual payment gateways
            
            if (transaction.getPaymentMethod() == PaymentTransaction.PaymentMethod.VISA || 
                transaction.getPaymentMethod() == PaymentTransaction.PaymentMethod.MASTERCARD) {
                return processCardPayment(transaction);
            } else if (transaction.getPaymentMethod() == PaymentTransaction.PaymentMethod.TIGO_MONEY || 
                       transaction.getPaymentMethod() == PaymentTransaction.PaymentMethod.AIRTEL_MONEY) {
                return processMobileMoneyPayment(transaction);
            }
            
            return false;
        } catch (Exception e) {
            transaction.setStatus(PaymentTransaction.TransactionStatus.FAILED);
            transactionRepository.save(transaction);
            return false;
        }
    }

    private boolean processCardPayment(PaymentTransaction transaction) {
        try {
            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(transaction.getAmountUsd().multiply(new BigDecimal("100")).longValue())
                .setCurrency("usd")
                .setDescription("Vote package payment")
                .putMetadata("user_id", transaction.getUser().getId().toString())
                .putMetadata("package_id", transaction.getVotePackage().getId().toString())
                .build();

            PaymentIntent intent = PaymentIntent.create(params);
            
            // Simulate successful payment
            transaction.setStatus(PaymentTransaction.TransactionStatus.COMPLETED);
            transaction.setTransactionId(intent.getId());
            transaction.setCompletedAt(LocalDateTime.now());
            transactionRepository.save(transaction);
            
            return true;
        } catch (Exception e) {
            transaction.setStatus(PaymentTransaction.TransactionStatus.FAILED);
            transactionRepository.save(transaction);
            return false;
        }
    }

    private boolean processMobileMoneyPayment(PaymentTransaction transaction) {
        try {
            // Simulate mobile money payment processing
            String transactionId = "MM" + System.currentTimeMillis();
            
            transaction.setStatus(PaymentTransaction.TransactionStatus.COMPLETED);
            transaction.setTransactionId(transactionId);
            transaction.setCompletedAt(LocalDateTime.now());
            transactionRepository.save(transaction);
            
            return true;
        } catch (Exception e) {
            transaction.setStatus(PaymentTransaction.TransactionStatus.FAILED);
            transactionRepository.save(transaction);
            return false;
        }
    }

    @Transactional
    public PaymentTransaction initiateCardPayment(Long userId, Long packageId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        VotePackage votePackage = votePackageRepository.findById(packageId)
            .orElseThrow(() -> new RuntimeException("Vote package not found"));

        try {
            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(votePackage.getPriceUsd().multiply(new BigDecimal("100")).longValue())
                .setCurrency("usd")
                .setDescription("Vote package: " + votePackage.getName())
                .putMetadata("user_id", userId.toString())
                .putMetadata("package_id", packageId.toString())
                .build();

            PaymentIntent intent = PaymentIntent.create(params);

            PaymentTransaction transaction = new PaymentTransaction();
            transaction.setUser(user);
            transaction.setVotePackage(votePackage);
            transaction.setAmountUsd(votePackage.getPriceUsd());
            transaction.setAmountTsh(votePackage.getPriceTsh());
            transaction.setPaymentMethod(PaymentTransaction.PaymentMethod.VISA);
            transaction.setStatus(PaymentTransaction.TransactionStatus.PENDING);
            transaction.setTransactionId(intent.getId());

            return transactionRepository.save(transaction);

        } catch (Exception e) {
            throw new RuntimeException("Failed to initiate card payment", e);
        }
    }

    @Transactional
    public PaymentTransaction initiateMobileMoneyPayment(Long userId, Long packageId, String phoneNumber) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        VotePackage votePackage = votePackageRepository.findById(packageId)
            .orElseThrow(() -> new RuntimeException("Vote package not found"));

        // Initialize mobile money payment
        String transactionId = initiateMobileMoneyRequest(phoneNumber, votePackage.getPriceUsd());

        PaymentTransaction transaction = new PaymentTransaction();
        transaction.setUser(user);
        transaction.setVotePackage(votePackage);
        transaction.setAmountUsd(votePackage.getPriceUsd());
        transaction.setAmountTsh(votePackage.getPriceTsh());
        transaction.setPaymentMethod(PaymentTransaction.PaymentMethod.TIGO_MONEY);
        transaction.setStatus(PaymentTransaction.TransactionStatus.PENDING);
        transaction.setTransactionId(transactionId);

        return transactionRepository.save(transaction);
    }

    private String initiateMobileMoneyRequest(String phoneNumber, BigDecimal amount) {
        // Implement mobile money API integration here
        // This is a placeholder for the actual mobile money API call
        return "MM" + System.currentTimeMillis();
    }

    @Transactional
    public void handlePaymentWebhook(String paymentId, String status) {
        PaymentTransaction transaction = transactionRepository.findByTransactionId(paymentId)
            .orElseThrow(() -> new RuntimeException("Transaction not found"));

        PaymentTransaction.TransactionStatus newStatus = switch (status) {
            case "succeeded" -> PaymentTransaction.TransactionStatus.COMPLETED;
            case "failed" -> PaymentTransaction.TransactionStatus.FAILED;
            default -> transaction.getStatus();
        };

        if (newStatus == PaymentTransaction.TransactionStatus.COMPLETED && 
            transaction.getStatus() != PaymentTransaction.TransactionStatus.COMPLETED) {
            
            // Award votes to user
            User user = transaction.getUser();
            VotePackage votePackage = transaction.getVotePackage();
            
            user.setAvailableVotes(user.getAvailableVotes() + votePackage.getCompleteLineupVotes());
            userRepository.save(user);
            
            // Update transaction
            transaction.setStatus(newStatus);
            transaction.setCompletedAt(LocalDateTime.now());
            transactionRepository.save(transaction);
        }
    }

    public Map<String, Object> getPaymentStatus(String transactionId) {
        PaymentTransaction transaction = transactionRepository.findByTransactionId(transactionId)
            .orElseThrow(() -> new RuntimeException("Transaction not found"));

        Map<String, Object> status = new HashMap<>();
        status.put("status", transaction.getStatus());
        status.put("amount", transaction.getAmountUsd());
        status.put("votes", transaction.getVotePackage().getCompleteLineupVotes());
        
        if (transaction.getStatus() == PaymentTransaction.TransactionStatus.COMPLETED) {
            status.put("completedAt", transaction.getCompletedAt());
        }

        return status;
    }
}
