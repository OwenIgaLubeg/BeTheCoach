package com.owen.bethecoach.services;

import com.owen.bethecoach.models.PromoCode;
import com.owen.bethecoach.models.PromoCodeUse;
import com.owen.bethecoach.models.User;
import com.owen.bethecoach.repositories.PromoCodeRepository;
import com.owen.bethecoach.repositories.PromoCodeUseRepository;
import com.owen.bethecoach.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PromoCodeService {

    @Autowired
    private PromoCodeRepository promoCodeRepository;

    @Autowired
    private PromoCodeUseRepository promoCodeUseRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public RedeemResult redeemCode(Long userId, String code) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));

        Optional<PromoCode> promoOpt = promoCodeRepository.findByCodeAndIsActiveTrue(code);
        
        if (promoOpt.isEmpty()) {
            return new RedeemResult(false, "Invalid promo code");
        }

        PromoCode promo = promoOpt.get();

        // Validate promo code
        if (!promo.isValid()) {
            return new RedeemResult(false, "This promo code has expired or reached its usage limit");
        }

        // Check if user can use this type of code
        if (!promo.canBeUsedBy(user)) {
            return new RedeemResult(false, "You are not eligible to use this promo code");
        }

        // Check if user already used this code
        if (promoCodeUseRepository.existsByUserAndPromoCode(user, promo)) {
            return new RedeemResult(false, "You have already used this promo code");
        }

        // Create promo code use record
        PromoCodeUse use = PromoCodeUse.create(user, promo);
        promoCodeUseRepository.save(use);

        // Update promo code usage count
        promo.incrementUses();
        promoCodeRepository.save(promo);

        // Award votes to user
        user.setAvailableVotes(user.getAvailableVotes() + promo.getVoteReward());
        userRepository.save(user);

        return new RedeemResult(true, 
            String.format("Success! You received %d votes", promo.getVoteReward()));
    }

    @Transactional
    public PromoCode createPromoCode(String code, String description, Integer voteReward,
                                   Integer maxUses, LocalDateTime expiresAt, PromoCode.PromoType type) {
        PromoCode promo = new PromoCode();
        promo.setCode(code);
        promo.setDescription(description);
        promo.setVoteReward(voteReward);
        promo.setMaxUses(maxUses);
        promo.setCurrentUses(0);
        promo.setExpiresAt(expiresAt);
        promo.setActive(true);
        promo.setType(type);

        return promoCodeRepository.save(promo);
    }

    public List<PromoCode> getActivePromoCodes() {
        return promoCodeRepository.findValidPromoCodes(LocalDateTime.now());
    }

    public boolean isValidPromoCode(String code) {
        return promoCodeRepository.isValidPromoCode(code, LocalDateTime.now());
    }

    public static class RedeemResult {
        private final boolean success;
        private final String message;

        public RedeemResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }
    }
}
