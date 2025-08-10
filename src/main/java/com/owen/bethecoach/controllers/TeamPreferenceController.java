package com.owen.bethecoach.controllers;

import com.owen.bethecoach.models.Team;
import com.owen.bethecoach.services.VotingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/preferences")
public class TeamPreferenceController {

    @Autowired
    private VotingService votingService;

    @PostMapping("/team")
    @ResponseBody
    public ResponseEntity<?> setFavoriteTeam(
            @RequestParam Long teamId,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = getUserId(userDetails);
        votingService.setFavoriteTeam(userId, teamId);
        
        return ResponseEntity.ok().build();
    }

    @GetMapping("/team")
    @ResponseBody
    public ResponseEntity<Team> getFavoriteTeam(@AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        Team team = votingService.getFavoriteTeam(userId);
        
        return ResponseEntity.ok(team);
    }

    private Long getUserId(UserDetails userDetails) {
        // Implementation depends on your UserDetails implementation
        return 1L; // Replace with actual user ID retrieval
    }
}
