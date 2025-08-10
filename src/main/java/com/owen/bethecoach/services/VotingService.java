package com.owen.bethecoach.services;

import com.owen.bethecoach.models.*;
import com.owen.bethecoach.repositories.*;
import com.owen.bethecoach.exceptions.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class VotingService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private VoteRepository voteRepository;

    @Autowired
    private UserVotePackageRepository userVotePackageRepository;

    @Autowired
    private UserDailyVoteRepository userDailyVoteRepository;

    @Autowired
    private UserPromoCodeUsageRepository userPromoCodeUsageRepository;

    @Autowired
    private PromoCodeRepository promoCodeRepository;

    @Autowired
    private MatchdayStartingLineupRepository matchdayStartingLineupRepository;

    @Autowired
    private UserTeamPreferenceRepository userTeamPreferenceRepository;

    /**
     * Check if user can vote based on vote type
     */
    public boolean canUserVote(Long userId, String voteType) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        switch (voteType) {
            case "DAILY":
                return canUserVoteDaily(userId);
            case "COMPLETE_LINEUP":
                return canUserVoteCompleteLineup(userId);
            case "PROMO":
                return canUserVotePromo(userId);
            default:
                return false;
        }
    }

    /**
     * Cast a vote for a player
     */
    public boolean castVote(Long userId, Long playerId, String position, String voteType) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Player player = playerRepository.findById(playerId)
                    .orElseThrow(() -> new RuntimeException("Player not found"));

            // Validate vote
            if (!canUserVote(userId, voteType)) {
                return false;
            }

            // Create vote record
            Vote vote = new Vote();
            vote.setUserId(userId);
            vote.setPlayerId(playerId);
            vote.setPosition(position);
            vote.setVoteType(voteType);
            vote.setVotedAt(LocalDateTime.now());
            voteRepository.save(vote);

            // Update user's vote count
            user.setTotalVotesCast(user.getTotalVotesCast() + 1);
            userRepository.save(user);

            return true;
        } catch (Exception e) {
            return false;
        }
    }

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
     * Get user's daily votes
     */
    public List<UserDailyVote> getUserDailyVotes(Long userId) {
        return userDailyVoteRepository.findByUserId(userId);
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
     * Get votes for a specific player
     */
    public long getPlayerVotes(Long playerId) {
        return voteRepository.countByPlayerId(playerId);
    }

    /**
     * Get top voters
     */
    public List<User> findTopVoters() {
        return userRepository.findTopVoters();
    }

    private boolean canUserVoteDaily(Long userId) {
        LocalDate today = LocalDate.now();
        long dailyVotesToday = userDailyVoteRepository.countByUserIdAndVoteDate(userId, today);
        return dailyVotesToday < 1; // One vote per day
    }

    private boolean canUserVoteCompleteLineup(Long userId) {
        List<UserVotePackage> packages = userVotePackageRepository
                .findByUserIdAndIsActiveTrue(userId);
        
        return packages.stream()
                .anyMatch(pkg -> pkg.getCompleteLineupsRemaining() > 0);
    }

    private boolean canUserVotePromo(Long userId) {
        // Check if user has unused promo codes
        return userPromoCodeUsageRepository.countByUserId(userId) < 3; // Max 3 promo code uses
    }

    /**
     * Cast a vote for a player in a specific position
     */
    public void castVote(Long userId, Long playerId, Long teamId, Player.Position position, VoteType voteType) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new PlayerNotFoundException("Player not found"));

        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new TeamNotFoundException("Team not found"));

        LocalDate today = LocalDate.now();

        // Check if user can vote based on vote type
        switch (voteType) {
            case DAILY:
                validateDailyVote(userId, teamId, position, today);
                break;
            case COMPLETE_LINEUP:
                validateCompleteLineupVote(userId);
                break;
            case PROMO_CODE:
                validatePromoCodeVote(userId);
                break;
            default:
                throw new InvalidVoteException("Invalid vote type");
        }

        // Create or update daily vote record
        UserDailyVote dailyVote = userDailyVoteRepository
                .findByUserIdAndTeamIdAndPositionAndVoteDate(userId, teamId, position, today)
                .orElse(new UserDailyVote());

        if (dailyVote.getId() == null) {
            dailyVote.setUser(user);
            dailyVote.setTeam(team);
            dailyVote.setPosition(position);
            dailyVote.setVoteDate(today);
        }

        dailyVote.incrementVotesCast();
        userDailyVoteRepository.save(dailyVote);

        // Create vote record
        Vote vote = new Vote();
        vote.setUser(user);
        vote.setPlayer(player);
        voteRepository.save(vote);

        // Update user's total votes cast
        user.setTotalVotesCast(user.getTotalVotesCast() + 1);
        userRepository.save(user);

        // Update matchday starting lineup vote count
        updateMatchdayStartingLineupVoteCount(playerId, teamId);
    }

    private void validateDailyVote(Long userId, Long teamId, Player.Position position, LocalDate today) {
        // Check if user already voted for this position today
        Optional<UserDailyVote> existingVote = userDailyVoteRepository
                .findByUserIdAndTeamIdAndPositionAndVoteDate(userId, teamId, position, today);
        
        if (existingVote.isPresent()) {
            throw new InvalidVoteException("You have already voted for this position today");
        }

        // Check if user has available daily votes
        long dailyVotesToday = userDailyVoteRepository.countByUserIdAndVoteDate(userId, today);
        if (dailyVotesToday >= 1) {
            throw new InvalidVoteException("You have used all your daily votes");
        }
    }

    private void validateCompleteLineupVote(Long userId) {
        // Check if user has available complete lineup votes
        List<UserVotePackage> packages = userVotePackageRepository
                .findByUserIdAndIsActiveTrue(userId);
        
        boolean hasCompleteLineupVotes = packages.stream()
                .anyMatch(pkg -> pkg.getCompleteLineupsRemaining() > 0);
        
        if (!hasCompleteLineupVotes) {
            throw new InvalidVoteException("You don't have any complete lineup votes remaining");
        }
    }

    private void validatePromoCodeVote(Long userId) {
        // Check if user has unused promo codes
        long promoCodeUses = userPromoCodeUsageRepository.countByUserId(userId);
        if (promoCodeUses >= 3) {
            throw new InvalidVoteException("You have used all your promo code votes");
        }
    }

    private void consumeVote(Long userId, VoteType voteType) {
        switch (voteType) {
            case DAILY:
                consumeDailyVote(userId);
                break;
            case COMPLETE_LINEUP:
                consumeCompleteLineupVote(userId);
                break;
            case PROMO_CODE:
                consumePromoCodeVote(userId);
                break;
        }
    }

    private void consumeDailyVote(Long userId) {
        // Daily votes are consumed automatically when cast
        // No additional consumption needed
    }

    private void consumeCompleteLineupVote(Long userId) {
        List<UserVotePackage> packages = userVotePackageRepository
                .findByUserIdAndIsActiveTrue(userId);
        
        for (UserVotePackage pkg : packages) {
            if (pkg.getCompleteLineupsRemaining() > 0) {
                pkg.setCompleteLineupsRemaining(pkg.getCompleteLineupsRemaining() - 1);
                userVotePackageRepository.save(pkg);
                break;
            }
        }
    }

    private void consumePromoCodeVote(Long userId) {
        // Promo code votes are consumed automatically when cast
        // No additional consumption needed
    }

    public Map<String, Object> getUserVotingStats(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalVotesCast", user.getTotalVotesCast());
        stats.put("availableVotes", user.getAvailableVotes());
        
        // Get daily votes for today
        LocalDate today = LocalDate.now();
        long dailyVotesToday = userDailyVoteRepository.countByUserIdAndVoteDate(userId, today);
        stats.put("dailyVotesUsed", dailyVotesToday);
        stats.put("dailyVotesRemaining", Math.max(0, 1 - dailyVotesToday));
        
        // Get package votes
        List<UserVotePackage> packages = userVotePackageRepository.findByUserIdAndIsActiveTrue(userId);
        int completeLineupsRemaining = packages.stream()
                .mapToInt(UserVotePackage::getCompleteLineupsRemaining)
                .sum();
        stats.put("completeLineupsRemaining", completeLineupsRemaining);
        
        return stats;
    }

    public Map<Player.Position, List<Player>> getTopVotedPlayersByPosition(Long teamId) {
        return playerRepository.findPlayersWithVoteCountByPosition(teamId)
                .stream()
                .collect(Collectors.groupingBy(
                    Player::getPosition,
                    Collectors.toList()
                ));
    }

    public Team getFavoriteTeam(Long userId) {
        Optional<UserTeamPreference> preference = userTeamPreferenceRepository.findByUserId(userId);
        if (preference.isPresent()) {
            return teamRepository.findByName(preference.get().getTeamName()).orElse(null);
        }
        return null;
    }

    public void setFavoriteTeam(Long userId, Long teamId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new TeamNotFoundException("Team not found"));

        Optional<UserTeamPreference> existingPreference = userTeamPreferenceRepository.findByUserId(userId);
        
        if (existingPreference.isPresent()) {
            existingPreference.get().setTeamName(team.getName());
            userTeamPreferenceRepository.save(existingPreference.get());
        } else {
            UserTeamPreference preference = new UserTeamPreference();
            preference.setUserId(userId);
            preference.setTeamName(team.getName());
            userTeamPreferenceRepository.save(preference);
        }
    }

    private void updateMatchdayStartingLineupVoteCount(Long playerId, Long teamId) {
        // Update vote count for matchday starting lineup
        // This would update the vote count for the player in the matchday lineup
    }

    public int getRemainingVotes(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        int remainingVotes = user.getAvailableVotes();
        
        // Add package votes
        List<UserVotePackage> packages = userVotePackageRepository.findByUserIdAndIsActiveTrue(userId);
        for (UserVotePackage pkg : packages) {
            remainingVotes += pkg.getCompleteLineupsRemaining();
            remainingVotes += pkg.getDailyVotesRemaining();
        }
        
        return remainingVotes;
    }

    public List<Vote> getUserVotes(Long userId) {
        return voteRepository.findByUserId(userId);
    }

    public enum VoteType {
        DAILY, COMPLETE_LINEUP, PROMO_CODE
    }
}
