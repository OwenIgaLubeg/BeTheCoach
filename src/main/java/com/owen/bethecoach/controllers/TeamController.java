package com.owen.bethecoach.controllers;

import com.owen.bethecoach.models.Player;
import com.owen.bethecoach.models.Team;
import com.owen.bethecoach.repositories.PlayerRepository;
import com.owen.bethecoach.repositories.TeamRepository;
import com.owen.bethecoach.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/teams")
public class TeamController {

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private UserService userService;

    @GetMapping
    public String showTeams(Model model) {
        List<Team> teams = teamRepository.findAll();
        model.addAttribute("teams", teams);
        return "teams/index";
    }

    @GetMapping("/{teamId}")
    public String showTeamDetails(@PathVariable Long teamId, Model model) {
        Optional<Team> teamOpt = teamRepository.findById(teamId);
        if (teamOpt.isPresent()) {
            Team team = teamOpt.get();
            List<Player> players = playerRepository.findByTeamIdOrderByJerseyNumber(teamId);
            
            // Group players by position
            List<Player> goalkeepers = players.stream()
                    .filter(p -> "GK".equals(p.getPosition()))
                    .toList();
            List<Player> defenders = players.stream()
                    .filter(p -> "DF".equals(p.getPosition()))
                    .toList();
            List<Player> midfielders = players.stream()
                    .filter(p -> "MF".equals(p.getPosition()))
                    .toList();
            List<Player> forwards = players.stream()
                    .filter(p -> "FW".equals(p.getPosition()))
                    .toList();

            model.addAttribute("team", team);
            model.addAttribute("goalkeepers", goalkeepers);
            model.addAttribute("defenders", defenders);
            model.addAttribute("midfielders", midfielders);
            model.addAttribute("forwards", forwards);
            model.addAttribute("totalPlayers", players.size());
            
            return "teams/details";
        }
        return "redirect:/teams";
    }

    @GetMapping("/{teamId}/players")
    public String showTeamPlayers(@PathVariable Long teamId, Model model) {
        Optional<Team> teamOpt = teamRepository.findById(teamId);
        if (teamOpt.isPresent()) {
            Team team = teamOpt.get();
            List<Player> players = playerRepository.findByTeamIdOrderByJerseyNumber(teamId);
            
            model.addAttribute("team", team);
            model.addAttribute("players", players);
            
            return "teams/players";
        }
        return "redirect:/teams";
    }

    @GetMapping("/{teamId}/players/{position}")
    public String showTeamPlayersByPosition(
            @PathVariable Long teamId,
            @PathVariable String position,
            Model model) {
        
        Optional<Team> teamOpt = teamRepository.findById(teamId);
        if (teamOpt.isPresent()) {
            Team team = teamOpt.get();
            List<Player> players = playerRepository.findByTeamIdAndPositionOrderByJerseyNumber(teamId, position);
            
            model.addAttribute("team", team);
            model.addAttribute("players", players);
            model.addAttribute("position", position);
            
            return "teams/players-by-position";
        }
        return "redirect:/teams";
    }

    @GetMapping("/simba")
    public String showSimbaTeam(Model model) {
        return showTeamByName("Simba SC", model);
    }

    @GetMapping("/yanga")
    public String showYangaTeam(Model model) {
        return showTeamByName("Yanga Africans FC", model);
    }

    private String showTeamByName(String teamName, Model model) {
        Optional<Team> teamOpt = teamRepository.findByName(teamName);
        if (teamOpt.isPresent()) {
            return showTeamDetails(teamOpt.get().getId(), model);
        }
        return "redirect:/teams";
    }

    @GetMapping("/compare")
    public String compareTeams(Model model) {
        List<Team> teams = teamRepository.findAll();
        if (teams.size() >= 2) {
            Team team1 = teams.get(0);
            Team team2 = teams.get(1);
            
            List<Player> team1Players = playerRepository.findByTeamIdOrderByJerseyNumber(team1.getId());
            List<Player> team2Players = playerRepository.findByTeamIdOrderByJerseyNumber(team2.getId());
            
            model.addAttribute("team1", team1);
            model.addAttribute("team2", team2);
            model.addAttribute("team1Players", team1Players);
            model.addAttribute("team2Players", team2Players);
            
            return "teams/compare";
        }
        return "redirect:/teams";
    }
} 