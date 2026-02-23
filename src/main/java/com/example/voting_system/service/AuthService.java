package com.example.voting_system.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import com.example.voting_system.model.Role;
import com.example.voting_system.model.User;
import com.example.voting_system.repository.UserRepository;

@Service
public class AuthService implements CommandLineRunner {

    private final UserRepository userRepository;

    @Value("${app.admin.username}")
    private String adminUsername;

    @Value("${app.admin.password}")
    private String adminPassword;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public boolean registerUser(String username, String password) {
        if (username == null || password == null || username.isBlank() || password.isBlank()) {
            return false;
        }
        if (userRepository.existsByUsername(username.trim())) {
            return false;
        }

        User user = new User();
        user.setUsername(username.trim());
        user.setPassword(password);
        user.setRole(Role.USER);
        userRepository.save(user);
        return true;
    }

    public Optional<User> loginUser(String username, String password, Role expectedRole) {
        return userRepository.findByUsername(username)
                .filter(user -> user.getPassword().equals(password))
                .filter(user -> user.getRole() == expectedRole);
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername(adminUsername)) {
            User admin = new User();
            admin.setUsername(adminUsername);
            admin.setPassword(adminPassword);
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
        }
    }
}
