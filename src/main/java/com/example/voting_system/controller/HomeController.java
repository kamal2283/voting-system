package com.example.voting_system.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.voting_system.service.SessionService;

import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

    private final SessionService sessionService;

    public HomeController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @GetMapping("/")
    public String home(HttpSession session) {
        if (sessionService.isAdminLoggedIn(session)) {
            return "redirect:/admin/dashboard";
        }
        if (sessionService.isUserLoggedIn(session)) {
            return "redirect:/user/candidates";
        }
        return "redirect:/user/login";
    }
}
