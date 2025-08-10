package com.owen.bethecoach.controllers;

import com.owen.bethecoach.models.*;
import com.owen.bethecoach.repositories.*;
import com.owen.bethecoach.services.UserService;
import com.owen.bethecoach.services.VotingService;
import com.owen.bethecoach.services.PromoCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/dashboard")
public class FanDashboardController {

    @Autowired
    private UserService userService;

    @Autowired
    private VotingService votingService;

    @Autowired
    private PromoCodeService promoCodeService;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private UserTeamPreferenceRepository teamPreferenceRepository;

    @Autowired
    private UserVotePackageRepository userVotePackageRepository;

    @Autowired
    private VotePackageRepository votePackageRepository;

    @Autowired
    private PromoCodeRepository promoCodeRepository;

    @Autowired
    private UserPromoCodeUsageRepository promoCodeUsageRepository;

    @GetMapping
    public String showDashboard(Model model) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        // Get user's team preference
        Optional<UserTeamPreference> teamPreference = teamPreferenceRepository.findByUserId(currentUser.getId());
        model.addAttribute("teamPreference", teamPreference.orElse(null));

        // Get available teams
        List<Team> teams = teamRepository.findAll();
        model.addAttribute("teams", teams);

        // Get user's vote packages
        List<UserVotePackage> userPackages = userVotePackageRepository.findByUserIdAndIsActiveTrue(currentUser.getId());
        model.addAttribute("userPackages", userPackages);

        // Get user's daily votes
        List<UserDailyVote> dailyVotes = votingService.getUserDailyVotes(currentUser.getId());
        model.addAttribute("dailyVotes", dailyVotes);

        // Get voting statistics
        long totalVotes = votingService.getTotalVotes();
        long userVotes = votingService.getUserVotes(currentUser.getId());
        model.addAttribute("totalVotes", totalVotes);
        model.addAttribute("userVotes", userVotes);

