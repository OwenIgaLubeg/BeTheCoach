package com.owen.bethecoach.controllers;

import com.owen.bethecoach.dto.PlayerVoteDTO;
import com.owen.bethecoach.dto.VoteStatisticsDTO;
import com.owen.bethecoach.exceptions.InsufficientVotesException;
import com.owen.bethecoach.exceptions.InvalidTeamException;
import com.owen.bethecoach.exceptions.InvalidVoteException;
import com.owen.bethecoach.models.Player;
import com.owen.bethecoach.models.Team;
import com.owen.bethecoach.models.User;
import com.owen.bethecoach.models.Vote;
import com.owen.bethecoach.services.VotingService;
import com.owen.bethecoach.services.UserService;
import com.owen.bethecoach.repositories.UserRepository;
import com.owen.bethecoach.repositories.TeamRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/vote")
public class VotingController {

    private static final Logger logger = LoggerFactory.getLogger(VotingController.class);

    @Autowired
    private VotingService votingService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TeamRepository teamRepository;

    @GetMapping
    public String showVotingPage(
            Model model, 
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(required = false) Long teamId,
            RedirectAttributes redirectAttributes) {
        try {
            Long userId = getUserId(userDetails);
            if (userId == null) {
                return "redirect:/login";
            }

            List<Team> teams = teamRepository.findAll();
            if (teams.isEmpty()) {
                model.addAttribute("error", "No teams available for voting");
                return "vote";
            }

            Team favoriteTeam = votingService.getFavoriteTeam(userId);
            int remainingVotes = votingService.getRemainingVotes(userId);

            model.addAttribute("teams", teams);
            model.addAttribute("favoriteTeam", favoriteTeam);
            model.addAttribute("remainingVotes", remainingVotes);
            model.addAttribute("userVotes", votingService.getUserVotes(userId));

            // Handle team selection
            if (teamId != null) {
                if (!teamRepository.existsById(teamId)) {
                    redirectAttributes.addFlashAttribute("error", "Invalid team selected");
                    return "redirect:/vote";
                }
                model.addAttribute("playersByPosition", votingService.getTopVotedPlayers(teamId));
                model.addAttribute("selectedTeamId", teamId);
            } else if (favoriteTeam != null) {
                return "redirect:/vote?teamId=" + favoriteTeam.getId();
            } else if (!teams.isEmpty()) {
                return "redirect:/vote?teamId=" + teams.get(0).getId();
            }

            return "vote";

        } catch (Exception e) {
            logger.error("Error showing voting page", e);
            model.addAttribute("error", "An error occurred while loading the voting page");
            return "vote";
        }
    }

    @PostMapping("/cast")
    @ResponseBody
    public ResponseEntity<?> castVote(
            @RequestParam Long playerId,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Long userId = getUserId(userDetails);
            if (userId == null) {
                response.put("error", "User not authenticated");
                return ResponseEntity.badRequest().body(response);
            }

            votingService.castVote(userId, playerId);
            
            response.put("success", true);
            response.put("remainingVotes", votingService.getRemainingVotes(userId));
            response.put("message", "Vote cast successfully");
            return ResponseEntity.ok(response);

        } catch (InsufficientVotesException e) {
            response.put("error", "You don't have enough votes");
            return ResponseEntity.badRequest().body(response);
        } catch (InvalidVoteException e) {
            response.put("error", "Invalid vote attempt");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("Error casting vote", e);
            response.put("error", "An error occurred while casting your vote");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/results")
    public String showResults(
            Model model, 
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(required = false) Long teamId) {
        
        try {
            Long userId = userDetails != null ? getUserId(userDetails) : null;
            List<Team> teams = teamRepository.findAll();
            
            if (teams.isEmpty()) {
                model.addAttribute("error", "No teams available");
                return "vote-results";
            }

            Team favoriteTeam = null;
            if (userId != null) {
                favoriteTeam = votingService.getFavoriteTeam(userId);
                model.addAttribute("remainingVotes", votingService.getRemainingVotes(userId));
            }

            // Handle team selection
            if (teamId == null) {
                teamId = favoriteTeam != null ? favoriteTeam.getId() : teams.get(0).getId();
            } else if (!teamRepository.existsById(teamId)) {
                model.addAttribute("error", "Invalid team selected");
                teamId = teams.get(0).getId();
            }

            Map<Player.Position, List<PlayerVoteDTO>> votedPlayers = votingService.getTopVotedPlayers(teamId);
            
            model.addAttribute("playersByPosition", votedPlayers);
            model.addAttribute("teams", teams);
            model.addAttribute("favoriteTeam", favoriteTeam);
            model.addAttribute("selectedTeamId", teamId);

            return "vote-results";

        } catch (Exception e) {
            logger.error("Error showing results", e);
            model.addAttribute("error", "An error occurred while loading the results");
            return "vote-results";
        }
    }

    @GetMapping("/statistics")
    public String showStatistics(Model model) {
        try {
            VoteStatisticsDTO statistics = votingService.getVoteStatistics();
            model.addAttribute("statistics", statistics);
            return "vote-statistics";
        } catch (Exception e) {
            logger.error("Error showing statistics", e);
            model.addAttribute("error", "An error occurred while loading the statistics");
            return "vote-statistics";
        }
    }

    private Long getUserId(UserDetails userDetails) {
        if (userDetails == null) {
            return null;
        }
        try {
            User user = userService.findByEmail(userDetails.getUsername());
            return user != null ? user.getId() : null;
        } catch (Exception e) {
            logger.error("Error getting user ID", e);
            return null;
        }
    }
}
