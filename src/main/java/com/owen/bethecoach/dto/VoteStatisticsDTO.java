package com.owen.bethecoach.dto;

import lombok.Data;
import java.util.Map;

@Data
public class VoteStatisticsDTO {
    private long totalVotes;
    private Map<String, Long> votesByTeam;
    private Map<String, Double> teamPercentages;
    private long totalVoters;
    private double averageVotesPerUser;
}
