package com.example.voting_system.service;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Service;

import com.example.voting_system.model.Role;
import com.example.voting_system.model.User;

@Service
public class SessionService {

    private static final String SESSION_USER_ID = "userId";
    private static final String SESSION_USERNAME = "username";
    private static final String SESSION_ROLE = "role";

    public void login(HttpSession session, User user) {
        session.setAttribute(SESSION_USER_ID, user.getId());
        session.setAttribute(SESSION_USERNAME, user.getUsername());
        session.setAttribute(SESSION_ROLE, user.getRole().name());
    }

    public void logout(HttpSession session) {
        session.invalidate();
    }

    public Long getUserId(HttpSession session) {
        return (Long) session.getAttribute(SESSION_USER_ID);
    }

    public String getUsername(HttpSession session) {
        return (String) session.getAttribute(SESSION_USERNAME);
    }

    public boolean isUserLoggedIn(HttpSession session) {
        return hasRole(session, Role.USER);
    }

    public boolean isAdminLoggedIn(HttpSession session) {
        return hasRole(session, Role.ADMIN);
    }

    private boolean hasRole(HttpSession session, Role role) {
        Object roleValue = session.getAttribute(SESSION_ROLE);
        return roleValue != null && role.name().equals(roleValue.toString());
    }
}
