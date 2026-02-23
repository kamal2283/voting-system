package com.example.voting_system.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.voting_system.model.User;
import com.example.voting_system.repository.UserRepository;
import com.example.voting_system.service.ElectionService;
import com.example.voting_system.service.SessionService;

import jakarta.servlet.http.HttpSession;

@Controller
public class UserController {

    private final SessionService sessionService;
    private final ElectionService electionService;
    private final UserRepository userRepository;

    public UserController(SessionService sessionService,
            ElectionService electionService,
            UserRepository userRepository) {
        this.sessionService = sessionService;
        this.electionService = electionService;
        this.userRepository = userRepository;
    }

    @GetMapping("/user/candidates")
    public String userCandidateList(Model model, HttpSession session) {
        if (!sessionService.isUserLoggedIn(session)) {
            return "redirect:/user/login";
        }

        Long userId = sessionService.getUserId(session);
        model.addAttribute("username", sessionService.getUsername(session));
        model.addAttribute("candidates", electionService.getAllCandidates());
        model.addAttribute("electionActive", electionService.isElectionActive());
        model.addAttribute("hasVoted", electionService.hasUserVoted(userId));

        return "user-candidates";
    }

    @PostMapping("/user/vote")
    public String castVote(@RequestParam Long candidateId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!sessionService.isUserLoggedIn(session)) {
            return "redirect:/user/login";
        }

        Long userId = sessionService.getUserId(session);
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            sessionService.logout(session);
            return "redirect:/user/login";
        }

        String message = electionService.castVote(user, candidateId);
        redirectAttributes.addFlashAttribute("message", message);
        return "redirect:/user/candidates";
    }
}
