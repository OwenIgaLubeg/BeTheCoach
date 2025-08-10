package com.owen.bethecoach.controllers;

import com.owen.bethecoach.exceptions.InsufficientVotesException;
import com.owen.bethecoach.exceptions.InvalidMatchException;
import com.owen.bethecoach.exceptions.ResourceNotFoundException;
import com.owen.bethecoach.models.*;
import com.owen.bethecoach.services.MatchdayService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/matchday")
public class MatchdayController {

    private static final Logger logger = LoggerFactory.getLogger(MatchdayController.class);

    @Autowired
    private MatchdayService matchdayService;

    @GetMapping
    public String viewUpcomingMatches(
            Model model,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return "redirect:/login";
            }

            List<Match> upcomingMatches = matchdayService.getUpcomingMatches();
            List<Match> activeVoting = matchdayService.getActiveVotingMatches();

            if (upcomingMatches.isEmpty() && activeVoting.isEmpty()) {
                model.addAttribute("message", "No upcoming matches available");
            }

            model.addAttribute("upcomingMatches", upcomingMatches);
            model.addAttribute("activeVoting", activeVoting);
            return "matchday/upcoming";

        } catch (Exception e) {
            logger.error("Error viewing upcoming matches", e);
            redirectAttributes.addFlashAttribute("error", "An error occurred while loading matches");
            return "redirect:/dashboard";
        }
    }

    @GetMapping("/{teamId}/{matchId}")
    public String viewMatchdayTeam(
            @PathVariable String teamId,
            @PathVariable String matchId,
            Model model,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return "redirect:/login";
            }

            validateIds(teamId, matchId);

            MatchdayTeam team = matchdayService.getMatchdayTeam(teamId, matchId);
            int countdown = matchdayService.getMatchCountdown(teamId, matchId);

            model.addAttribute("team", team);
            model.addAttribute("countdown", countdown);
            model.addAttribute("teamId", teamId);
            model.addAttribute("matchId", matchId);

            return "matchday/team";

        } catch (ResourceNotFoundException e) {
            logger.warn("Team or match not found: {} - {}", teamId, matchId);
            redirectAttributes.addFlashAttribute("error", "Team or match not found");
            return "redirect:/matchday";
        } catch (Exception e) {
            logger.error("Error viewing matchday team", e);
            redirectAttributes.addFlashAttribute("error", "An error occurred while loading team details");
            return "redirect:/matchday";
        }
    }

    @PostMapping("/{teamId}/{matchId}/vote")
    @ResponseBody
    public ResponseEntity<?> voteForPlayer(
            @PathVariable String teamId,
            @PathVariable String matchId,
            @RequestParam String playerId,
            @AuthenticationPrincipal User user) {
        
        Map<String, Object> response = new HashMap<>();

        try {
            if (user == null) {
                response.put("error", "User not authenticated");
                return ResponseEntity.unauthorized().body(response);
            }

            validateIds(teamId, matchId);
            validatePlayerId(playerId);

            matchdayService.voteForPlayer(teamId, matchId, playerId, user);
            
            response.put("success", true);
            response.put("message", "Vote cast successfully");
            return ResponseEntity.ok(response);

        } catch (ResourceNotFoundException e) {
            logger.warn("Resource not found during voting", e);
            response.put("error", "Team, match, or player not found");
            return ResponseEntity.notFound().body(response);
        } catch (InsufficientVotesException e) {
            response.put("error", "Insufficient votes available");
            return ResponseEntity.badRequest().body(response);
        } catch (InvalidMatchException e) {
            response.put("error", "Voting is not active for this match");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("Error processing vote", e);
            response.put("error", "An error occurred while processing your vote");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/{teamId}/{matchId}/coaches")
    @ResponseBody
    @PreAuthorize("hasRole('ADMIN')")  // Restrict to admin users
    public ResponseEntity<?> assignCoaches(
            @PathVariable String teamId,
            @PathVariable String matchId,
            Authentication authentication) {
        
        Map<String, Object> response = new HashMap<>();

        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                response.put("error", "User not authenticated");
                return ResponseEntity.unauthorized().body(response);
            }

            validateIds(teamId, matchId);

            matchdayService.assignCoaches(teamId, matchId);
            
            response.put("success", true);
            response.put("message", "Coaches assigned successfully");
            return ResponseEntity.ok(response);

        } catch (ResourceNotFoundException e) {
            logger.warn("Team or match not found during coach assignment", e);
            response.put("error", "Team or match not found");
            return ResponseEntity.notFound().body(response);
        } catch (InvalidMatchException e) {
            response.put("error", "Coach assignment is not available for this match");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("Error assigning coaches", e);
            response.put("error", "An error occurred while assigning coaches");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    private void validateIds(String teamId, String matchId) {
        if (teamId == null || teamId.trim().isEmpty()) {
            throw new IllegalArgumentException("Team ID cannot be empty");
        }
        if (matchId == null || matchId.trim().isEmpty()) {
            throw new IllegalArgumentException("Match ID cannot be empty");
        }
    }

    private void validatePlayerId(String playerId) {
        if (playerId == null || playerId.trim().isEmpty()) {
            throw new IllegalArgumentException("Player ID cannot be empty");
        }
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleException(Exception e) {
        logger.error("Unhandled exception in MatchdayController", e);
        Map<String, Object> response = new HashMap<>();
        response.put("error", "An unexpected error occurred");
        return ResponseEntity.internalServerError().body(response);
    }
}
