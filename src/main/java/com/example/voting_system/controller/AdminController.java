package com.example.voting_system.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.voting_system.model.Candidate;
import com.example.voting_system.service.ElectionService;
import com.example.voting_system.service.SessionService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AdminController {

    private final SessionService sessionService;
    private final ElectionService electionService;

    public AdminController(SessionService sessionService, ElectionService electionService) {
        this.sessionService = sessionService;
        this.electionService = electionService;
    }

    @GetMapping("/admin/dashboard")
    public String dashboard(Model model, HttpSession session) {
        if (!sessionService.isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }

        model.addAttribute("candidates", electionService.getAllCandidates());
        model.addAttribute("results", electionService.getResults());
        model.addAttribute("totalVotes", electionService.getTotalVoteCount());
        model.addAttribute("electionActive", electionService.isElectionActive());
        return "admin-dashboard";
    }

    @PostMapping("/admin/candidates/add")
    public String addCandidate(@RequestParam String name,
            @RequestParam String party,
            @RequestParam(required = false) String description,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!sessionService.isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }

        if (name == null || name.isBlank() || party == null || party.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Name and party are required.");
            return "redirect:/admin/dashboard";
        }

        Candidate candidate = new Candidate();
        candidate.setName(name.trim());
        candidate.setParty(party.trim());
        candidate.setDescription(description == null ? "" : description.trim());
        electionService.saveCandidate(candidate);
        redirectAttributes.addFlashAttribute("message", "Candidate added successfully.");
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/admin/candidates/edit/{id}")
    public String editCandidate(@PathVariable Long id,
            @RequestParam String name,
            @RequestParam String party,
            @RequestParam(required = false) String description,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!sessionService.isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }

        Candidate candidate = electionService.getCandidate(id);
        if (candidate == null) {
            redirectAttributes.addFlashAttribute("error", "Candidate not found.");
            return "redirect:/admin/dashboard";
        }

        candidate.setName(name.trim());
        candidate.setParty(party.trim());
        candidate.setDescription(description == null ? "" : description.trim());
        electionService.saveCandidate(candidate);
        redirectAttributes.addFlashAttribute("message", "Candidate updated successfully.");
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/admin/candidates/delete/{id}")
    public String deleteCandidate(@PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!sessionService.isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }

        if (electionService.candidateHasVotes(id)) {
            redirectAttributes.addFlashAttribute("error", "Cannot delete candidate with existing votes.");
            return "redirect:/admin/dashboard";
        }

        electionService.deleteCandidate(id);
        redirectAttributes.addFlashAttribute("message", "Candidate deleted successfully.");
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/admin/election/start")
    public String startElection(HttpSession session) {
        if (!sessionService.isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }
        electionService.setElectionActive(true);
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/admin/election/stop")
    public String stopElection(HttpSession session) {
        if (!sessionService.isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }
        electionService.setElectionActive(false);
        return "redirect:/admin/dashboard";
    }
}
