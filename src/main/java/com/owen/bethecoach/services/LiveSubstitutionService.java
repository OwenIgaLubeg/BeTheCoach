package com.owen.bethecoach.services;

import com.owen.bethecoach.models.*;
import com.owen.bethecoach.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class LiveSubstitutionService {

    @Autowired
    private WebSocketNotificationService notificationService;

    @Autowired
    private LiveSubstitutionRepository substitutionRepository;

    @Autowired
    private LiveSubstitutionVoteRepository voteRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private RankingService rankingService;

    public LiveSubstitution createSubstitution(LiveSubstitution substitution) {
        substitution.setIsActive(true);
        substitution.setStartTime(LocalDateTime.now());
        substitution.setEndTime(substitution.getStartTime().plusSeconds(substitution.getVotingDurationSeconds()));
        return substitutionRepository.save(substitution);
    }

    public List<LiveSubstitution> getActiveSubstitutions(String matchId) {
        return substitutionRepository.findActiveSubstitutionsForMatch(matchId, LocalDateTime.now());
    }

    public List<LiveSubstitution> getActiveTeamSubstitutions(String teamId) {
        return substitutionRepository.findActiveSubstitutionsForTeam(teamId, LocalDateTime.now());
    }

    public Page<LiveSubstitution> getMatchSubstitutions(String matchId, Pageable pageable) {
        return substitutionRepository.findByMatchIdOrderByMinuteDesc(matchId, pageable);
    }

    @Transactional
    public VoteResult vote(Long substitutionId, Long userId, boolean approve, int votesToUse) {
        LiveSubstitution substitution = substitutionRepository.findById(substitutionId)
            .orElseThrow(() -> new RuntimeException("Substitution not found"));

        if (!substitution.getIsActive() || LocalDateTime.now().isAfter(substitution.getEndTime())) {
            throw new RuntimeException("Voting period has ended");
        }

        User user = userService.getUserById(userId);
        if (user.getAvailableVotes() < votesToUse) {
            throw new RuntimeException("Not enough votes available");
        }

        // Check if user has already voted
        Optional<LiveSubstitutionVote> existingVote = 
            voteRepository.findBySubstitutionIdAndUserId(substitutionId, userId);
        if (existingVote.isPresent()) {
            throw new RuntimeException("Already voted on this substitution");
        }

        // Create new vote
        LiveSubstitutionVote vote = new LiveSubstitutionVote();
        vote.setSubstitution(substitution);
        vote.setUser(user);
        vote.setApproved(approve);
        vote.setVotesUsed(votesToUse);
        voteRepository.save(vote);

        // Update user's available votes
        userService.deductVotes(userId, votesToUse);

        // Update substitution's current votes
        int approvalVotes = voteRepository.countApprovalVotesForSubstitution(substitutionId);
        int disapprovalVotes = voteRepository.countDisapprovalVotesForSubstitution(substitutionId);
        substitution.setCurrentVotes(approvalVotes - disapprovalVotes);

        // Check if required votes reached
        if (Math.abs(substitution.getCurrentVotes()) >= substitution.getRequiredVotes()) {
            substitution.setIsApproved(substitution.getCurrentVotes() > 0);
            substitution.setIsActive(false);
            substitution.setEndTime(LocalDateTime.now());

            // Award bonus votes to winning voters
            List<LiveSubstitutionVote> votes = voteRepository.findBySubstitutionId(substitutionId);
            for (LiveSubstitutionVote v : votes) {
                if (v.getApproved() == substitution.getIsApproved()) {
                    int bonusVotes = calculateBonusVotes(v.getVotesUsed());
                    userService.addVotes(v.getUser().getId(), bonusVotes);
                    rankingService.updateUserRanking(v.getUser().getId(), bonusVotes);
                }
            }
        }

        substitution = substitutionRepository.save(substitution);

        // Send real-time update via WebSocket
        notificationService.notifySubstitutionUpdate(substitution, VoteResult.builder()
            .success(true)
            .currentVotes(substitution.getCurrentVotes())
            .isDecided(substitution.getIsApproved() != null)
            .isApproved(substitution.getIsApproved())
            .remainingSeconds(
                substitution.getIsActive() ? 
                (int) java.time.Duration.between(LocalDateTime.now(), substitution.getEndTime()).getSeconds() : 
                0
            )
            .build());

        return VoteResult.builder()
            .success(true)
            .currentVotes(substitution.getCurrentVotes())
            .isDecided(substitution.getIsApproved() != null)
            .isApproved(substitution.getIsApproved())
            .remainingSeconds(
                substitution.getIsActive() ? 
                (int) java.time.Duration.between(LocalDateTime.now(), substitution.getEndTime()).getSeconds() : 
                0
            )
            .build();
    }

    private int calculateBonusVotes(int votesUsed) {
        // Base bonus is 50% of votes used
        int baseBonus = (int) (votesUsed * 0.5);
        
        // Additional bonus for larger vote commitments
        if (votesUsed >= 100) {
            baseBonus += (int) (votesUsed * 0.1); // Extra 10%
        } else if (votesUsed >= 50) {
            baseBonus += (int) (votesUsed * 0.05); // Extra 5%
        }
        
        return baseBonus;
    }

    public VotingStatus getVotingStatus(Long substitutionId) {
        LiveSubstitution substitution = substitutionRepository.findById(substitutionId)
            .orElseThrow(() -> new RuntimeException("Substitution not found"));

        int approvalVotes = voteRepository.countApprovalVotesForSubstitution(substitutionId);
        int disapprovalVotes = voteRepository.countDisapprovalVotesForSubstitution(substitutionId);

        return VotingStatus.builder()
            .substitutionId(substitutionId)
            .isActive(substitution.getIsActive())
            .approvalVotes(approvalVotes)
            .disapprovalVotes(disapprovalVotes)
            .currentVotes(substitution.getCurrentVotes())
            .requiredVotes(substitution.getRequiredVotes())
            .isDecided(substitution.getIsApproved() != null)
            .isApproved(substitution.getIsApproved())
            .remainingSeconds(
                substitution.getIsActive() ? 
                (int) java.time.Duration.between(LocalDateTime.now(), substitution.getEndTime()).getSeconds() : 
                0
            )
            .build();
    }

    @Scheduled(fixedRate = 10000) // Run every 10 seconds
    @Transactional
    public void processExpiredSubstitutions() {
        List<LiveSubstitution> expiredSubstitutions = 
            substitutionRepository.findExpiredUndecidedSubstitutions(LocalDateTime.now());

        for (LiveSubstitution substitution : expiredSubstitutions) {
            // If no decision reached by end time, approve if votes are positive or tied
            substitution.setIsApproved(substitution.getCurrentVotes() >= 0);
            substitution.setIsActive(false);

            // Award bonus votes to winning voters
            List<LiveSubstitutionVote> votes = voteRepository.findBySubstitutionId(substitution.getId());
            for (LiveSubstitutionVote vote : votes) {
                if (vote.getApproved() == substitution.getIsApproved()) {
                    int bonusVotes = calculateBonusVotes(vote.getVotesUsed());
                    userService.addVotes(vote.getUser().getId(), bonusVotes);
                    rankingService.updateUserRanking(vote.getUser().getId(), bonusVotes);
                }
            }

            substitution = substitutionRepository.save(substitution);

            // Send real-time update via WebSocket for expired substitutions
            notificationService.notifySubstitutionUpdate(substitution, VoteResult.builder()
                .success(true)
                .currentVotes(substitution.getCurrentVotes())
                .isDecided(true)
                .isApproved(substitution.getIsApproved())
                .remainingSeconds(0)
                .build());
        }
    }

    @Data
    @Builder
    public static class VoteResult {
        private boolean success;
        private int currentVotes;
        private boolean isDecided;
        private Boolean isApproved;
        private int remainingSeconds;
    }

    public LiveSubstitution getSubstitutionById(Long id) {
        return substitutionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Substitution not found"));
    }

    @Data
    @Builder
    public static class VotingStatus {
        private Long substitutionId;
        private boolean isActive;
        private int approvalVotes;
        private int disapprovalVotes;
        private int currentVotes;
        private int requiredVotes;
        private boolean isDecided;
        private Boolean isApproved;
        private int remainingSeconds;
    }
}
