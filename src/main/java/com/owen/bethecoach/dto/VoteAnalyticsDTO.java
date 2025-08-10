package com.owen.bethecoach.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class VoteAnalyticsDTO {
    private Map<String, Long> dailyVoteCounts;
    private Map<String, Double> teamTrends;
    private Map<String, List<Integer>> votingTimeDistribution;
    private Map<String, Map<String, Long>> positionPreferencesByTeam;
    private List<TopPlayerDTO> topPlayers;
    private Map<String, Double> engagementMetrics;
    
    @Data
    public static class TopPlayerDTO {
        private String playerName;
        private String teamName;
        private String position;
        private Long voteCount;
        private Double votePercentage;
        private Double weekOverWeekChange;
    }
    
    @Data
    public static class EngagementMetrics {
        private double activeUserPercentage;
        private double averageVotesPerDay;
        private double retentionRate;
        private int consecutiveDaysVoting;
    }
}
