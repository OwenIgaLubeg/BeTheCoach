package com.owen.bethecoach.models;

import lombok.Data;
import jakarta.persistence.*;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.Table;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PrePersist;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "promo_code_uses")
public class PromoCodeUse {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "promo_code_id", nullable = false)
    private PromoCode promoCode;

    @Column(nullable = false)
    private LocalDateTime usedAt;

    @Column(nullable = false)
    private Integer votesAwarded;

    public static PromoCodeUse create(User user, PromoCode promoCode) {
        PromoCodeUse use = new PromoCodeUse();
        use.setUser(user);
        use.setPromoCode(promoCode);
        use.setUsedAt(LocalDateTime.now());
        use.setVotesAwarded(promoCode.getVoteReward());
        return use;
    }
}
