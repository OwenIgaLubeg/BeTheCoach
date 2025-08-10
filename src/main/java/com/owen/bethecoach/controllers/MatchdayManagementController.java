package com.owen.bethecoach.controllers;

import com.owen.bethecoach.models.*;
import com.owen.bethecoach.repositories.*;
import com.owen.bethecoach.services.UserService;
import com.owen.bethecoach.services.MatchdayService;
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
@RequestMapping("/matchday")
public class MatchdayManagementController {

    @Autowired
    private MatchdayTeamRepository matchdayTeamRepository;

    @Autowired
    private MatchdayStartingLineupRepository startingLineupRepository;

    @Autowired
    private LiveSubstitutionRepository liveSubstitutionRepository;

    @Autowired
    private LiveSubstitutionVoteRepository substitutionVoteRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private MatchdayService matchdayService;

    @GetMapping
    public String showMatchdayDashboard(Model model) {
        // Get current matchday info
        Optional<MatchdayTeam> simbaTeam = matchdayTeamRepository.findByTeamName("Simba SC");
        Optional<MatchdayTeam> yangaTeam = matchdayTeamRepository.findByTeamName("Yanga Africans FC");
        
        model.addAttribute("simbaTeam", simbaTeam.orElse(null));
        model.addAttribute("yangaTeam", yangaTeam.orElse(null));
        
        // Get starting lineups
        List<MatchdayStartingLineup> simbaLineup = startingLineupRepository.findByTeamName("Simba SC");
        List<MatchdayStartingLineup> yangaLineup = startingLineupRepository.findByTeamName("Yanga Africans FC");
        
        model.addAttribute("simbaLineup", simbaLineup);
        model.addAttribute("yangaLineup", yangaLineup);
        
        return "matchday/dashboard";
    }

    @GetMapping("/create")
    public String showCreateMatchday(Model model) {
        List<Team> teams = teamRepository.findAll();
        model.addAttribute("teams", teams);
        return "matchday/create";
    }

    @PostMapping("/create")
    @ResponseBody
    public ResponseEntity<?> createMatchday(@RequestBody Map<String, Object> request) {
        try {
            String homeTeamName = (String) request.get("homeTeam");
            String awayTeamName = (String) request.get("awayTeam");
            String matchDate = (String) request.get("matchDate");
            String venue = (String) request.get("venue");

            // Create matchday teams
            MatchdayTeam homeTeam = new MatchdayTeam();
            homeTeam.setTeamName(homeTeamName);
            homeTeam.setIsHomeTeam(true);
            homeTeam.setCreatedAt(LocalDateTime.now());
            matchdayTeamRepository.save(homeTeam);

            MatchdayTeam awayTeam = new MatchdayTeam();
            awayTeam.setTeamName(awayTeamName);
            awayTeam.setIsHomeTeam(false);
            awayTeam.setCreatedAt(LocalDateTime.now());
            matchdayTeamRepository.save(awayTeam);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Matchday created successfully!");
            response.put("homeTeam", homeTeamName);
            response.put("awayTeam", awayTeamName);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Failed to create matchday: " + e.getMessage()));
        }
    }

    @GetMapping("/live")
    public String showLiveMatch(Model model) {
        // Check if user has platinum package for live features
        User currentUser = userService.getCurrentUser();
        if (currentUser != null) {
            boolean hasPlatinumAccess = matchdayService.hasPlatinumAccess(currentUser.getId());
            model.addAttribute("hasPlatinumAccess", hasPlatinumAccess);
        }

        // Get live substitution data
        List<LiveSubstitution> substitutions = liveSubstitutionRepository.findByIsActiveTrue();
        model.addAttribute("substitutions", substitutions);

        // Get current lineups
        List<MatchdayStartingLineup> simbaLineup = startingLineupRepository.findByTeamName("Simba SC");
        List<MatchdayStartingLineup> yangaLineup = startingLineupRepository.findByTeamName("Yanga Africans FC");
        
        model.addAttribute("simbaLineup", simbaLineup);
        model.addAttribute("yangaLineup", yangaLineup);

        return "matchday/live";
    }

    @PostMapping("/substitutions/vote")
    @ResponseBody
    public ResponseEntity<?> voteSubstitution(@RequestBody Map<String, Object> request) {
        try {
            User currentUser = userService.getCurrentUser();
            if (currentUser == null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "User not authenticated"));
            }

