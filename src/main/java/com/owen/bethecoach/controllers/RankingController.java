package com.owen.bethecoach.controllers;

import com.owen.bethecoach.models.Ranking;
import com.owen.bethecoach.models.User;
import com.owen.bethecoach.services.RankingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/rankings")
public class RankingController {

    @Autowired
    private RankingService rankingService;

    @GetMapping
    public String showRankings(
            @RequestParam(defaultValue = "overall") String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String team,
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {

        // Get user's ranking if logged in
        if (userDetails != null) {
            Optional<Ranking> userRanking = rankingService.getUserRanking(((User) userDetails).getId());
            userRanking.ifPresent(ranking -> model.addAttribute("userRanking", ranking));
        }

        // Get top 10 rankings for each category
        model.addAttribute("topOverall", rankingService.getTopTenOverall());
        model.addAttribute("topWeekly", rankingService.getTopTenWeekly());
        model.addAttribute("topMonthly", rankingService.getTopTenMonthly());

        // Get paginated rankings based on type
        Page<Ranking> rankings;
        switch (type.toLowerCase()) {
            case "weekly":
                rankings = rankingService.getWeeklyRankings(page, size);
                break;
            case "monthly":
                rankings = rankingService.getMonthlyRankings(page, size);
                break;
            case "team":
                if (team != null && !team.isEmpty()) {
                    rankings = rankingService.getTeamRankings(team, page, size);
                } else {
                    rankings = rankingService.getRankings(page, size);
                }
                break;
            default: // overall
                rankings = rankingService.getRankings(page, size);
        }

        model.addAttribute("rankings", rankings);
        model.addAttribute("currentType", type);
        model.addAttribute("currentTeam", team);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);

        return "rankings";
    }

    @GetMapping("/api/user/{userId}")
    @ResponseBody
    public Optional<Ranking> getUserRanking(@PathVariable Long userId) {
        return rankingService.getUserRanking(userId);
    }

    @GetMapping("/api/top")
    @ResponseBody
    public List<Ranking> getTopRankings(@RequestParam(defaultValue = "overall") String type) {
        switch (type.toLowerCase()) {
            case "weekly":
                return rankingService.getTopTenWeekly();
            case "monthly":
                return rankingService.getTopTenMonthly();
            default:
                return rankingService.getTopTenOverall();
        }
    }
}
