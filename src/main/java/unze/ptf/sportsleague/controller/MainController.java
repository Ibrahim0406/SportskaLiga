package unze.ptf.sportsleague.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import unze.ptf.sportsleague.model.Coach;
import unze.ptf.sportsleague.model.Player;
import unze.ptf.sportsleague.model.Team;
import unze.ptf.sportsleague.service.CoachService;
import unze.ptf.sportsleague.service.PlayerService;
import unze.ptf.sportsleague.service.TeamService;

@Controller
public class MainController {

    @Autowired
    private TeamService teamService;

    @Autowired
    private PlayerService playerService;

    @Autowired
    private CoachService coachService;

    private void addUserInfoToModel(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
            model.addAttribute("currentUser", auth.getName());
            model.addAttribute("isAuthenticated", true);
        } else {
            model.addAttribute("isAuthenticated", false);
        }
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/teams";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // Team routes
    @GetMapping("/teams")
    public String showTeams(Model model) {
        var teams = teamService.getAllTeams();
        model.addAttribute("teams", teams);
        addUserInfoToModel(model); // Add user info
        return "teams";
    }

    @PostMapping("/teams")
    public String addTeam(@ModelAttribute Team team) {
        teamService.saveTeam(team);
        return "redirect:/teams";
    }

    // Player routes
    @GetMapping("/players")
    public String showPlayers(Model model) {
        var players = playerService.getAllPlayers();
        model.addAttribute("players", players);
        addUserInfoToModel(model); // Add user info
        return "players";
    }

    @PostMapping("/players")
    public String addPlayer(@ModelAttribute Player player) {
        playerService.savePlayer(player);
        return "redirect:/players";
    }

    // Roster routes
    @GetMapping("/roster/{teamId}")
    public String showRoster(@PathVariable Long teamId, Model model) {
        Team team = teamService.getTeamById(teamId).orElse(null);
        if (team != null) {
            model.addAttribute("team", team);
            model.addAttribute("players", playerService.getPlayersByTeam(teamId));
        }
        addUserInfoToModel(model); // Add user info
        return "roster";
    }

    // Coach routes
    @GetMapping("/coaches")
    public String showCoaches(Model model) {
        var coaches = coachService.getAllCoaches();
        model.addAttribute("coaches", coaches);
        model.addAttribute("coach", new Coach());
        model.addAttribute("teams", teamService.getAllTeams());
        addUserInfoToModel(model); // Add user info
        return "coaches";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/coaches/new")
    public String newCoach(Model model) {
        model.addAttribute("coach", new Coach());
        model.addAttribute("coaches", coachService.getAllCoaches());
        model.addAttribute("teams", teamService.getAllTeams());
        addUserInfoToModel(model); // Add user info
        return "coaches";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/coaches")
    public String addCoach(@ModelAttribute Coach coach) {
        coachService.saveCoach(coach);
        return "redirect:/coaches";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/coaches/edit/{id}")
    public String editCoach(@PathVariable Long id, Model model) {
        Coach coach = coachService.getCoachById(id).orElse(null);
        if (coach != null) {
            model.addAttribute("coach", coach);
            model.addAttribute("coaches", coachService.getAllCoaches());
            model.addAttribute("teams", teamService.getAllTeams());
            model.addAttribute("editMode", true);
        }
        addUserInfoToModel(model); // Add user info
        return "coaches";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/coaches/update/{id}")
    public String updateCoach(@PathVariable Long id, @ModelAttribute Coach coachDetails) {
        coachService.updateCoach(id, coachDetails);
        return "redirect:/coaches";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/coaches/delete/{id}")
    public String deleteCoach(@PathVariable Long id) {
        coachService.deleteCoach(id);
        return "redirect:/coaches";
    }
}
