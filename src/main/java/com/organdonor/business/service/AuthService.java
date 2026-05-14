package com.organdonor.business.service;

import com.organdonor.data.entity.User;
import com.organdonor.data.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;

public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private User currentUser;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    
    public Optional<User> login(String username, String password) {
        if (username == null || password == null) return Optional.empty();

        Optional<User> userOpt = userRepository.findByUsername(username.trim());
        if (userOpt.isEmpty()) {
            log.warn("Login failed: user '{}' not found", username);
            return Optional.empty();
        }

        User user = userOpt.get();
        String hashedInput = hashPassword(password);

        if (hashedInput.equalsIgnoreCase(user.getPasswordHash())) {
            currentUser = user;
            log.info("User '{}' logged in successfully with role {}", username, user.getRole());
            return Optional.of(user);
        } else {
            log.warn("Login failed: wrong password for user '{}'", username);
            return Optional.empty();
        }
    }

    
    public void logout() {
        if (currentUser != null) {
            log.info("User '{}' logged out", currentUser.getUsername());
            currentUser = null;
        }
    }

    
    public boolean isAdmin() {
        return currentUser != null && currentUser.getRole() == User.Role.ADMIN;
    }

    
    public boolean isAuthenticated() { return currentUser != null; }

    
    public User getCurrentUser() { return currentUser; }

    
    public User register(String username, String password, String email, Integer roleId) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Користувач з таким логіном вже існує");
        }
        User user = new User();
        user.setUsername(username.trim());
        user.setPasswordHash(hashPassword(password));
        user.setEmail(email.trim());
        user.setRoleId(roleId);
        user.setActive(true);
        return userRepository.save(user);
    }

    
    public String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}
