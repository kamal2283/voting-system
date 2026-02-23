package com.example.voting_system.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.voting_system.model.Role;
import com.example.voting_system.service.AuthService;
import com.example.voting_system.service.SessionService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    private final AuthService authService;
    private final SessionService sessionService;

    public AuthController(AuthService authService, SessionService sessionService) {
        this.authService = authService;
        this.sessionService = sessionService;
    }

    @GetMapping("/user/register")
    public String userRegisterPage() {
        return "user-register";
    }

    @PostMapping("/user/register")
    public String registerUser(@RequestParam String username,
            @RequestParam String password,
            RedirectAttributes redirectAttributes) {
        boolean success = authService.registerUser(username, password);
        if (!success) {
            redirectAttributes.addFlashAttribute("error",
                    "Registration failed. Username may already exist or fields are empty.");
            return "redirect:/user/register";
        }
        redirectAttributes.addFlashAttribute("message", "Registration successful. Please login.");
        return "redirect:/user/login";
    }

    @GetMapping("/user/login")
    public String userLoginPage(HttpSession session) {
        if (sessionService.isUserLoggedIn(session)) {
            return "redirect:/user/candidates";
        }
        return "user-login";
    }

    @PostMapping("/user/login")
    public String userLogin(@RequestParam String username,
            @RequestParam String password,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        return authService.loginUser(username, password, Role.USER)
                .map(user -> {
                    sessionService.login(session, user);
                    return "redirect:/user/candidates";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Invalid user credentials.");
                    return "redirect:/user/login";
                });
    }

    @GetMapping("/admin/login")
    public String adminLoginPage(HttpSession session) {
        if (sessionService.isAdminLoggedIn(session)) {
            return "redirect:/admin/dashboard";
        }
        return "admin-login";
    }

    @PostMapping("/admin/login")
    public String adminLogin(@RequestParam String username,
            @RequestParam String password,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        return authService.loginUser(username, password, Role.ADMIN)
                .map(user -> {
                    sessionService.login(session, user);
                    return "redirect:/admin/dashboard";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Invalid admin credentials.");
                    return "redirect:/admin/login";
                });
    }

    @PostMapping("/user/logout")
    public String userLogout(HttpSession session) {
        sessionService.logout(session);
        return "redirect:/user/login";
    }

    @PostMapping("/admin/logout")
    public String adminLogout(HttpSession session) {
        sessionService.logout(session);
        return "redirect:/admin/login";
    }
}
