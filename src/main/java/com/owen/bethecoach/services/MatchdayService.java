package com.owen.bethecoach.services;

import com.owen.bethecoach.models.*;
import com.owen.bethecoach.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class MatchdayService {

    @Autowired
    private MatchdayTeamRepository matchdayTeamRepository;

    @Autowired
    private QuizService quizService;

    @Autowired
    private WebSocketNotificationService notificationService;

    @Autowired
    private UserVotePackageRepository userVotePackageRepository;

    @Autowired
    private VotePackageRepository votePackageRepository;

    @Autowired
    private VoteRepository voteRepository;

    /**
     * Check if user has platinum access for live features
     */
    public boolean hasPlatinumAccess(Long userId) {
        List<UserVotePackage> platinumPackages = userVotePackageRepository
                .findByUserIdAndIsActiveTrue(userId)
                .stream()
                .filter(pkg -> {
                    Optional<VotePackage> packageOpt = votePackageRepository.findById(pkg.getPackageId());
                    return packageOpt.isPresent() && 
                           packageOpt.get().getName() == VotePackage.PackageName.PLATINUM;
                })
                .toList();
        
        return !platinumPackages.isEmpty();
    }

    /**
     * Get total votes cast
     */
    public long getTotalVotes() {
        return voteRepository.count();
    }

    /**
     * Get votes for a specific team
     */
    public long getTeamVotes(String teamName) {
        return voteRepository.countByTeamName(teamName);
    }

    /**
     * Update substitution vote counts
     */
    public void updateSubstitutionVoteCounts(Long substitutionId) {
        // This would update the vote counts for a specific substitution
        // Implementation depends on the substitution voting structure
    }

    /**
     * Get coaching staff candidates
     */
    public List<CoachingStaffCandidate> getCoachingStaffCandidates() {
        // This would return the top voters who are eligible to be coaching staff
        // Implementation depends on the coaching staff selection logic
        return List.of(); // Placeholder
    }

    public MatchdayTeam createOrUpdateMatchdayTeam(MatchdayTeam team) {
        if (team.getMatchKickoff() == null) {
            throw new IllegalArgumentException("Match kickoff time is required");
        }
        
        // Set voting end time to 2 days before kickoff
        team.setVotingEndTime(team.getMatchKickoff().minusDays(2));
        return matchdayTeamRepository.save(team);
    }

    public List<MatchdayTeam> getUpcomingMatches() {
        return matchdayTeamRepository.findUpcomingMatches(LocalDateTime.now());
    }

    public List<MatchdayTeam> getActiveVotingMatches() {
        return matchdayTeamRepository.findActiveVotingMatches(LocalDateTime.now());
    }

    public MatchdayTeam getMatchdayTeam(String teamId, String matchId) {
        return matchdayTeamRepository.findByTeamIdAndMatchId(teamId, matchId)
            .orElseThrow(() -> new RuntimeException("Matchday team not found"));
    }

    @Transactional
    public void assignCoaches(String teamId, String matchId) {
        MatchdayTeam team = getMatchdayTeam(teamId, matchId);
        
        // Get top 4 quiz winners for the team
        List<QuizAttempt> topAttempts = quizService.getTopAttemptsByTeam(teamId, 4);
        
        if (topAttempts.size() >= 2) {
            // Assign head coach (top scorer)
            team.setHeadCoach(topAttempts.get(0).getUser());
            
            // Assign assistant coach (second highest scorer)
            team.setAssistantCoach(topAttempts.get(1).getUser());
            
            matchdayTeamRepository.save(team);
            
            // Notify users about coach assignments
            notificationService.notifyTeamSubscribers(teamId, 
                Map.of(
                    "type", "COACH_ASSIGNMENT",
                    "headCoach", team.getHeadCoach().getUsername(),
                    "assistantCoach", team.getAssistantCoach().getUsername(),
                    "matchId", matchId
                )
            );
        }
    }

    @Transactional
    public void voteForPlayer(String teamId, String matchId, String playerId, User voter) {
        MatchdayTeam team = getMatchdayTeam(teamId, matchId);
        
        if (LocalDateTime.now().isAfter(team.getVotingEndTime())) {
            throw new RuntimeException("Voting period has ended");
        }
        
        Optional<MatchdayPlayer> player = team.getSelectedPlayers().stream()
            .filter(p -> p.getPlayerId().equals(playerId))
            .findFirst();
            
        if (player.isPresent()) {
            player.get().setVoteCount(player.get().getVoteCount() + 1);
            matchdayTeamRepository.save(team);
            
            // Notify about vote update
            notificationService.notifyTeamSubscribers(teamId, 
                Map.of(
                    "type", "PLAYER_VOTE",
                    "playerId", playerId,
                    "voteCount", player.get().getVoteCount(),
                    "matchId", matchId
                )
            );
        }
    }

    @Scheduled(fixedRate = 300000) // Run every 5 minutes
    @Transactional
    public void finalizeTeams() {
        List<MatchdayTeam> activeMatches = getActiveVotingMatches();
        
        for (MatchdayTeam team : activeMatches) {
            if (LocalDateTime.now().isAfter(team.getVotingEndTime()) && !team.isFinalized()) {
                // Finalize the team based on votes
                List<MatchdayPlayer> topVotedPlayers = team.getSelectedPlayers().stream()
                    .sorted((p1, p2) -> Integer.compare(p2.getVoteCount(), p1.getVoteCount()))
                    .limit(11) // Top 11 players
                    .collect(Collectors.toList());
                
                team.setFinalizedPlayers(topVotedPlayers);
                team.setFinalized(true);
                matchdayTeamRepository.save(team);
                
                // Notify about team finalization
                notificationService.notifyTeamSubscribers(team.getTeamId(), 
                    Map.of(
                        "type", "TEAM_FINALIZED",
                        "matchId", team.getMatchId(),
                        "finalizedPlayers", topVotedPlayers.size()
                    )
                );
            }
        }
    }

    public long getMatchCountdown(String teamId, String matchId) {
        MatchdayTeam team = getMatchdayTeam(teamId, matchId);
        LocalDateTime now = LocalDateTime.now();
        
        if (team.getMatchKickoff().isAfter(now)) {
            return java.time.Duration.between(now, team.getMatchKickoff()).toSeconds();
        }
        
        return 0; // Match has started or ended
    }
}
