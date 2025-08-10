package com.owen.bethecoach.config;

import com.owen.bethecoach.models.VotePackage;
import com.owen.bethecoach.repositories.VotePackageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;

@Configuration
public class PaymentConfig {

    @Value("${vote.package.basic.votes}")
    private Integer basicVotes;

    @Value("${vote.package.basic.price}")
    private BigDecimal basicPrice;

    @Value("${vote.package.premium.votes}")
    private Integer premiumVotes;

    @Value("${vote.package.premium.price}")
    private BigDecimal premiumPrice;

    @Value("${vote.package.ultimate.votes}")
    private Integer ultimateVotes;

    @Value("${vote.package.ultimate.price}")
    private BigDecimal ultimatePrice;

    @Autowired
    private VotePackageRepository votePackageRepository;

    @Bean
    public CommandLineRunner initializeVotePackages() {
        return args -> {
            // Only initialize if no packages exist
            if (votePackageRepository.count() == 0) {
                // Basic Package
                VotePackage basic = new VotePackage();
                basic.setName("Basic Package");
                basic.setVotes(basicVotes);
                basic.setPrice(basicPrice);
                basic.setDescription("Perfect for casual voters");
                basic.setActive(true);
                votePackageRepository.save(basic);

                // Premium Package
                VotePackage premium = new VotePackage();
                premium.setName("Premium Package");
                premium.setVotes(premiumVotes);
                premium.setPrice(premiumPrice);
                premium.setDescription("Most popular choice");
                premium.setBonusVotes(25); // Bonus votes
                premium.setActive(true);
                votePackageRepository.save(premium);

                // Ultimate Package
                VotePackage ultimate = new VotePackage();
                ultimate.setName("Ultimate Package");
                ultimate.setVotes(ultimateVotes);
                ultimate.setPrice(ultimatePrice);
                ultimate.setDescription("Best value for dedicated voters");
                ultimate.setBonusVotes(100); // Bonus votes
                ultimate.setActive(true);
                votePackageRepository.save(ultimate);
            }
        };
    }
}
