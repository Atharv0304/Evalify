package com.exam.online.security;

import com.exam.online.entity.User;
import com.exam.online.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * AuthenticationHelper - Utility for extracting authenticated user information
 * Provides secure methods to get current user from SecurityContext
 */
@Component
@RequiredArgsConstructor
public class AuthenticationHelper {

    private final UserRepository userRepository;

    /**
     * Get email of currently authenticated user
     * @return email from Authentication principal
     * @throws IllegalStateException if user is not authenticated
     */
    public String getCurrentUserEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            throw new IllegalStateException("No authenticated user found");
        }
        return auth.getName();
    }

    /**
     * Get email from Authentication object
     * @param auth Authentication object
     * @return email from principal
     * @throws IllegalArgumentException if authentication is null
     */
    public String getEmailFromAuth(Authentication auth) {
        if (auth == null || auth.getName() == null) {
            throw new IllegalArgumentException("Authentication required");
        }
        return auth.getName();
    }

    /**
     * Get full User entity of currently authenticated user
     * @return User entity
     * @throws IllegalStateException if user not found
     */
    public User getCurrentUser() {
        String email = getCurrentUserEmail();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("User not found: " + email));
    }

    /**
     * Get User entity from Authentication object
     * @param auth Authentication object
     * @return User entity
     * @throws IllegalArgumentException if user not found
     */
    public User getUserFromAuth(Authentication auth) {
        String email = getEmailFromAuth(auth);
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + email));
    }

    /**
     * Check if user is authenticated
     * @return true if authenticated, false otherwise
     */
    public boolean isAuthenticated() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated() && auth.getName() != null;
    }
}