            // Check if user has platinum access
            if (!matchdayService.hasPlatinumAccess(currentUser.getId())) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Platinum package required for live substitution voting"));
            }

            Long substitutionId = Long.valueOf(request.get("substitutionId").toString());
            String voteType = (String) request.get("voteType"); // "IN" or "OUT"
            Long playerId = Long.valueOf(request.get("playerId").toString());

            // Check if user already voted for this substitution
            Optional<LiveSubstitutionVote> existingVote = substitutionVoteRepository
                .findByUserIdAndSubstitutionId(currentUser.getId(), substitutionId);

            if (existingVote.isPresent()) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "You have already voted for this substitution"));
            }

            // Create vote
            LiveSubstitutionVote vote = new LiveSubstitutionVote();
            vote.setUserId(currentUser.getId());
            vote.setSubstitutionId(substitutionId);
            vote.setVoteType(voteType);
            vote.setPlayerId(playerId);
            vote.setVotedAt(LocalDateTime.now());

            substitutionVoteRepository.save(vote);

            // Update substitution vote counts
            matchdayService.updateSubstitutionVoteCounts(substitutionId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Vote recorded successfully");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Failed to record vote: " + e.getMessage()));
        }
    }

    @GetMapping("/substitutions/{substitutionId}/results")
    @ResponseBody
    public ResponseEntity<?> getSubstitutionResults(@PathVariable Long substitutionId) {
        try {
            Optional<LiveSubstitution> substitutionOpt = liveSubstitutionRepository.findById(substitutionId);
            if (!substitutionOpt.isPresent()) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Substitution not found"));
            }

            LiveSubstitution substitution = substitutionOpt.get();
            
            // Get vote counts
            long inVotes = substitutionVoteRepository.countBySubstitutionIdAndVoteType(substitutionId, "IN");
            long outVotes = substitutionVoteRepository.countBySubstitutionIdAndVoteType(substitutionId, "OUT");

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("substitutionId", substitutionId);
            response.put("inVotes", inVotes);
            response.put("outVotes", outVotes);
            response.put("totalVotes", inVotes + outVotes);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Failed to get results"));
        }
    }

    @PostMapping("/lineup/finalize")
    @ResponseBody
    public ResponseEntity<?> finalizeLineup(@RequestBody Map<String, Object> request) {
        try {
            String teamName = (String) request.get("teamName");
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> players = (List<Map<String, Object>>) request.get("players");

            // Clear existing lineup
            startingLineupRepository.deleteByTeamName(teamName);

            // Create new lineup
            for (Map<String, Object> player : players) {
                MatchdayStartingLineup lineup = new MatchdayStartingLineup();
                lineup.setTeamName(teamName);
                lineup.setPlayerId(Long.valueOf(player.get("playerId").toString()));
                lineup.setPosition((String) player.get("position"));
                lineup.setJerseyNumber(Integer.valueOf(player.get("jerseyNumber").toString()));
                lineup.setIsCaptain(Boolean.valueOf(player.get("isCaptain").toString()));
                lineup.setCreatedAt(LocalDateTime.now());
                
                startingLineupRepository.save(lineup);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Lineup finalized successfully!");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Failed to finalize lineup: " + e.getMessage()));
        }
    }

    @GetMapping("/lineup/{teamName}")
    public String showTeamLineup(@PathVariable String teamName, Model model) {
        List<MatchdayStartingLineup> lineup = startingLineupRepository.findByTeamName(teamName);
        model.addAttribute("teamName", teamName);
        model.addAttribute("lineup", lineup);
        
        // Get player details
        Map<Long, Player> playerDetails = new HashMap<>();
        for (MatchdayStartingLineup lineupPlayer : lineup) {
            Optional<Player> player = playerRepository.findById(lineupPlayer.getPlayerId());
            player.ifPresent(p -> playerDetails.put(lineupPlayer.getPlayerId(), p));
        }
        model.addAttribute("playerDetails", playerDetails);
        
        return "matchday/lineup";
    }

    @GetMapping("/stats")
    public String showMatchdayStats(Model model) {
        // Get voting statistics
        long totalVotes = matchdayService.getTotalVotes();
        long simbaVotes = matchdayService.getTeamVotes("Simba SC");
        long yangaVotes = matchdayService.getTeamVotes("Yanga Africans FC");
        
        model.addAttribute("totalVotes", totalVotes);
        model.addAttribute("simbaVotes", simbaVotes);
        model.addAttribute("yangaVotes", yangaVotes);
        
        // Get top voters
        List<User> topVoters = userService.findTopVoters();
        model.addAttribute("topVoters", topVoters);
        
        return "matchday/stats";
    }

    @GetMapping("/announcements")
    public String showAnnouncements(Model model) {
        // Get coaching staff candidates
        List<CoachingStaffCandidate> candidates = matchdayService.getCoachingStaffCandidates();
        model.addAttribute("candidates", candidates);
        
        // Get top fans
        List<User> topFans = userService.findTopVoters();
        model.addAttribute("topFans", topFans);
        
        return "matchday/announcements";
    }
} 