        return "dashboard/index";
    }

    @PostMapping("/team/select")
    @ResponseBody
    public ResponseEntity<?> selectTeam(@RequestBody Map<String, String> request) {
        try {
            User currentUser = userService.getCurrentUser();
            if (currentUser == null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "User not authenticated"));
            }

            String teamName = request.get("teamName");
            Optional<Team> team = teamRepository.findByName(teamName);
            if (!team.isPresent()) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Team not found"));
            }

            // Save or update team preference
            Optional<UserTeamPreference> existingPreference = teamPreferenceRepository.findByUserId(currentUser.getId());
            UserTeamPreference preference;
            if (existingPreference.isPresent()) {
                preference = existingPreference.get();
                preference.setTeamName(teamName);
                preference.setUpdatedAt(LocalDateTime.now());
            } else {
                preference = new UserTeamPreference();
                preference.setUserId(currentUser.getId());
                preference.setTeamName(teamName);
                preference.setCreatedAt(LocalDateTime.now());
            }

            teamPreferenceRepository.save(preference);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Team selected successfully!");
            response.put("teamName", teamName);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Failed to select team: " + e.getMessage()));
        }
    }

    @GetMapping("/vote")
    public String showVotingPage(Model model) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        // Get user's team preference
        Optional<UserTeamPreference> teamPreference = teamPreferenceRepository.findByUserId(currentUser.getId());
        if (!teamPreference.isPresent()) {
            model.addAttribute("error", "Please select a team first");
            return "redirect:/dashboard";
        }

        String teamName = teamPreference.get().getTeamName();
        List<Player> players = playerRepository.findByTeamNameOrderByJerseyNumber(teamName);
        
        model.addAttribute("teamName", teamName);
        model.addAttribute("players", players);
        model.addAttribute("positions", List.of("GK", "DF", "MF", "FW"));

        return "dashboard/vote";
    }

    @PostMapping("/vote/cast")
    @ResponseBody
    public ResponseEntity<?> castVote(@RequestBody Map<String, Object> request) {
        try {
            User currentUser = userService.getCurrentUser();
            if (currentUser == null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "User not authenticated"));
            }

            Long playerId = Long.valueOf(request.get("playerId").toString());
            String position = (String) request.get("position");
            String voteType = (String) request.get("voteType", "DAILY"); // DAILY, COMPLETE_LINEUP, PROMO

            // Check if user can vote
            boolean canVote = votingService.canUserVote(currentUser.getId(), voteType);
            if (!canVote) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "You cannot vote at this time"));
            }

            // Cast vote
            boolean voteSuccess = votingService.castVote(currentUser.getId(), playerId, position, voteType);
            if (!voteSuccess) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Failed to cast vote"));
            }

            // Increment user's vote count
            userService.incrementVotesCast(currentUser);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Vote cast successfully!");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Failed to cast vote: " + e.getMessage()));
        }
    }

    @GetMapping("/promo")
    public String showPromoCodePage(Model model) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        // Get user's promo code usage
        List<UserPromoCodeUsage> promoCodeUsages = promoCodeUsageRepository.findByUserId(currentUser.getId());
        model.addAttribute("promoCodeUsages", promoCodeUsages);

        return "dashboard/promo";
    }

    @PostMapping("/promo/submit")
    @ResponseBody
    public ResponseEntity<?> submitPromoCode(@RequestBody Map<String, String> request) {
        try {
            User currentUser = userService.getCurrentUser();
            if (currentUser == null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "User not authenticated"));
            }

            String promoCode = request.get("promoCode");
            
            // Validate promo code
            boolean isValid = promoCodeService.validatePromoCode(promoCode);
            if (!isValid) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Invalid promo code"));
            }

            // Check if user already used this promo code
            boolean alreadyUsed = promoCodeService.hasUserUsedPromoCode(currentUser.getId(), promoCode);
            if (alreadyUsed) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "You have already used this promo code"));
            }

            // Apply promo code benefits
            boolean applied = promoCodeService.applyPromoCode(currentUser.getId(), promoCode);
            if (!applied) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Failed to apply promo code"));
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Promo code applied successfully! You can now vote for all eleven positions three times.");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Failed to submit promo code: " + e.getMessage()));
        }
    }

    @GetMapping("/packages")
    public String showVotePackages(Model model) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        // Get available vote packages
        List<VotePackage> packages = votePackageRepository.findByIsActiveTrue();
        model.addAttribute("packages", packages);

        // Get user's packages
        List<UserVotePackage> userPackages = userVotePackageRepository.findByUserIdAndIsActiveTrue(currentUser.getId());
        model.addAttribute("userPackages", userPackages);

        return "dashboard/packages";
    }

    @GetMapping("/votes")
    public String showVoteResults(Model model) {
        List<Team> teams = teamRepository.findAll();
        model.addAttribute("teams", teams);

        // Get vote statistics for each team
        Map<String, Long> teamVotes = new HashMap<>();
        for (Team team : teams) {
            long votes = votingService.getTeamVotes(team.getName());
            teamVotes.put(team.getName(), votes);
        }
        model.addAttribute("teamVotes", teamVotes);

        return "dashboard/votes";
    }

    @GetMapping("/votes/{teamName}")
    public String showTeamVoteResults(@PathVariable String teamName, Model model) {
        List<Player> players = playerRepository.findByTeamNameOrderByJerseyNumber(teamName);
        
        // Get vote counts for each player
        Map<Long, Long> playerVotes = new HashMap<>();
        for (Player player : players) {
            long votes = votingService.getPlayerVotes(player.getId());
            playerVotes.put(player.getId(), votes);
        }
        
        model.addAttribute("teamName", teamName);
        model.addAttribute("players", players);
        model.addAttribute("playerVotes", playerVotes);

        return "dashboard/team-votes";
    }

    @GetMapping("/live")
    public String showLiveFeatures(Model model) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        // Check if user has platinum access
        boolean hasPlatinumAccess = votingService.hasPlatinumAccess(currentUser.getId());
        model.addAttribute("hasPlatinumAccess", hasPlatinumAccess);

        return "dashboard/live";
    }

    @GetMapping("/announcements")
    public String showAnnouncements(Model model) {
        // Get top voters
        List<User> topVoters = userService.findTopVoters();
        model.addAttribute("topVoters", topVoters);

        // Get campaign updates (placeholder)
        model.addAttribute("campaignUpdates", List.of(
            "Voting for Simba SC starting lineup is now open!",
            "Yanga Africans FC fans can now vote for their preferred players",
            "Platinum package holders can participate in live substitution voting",
            "Matchday is scheduled for next Saturday at 3:00 PM"
        ));

        return "dashboard/announcements";
    }

    @GetMapping("/tickets")
    public String showStadiumTickets(Model model) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        // Check if user has platinum package (includes stadium entry)
        boolean hasPlatinumAccess = votingService.hasPlatinumAccess(currentUser.getId());
        model.addAttribute("hasPlatinumAccess", hasPlatinumAccess);

        return "dashboard/tickets";
    }
} 