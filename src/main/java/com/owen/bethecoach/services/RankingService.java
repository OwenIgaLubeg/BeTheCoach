package com.owen.bethecoach.services;

import com.owen.bethecoach.models.Ranking;
import com.owen.bethecoach.models.User;
import com.owen.bethecoach.repositories.RankingRepository;
import com.owen.bethecoach.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class RankingService {

    @Autowired
    private RankingRepository rankingRepository;

    @Autowired
    private UserRepository userRepository;

    public Page<Ranking> getRankings(int page, int size) {
        return rankingRepository.findByIsActiveTrueOrderByRankAsc(PageRequest.of(page, size));
    }

    public Page<Ranking> getWeeklyRankings(int page, int size) {
        return rankingRepository.findByIsActiveTrueOrderByWeeklyRankAsc(PageRequest.of(page, size));
    }

    public Page<Ranking> getMonthlyRankings(int page, int size) {
        return rankingRepository.findByIsActiveTrueOrderByMonthlyRankAsc(PageRequest.of(page, size));
    }

    public Page<Ranking> getTeamRankings(String team, int page, int size) {
        return rankingRepository.findByTeam(team, PageRequest.of(page, size));
    }

    public List<Ranking> getTopTenOverall() {
        return rankingRepository.findTopTenOverall();
    }

    public List<Ranking> getTopTenWeekly() {
        return rankingRepository.findTopTenWeekly();
    }

    public List<Ranking> getTopTenMonthly() {
        return rankingRepository.findTopTenMonthly();
    }

    public Optional<Ranking> getUserRanking(Long userId) {
        return rankingRepository.findByUserIdAndIsActiveTrue(userId);
    }

    @Transactional
    public void updateUserRanking(Long userId, int votesChange) {
        Optional<Ranking> rankingOpt = rankingRepository.findByUserIdAndIsActiveTrue(userId);
        Ranking ranking;
        
        if (rankingOpt.isPresent()) {
            ranking = rankingOpt.get();
        } else {
            ranking = new Ranking();
            ranking.setUser(userRepository.findById(userId).orElseThrow());
            ranking.setTotalVotes(0);
            ranking.setWeeklyVotes(0);
            ranking.setMonthlyVotes(0);
            ranking.setRank(0);
            ranking.setWeeklyRank(0);
            ranking.setMonthlyRank(0);
            ranking.setFavoriteTeam(ranking.getUser().getFavoriteTeam());
        }

        // Update vote counts
        ranking.setTotalVotes(ranking.getTotalVotes() + votesChange);
        ranking.setWeeklyVotes(ranking.getWeeklyVotes() + votesChange);
        ranking.setMonthlyVotes(ranking.getMonthlyVotes() + votesChange);
        ranking.setLastUpdated(LocalDateTime.now());

        // Update ranks
        updateRank(ranking);
        
        // Check and award badges
        checkAndAwardBadges(ranking);

        rankingRepository.save(ranking);
    }

    private void updateRank(Ranking ranking) {
        int aboveCount = rankingRepository.countUsersAbove(ranking.getTotalVotes());
        ranking.setRank(aboveCount + 1);
    }

    private void checkAndAwardBadges(Ranking ranking) {
        // Top Voter Badge (Top 10)
        if (ranking.getRank() <= 10) {
            ranking.setTopVoterBadge(true);
        }

        // Consistent Voter Badge (voted every week for a month)
        if (ranking.getWeeklyVotes() > 0 && ranking.getMonthlyVotes() >= (ranking.getWeeklyVotes() * 4)) {
            ranking.setConsistentVoterBadge(true);
        }

        // Team Supporter Badge (significant votes for favorite team)
        if (ranking.getTotalVotes() >= 1000) {
            ranking.setTeamSupporterBadge(true);
        }
    }

    @Scheduled(cron = "0 0 0 * * MON") // Every Monday at midnight
    @Transactional
    public void resetWeeklyVotes() {
        List<Ranking> rankings = rankingRepository.findAll();
        for (Ranking ranking : rankings) {
            ranking.setWeeklyVotes(0);
            ranking.setWeeklyRank(0);
        }
        rankingRepository.saveAll(rankings);
    }

    @Scheduled(cron = "0 0 0 1 * *") // First day of every month at midnight
    @Transactional
    public void resetMonthlyVotes() {
        List<Ranking> rankings = rankingRepository.findAll();
        for (Ranking ranking : rankings) {
            ranking.setMonthlyVotes(0);
            ranking.setMonthlyRank(0);
        }
        rankingRepository.saveAll(rankings);
    }
}
