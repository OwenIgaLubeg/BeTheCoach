package com.owen.bethecoach.controllers;

import com.owen.bethecoach.exceptions.InsufficientVotesException;
import com.owen.bethecoach.exceptions.InvalidSubstitutionException;
import com.owen.bethecoach.exceptions.ResourceNotFoundException;
import com.owen.bethecoach.models.*;
import com.owen.bethecoach.services.LiveSubstitutionService;
import com.owen.bethecoach.services.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/live-substitutions")
public class LiveSubstitutionController {

    private static final Logger logger = LoggerFactory.getLogger(LiveSubstitutionController.class);

    @Autowired
    private LiveSubstitutionService substitutionService;

    @Autowired
    private UserService userService;

    @GetMapping("/match/{matchId}")
    public String viewMatchSubstitutions(
            @PathVariable String matchId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal User user,
            Model model,
            RedirectAttributes redirectAttributes) {
        
        try {
            if (user == null) {
                return "redirect:/login";
            }

            if (page < 0 || size <= 0) {
                redirectAttributes.addFlashAttribute("error", "Invalid pagination parameters");
                return "redirect:/live-substitutions";
            }

            Page<LiveSubstitution> substitutions = substitutionService.getMatchSubstitutions(
                matchId, PageRequest.of(page, size));
            List<LiveSubstitution> activeSubstitutions = substitutionService.getActiveSubstitutions(matchId);

            model.addAttribute("matchId", matchId);
            model.addAttribute("substitutions", substitutions);
            model.addAttribute("activeSubstitutions", activeSubstitutions);
            model.addAttribute("availableVotes", user.getAvailableVotes());
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", substitutions.getTotalPages());

            return "substitutions/match";

        } catch (ResourceNotFoundException e) {
            logger.error("Match not found: {}", matchId, e);
            redirectAttributes.addFlashAttribute("error", "Match not found");
            return "redirect:/live-substitutions";
        } catch (Exception e) {
            logger.error("Error viewing match substitutions", e);
            redirectAttributes.addFlashAttribute("error", "An error occurred while loading substitutions");
            return "redirect:/live-substitutions";
        }
    }

    @GetMapping("/team/{teamId}")
    public String viewTeamSubstitutions(
            @PathVariable String teamId,
            @AuthenticationPrincipal User user,
            Model model,
            RedirectAttributes redirectAttributes) {
        
        try {
            if (user == null) {
                return "redirect:/login";
            }

            List<LiveSubstitution> activeSubstitutions = substitutionService.getActiveTeamSubstitutions(teamId);
            
            model.addAttribute("teamId", teamId);
            model.addAttribute("activeSubstitutions", activeSubstitutions);
            model.addAttribute("availableVotes", user.getAvailableVotes());
            
            return "substitutions/team";

        } catch (ResourceNotFoundException e) {
            logger.error("Team not found: {}", teamId, e);
            redirectAttributes.addFlashAttribute("error", "Team not found");
            return "redirect:/live-substitutions";
        } catch (Exception e) {
            logger.error("Error viewing team substitutions", e);
            redirectAttributes.addFlashAttribute("error", "An error occurred while loading team substitutions");
            return "redirect:/live-substitutions";
        }
    }

    @PostMapping("/{substitutionId}/vote")
    @ResponseBody
    public ResponseEntity<?> vote(
            @PathVariable Long substitutionId,
            @RequestParam boolean approve,
            @RequestParam int votesToUse,
            @AuthenticationPrincipal User user) {
        
        Map<String, Object> response = new HashMap<>();

        try {
            if (user == null) {
                response.put("error", "User not authenticated");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            if (votesToUse <= 0) {
                response.put("error", "Invalid number of votes");
                return ResponseEntity.badRequest().body(response);
            }

            LiveSubstitutionService.VoteResult result = 
                substitutionService.vote(substitutionId, user.getId(), approve, votesToUse);
            
            response.put("success", true);
            response.put("result", result);
            response.put("remainingVotes", user.getAvailableVotes());
            return ResponseEntity.ok(response);

        } catch (InsufficientVotesException e) {
            response.put("error", "You don't have enough votes");
            return ResponseEntity.badRequest().body(response);
        } catch (ResourceNotFoundException e) {
            response.put("error", "Substitution not found");
            return ResponseEntity.notFound().build();
        } catch (InvalidSubstitutionException e) {
            response.put("error", "Invalid substitution vote");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("Error processing vote", e);
            response.put("error", "An error occurred while processing your vote");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/{substitutionId}/status")
    @ResponseBody
    public ResponseEntity<?> getStatus(@PathVariable Long substitutionId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            LiveSubstitutionService.VotingStatus status = substitutionService.getVotingStatus(substitutionId);
            response.put("success", true);
            response.put("status", status);
            return ResponseEntity.ok(response);

        } catch (ResourceNotFoundException e) {
            response.put("error", "Substitution not found");
            return ResponseEntity.notFound().body(response);
        } catch (Exception e) {
            logger.error("Error getting substitution status", e);
            response.put("error", "An error occurred while getting the status");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/create")
    @ResponseBody
    public ResponseEntity<?> createSubstitution(
            @Valid @RequestBody LiveSubstitution substitution,
            BindingResult bindingResult) {

        Map<String, Object> response = new HashMap<>();

        try {
            if (bindingResult.hasErrors()) {
                response.put("error", "Invalid substitution data");
                response.put("details", bindingResult.getAllErrors());
                return ResponseEntity.badRequest().body(response);
            }

            LiveSubstitution created = substitutionService.createSubstitution(substitution);
            response.put("success", true);
            response.put("substitution", created);
            return ResponseEntity.ok(response);

        } catch (InvalidSubstitutionException e) {
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("Error creating substitution", e);
            response.put("error", "An error occurred while creating the substitution");
            return ResponseEntity.internalServerError().body(response);
        }
    }
}
