package com.owen.bethecoach.services;

import com.owen.bethecoach.dto.VoteAnalyticsDTO;
import com.owen.bethecoach.dto.VoteAnalyticsDTO.TopPlayerDTO;
import com.owen.bethecoach.models.*;
import com.owen.bethecoach.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    @Autowired
    private VoteRepository voteRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PlayerRepository playerRepository;

    public VoteAnalyticsDTO getVoteAnalytics() {
        VoteAnalyticsDTO analytics = new VoteAnalyticsDTO();
        
        // Calculate daily vote counts for the last 30 days
        analytics.setDailyVoteCounts(calculateDailyVoteCounts());
        
        // Calculate team trends (week over week changes)
        analytics.setTeamTrends(calculateTeamTrends());
        
        // Calculate voting time distribution (hours of day)
        analytics.setVotingTimeDistribution(calculateVotingTimeDistribution());
        
        // Calculate position preferences by team
        analytics.setPositionPreferencesByTeam(calculatePositionPreferencesByTeam());
        
        // Get top players with trend analysis
        analytics.setTopPlayers(getTopPlayersWithTrends());
        
        // Calculate engagement metrics
        analytics.setEngagementMetrics(calculateEngagementMetrics());
        
        return analytics;
    }

    private Map<String, Long> calculateDailyVoteCounts() {
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        
        return voteRepository.findByCreatedAtAfter(thirtyDaysAgo).stream()
            .collect(Collectors.groupingBy(
                vote -> vote.getCreatedAt().toLocalDate().toString(),
                Collectors.counting()
            ));
    }

    private Map<String, Double> calculateTeamTrends() {
        LocalDateTime oneWeekAgo = LocalDateTime.now().minusWeeks(1);
        LocalDateTime twoWeeksAgo = LocalDateTime.now().minusWeeks(2);
        
        Map<String, Double> trends = new HashMap<>();
        
        // Get votes by team for current week
        Map<String, Long> currentWeekVotes = voteRepository.findByCreatedAtAfter(oneWeekAgo).stream()
            .collect(Collectors.groupingBy(
                vote -> vote.getPlayer().getTeam().getName(),
                Collectors.counting()
            ));
            
        // Get votes by team for previous week
        Map<String, Long> previousWeekVotes = voteRepository.findByCreatedAtBetween(twoWeeksAgo, oneWeekAgo).stream()
            .collect(Collectors.groupingBy(
                vote -> vote.getPlayer().getTeam().getName(),
                Collectors.counting()
            ));
            
        // Calculate percentage changes
        currentWeekVotes.forEach((team, currentCount) -> {
            Long previousCount = previousWeekVotes.getOrDefault(team, 0L);
            double percentageChange = previousCount > 0 
                ? ((currentCount - previousCount) / (double) previousCount) * 100
                : 0.0;
            trends.put(team, percentageChange);
        });
        
        return trends;
    }

    private Map<String, List<Integer>> calculateVotingTimeDistribution() {
        Map<String, List<Integer>> distribution = new HashMap<>();
        
        // Initialize hours array for each day of week
        Arrays.asList("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY")
            .forEach(day -> distribution.put(day, new ArrayList<>(Collections.nCopies(24, 0))));
        
        // Count votes by hour for each day
        voteRepository.findAll().forEach(vote -> {
            String dayOfWeek = vote.getCreatedAt().getDayOfWeek().toString();
            int hour = vote.getCreatedAt().getHour();
            List<Integer> hours = distribution.get(dayOfWeek);
            hours.set(hour, hours.get(hour) + 1);
        });
        
        return distribution;
    }

    private Map<String, Map<String, Long>> calculatePositionPreferencesByTeam() {
        return voteRepository.findAll().stream()
            .collect(Collectors.groupingBy(
                vote -> vote.getPlayer().getTeam().getName(),
                Collectors.groupingBy(
                    vote -> vote.getPlayer().getPosition().toString(),
                    Collectors.counting()
                )
            ));
    }

    private List<TopPlayerDTO> getTopPlayersWithTrends() {
        LocalDateTime oneWeekAgo = LocalDateTime.now().minusWeeks(1);
        
        // Get current week's top players
        Map<Player, Long> currentVotes = voteRepository.findByCreatedAtAfter(oneWeekAgo).stream()
            .collect(Collectors.groupingBy(Vote::getPlayer, Collectors.counting()));
            
        // Get previous week's votes for comparison
        Map<Player, Long> previousVotes = voteRepository.findByCreatedAtBetween(
            oneWeekAgo.minusWeeks(1), oneWeekAgo
        ).stream()
            .collect(Collectors.groupingBy(Vote::getPlayer, Collectors.counting()));
            
        // Calculate trends and create DTOs
        return currentVotes.entrySet().stream()
            .map(entry -> {
                Player player = entry.getKey();
                Long currentCount = entry.getValue();
                Long previousCount = previousVotes.getOrDefault(player, 0L);
                
                TopPlayerDTO dto = new TopPlayerDTO();
                dto.setPlayerName(player.getName());
                dto.setTeamName(player.getTeam().getName());
                dto.setPosition(player.getPosition().toString());
                dto.setVoteCount(currentCount);
                
                // Calculate week-over-week change
                double weekOverWeekChange = previousCount > 0 
                    ? ((currentCount - previousCount) / (double) previousCount) * 100
                    : 0.0;
                dto.setWeekOverWeekChange(weekOverWeekChange);
                
                return dto;
            })
            .sorted(Comparator.comparing(TopPlayerDTO::getVoteCount).reversed())
            .limit(10)
            .collect(Collectors.toList());
    }

    private Map<String, Double> calculateEngagementMetrics() {
        Map<String, Double> metrics = new HashMap<>();
        LocalDateTime oneMonthAgo = LocalDateTime.now().minusMonths(1);
        
        // Calculate active users (users who voted in the last 30 days)
        long totalUsers = userRepository.count();
        long activeUsers = voteRepository.countDistinctUsersByCreatedAtAfter(oneMonthAgo);
        metrics.put("activeUserPercentage", (activeUsers / (double) totalUsers) * 100);
        
        // Calculate average votes per day
        long totalVotes = voteRepository.countByCreatedAtAfter(oneMonthAgo);
        metrics.put("averageVotesPerDay", totalVotes / 30.0);
        
        // Calculate user retention (users who voted in both last week and previous week)
        LocalDateTime oneWeekAgo = LocalDateTime.now().minusWeeks(1);
        long retainedUsers = voteRepository.countUsersWhoVotedInBothWeeks(oneWeekAgo, oneWeekAgo.minusWeeks(1));
        metrics.put("retentionRate", (retainedUsers / (double) activeUsers) * 100);
        
        return metrics;
    }
}
