package com.owen.bethecoach.controllers;

import com.owen.bethecoach.dto.VoteHistoryDTO;
import com.owen.bethecoach.services.VotingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/vote/history")
public class VoteHistoryController {

    @Autowired
    private VotingService votingService;

    @GetMapping
    public String showVoteHistory(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        
        // Get vote history grouped by date
        Map<String, List<VoteHistoryDTO>> votesByDate = votingService.getUserVoteHistory(userId);
        model.addAttribute("votesByDate", votesByDate);
        
        // Get voting patterns
        Map<String, Long> votingPatterns = votingService.getVotingPatterns(userId);
        model.addAttribute("votingPatterns", votingPatterns);
        
        return "vote-history";
    }

    @DeleteMapping("/{voteId}")
    @ResponseBody
    public Map<String, Object> deleteVote(
            @PathVariable Long voteId,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = getUserId(userDetails);
        boolean success = votingService.deleteVote(userId, voteId);
        
        return Map.of(
            "success", success,
            "remainingVotes", votingService.getRemainingVotes(userId)
        );
    }

    private Long getUserId(UserDetails userDetails) {
        // Implementation depends on your UserDetails implementation
        return 1L; // Replace with actual user ID retrieval
    }
}
