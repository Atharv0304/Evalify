package com.exam.online.service;

import com.exam.online.dto.UserDTO;
import java.util.List;

/**
 * UserService - Handles user management
 * Manages user creation, updates, and retrieval
 */
public interface UserService {
    UserDTO getUserById(Integer userId);
    UserDTO getUserByUsername(String username);
    List<UserDTO> getAllUsers();
    List<UserDTO> getUsersByRole(String roleName);
    void updateUser(Integer userId, UserDTO userDTO);
    void deleteUser(Integer userId);
    void changePassword(Integer userId, String oldPassword, String newPassword);
    Boolean existsByUsername(String username);
    Boolean existsByEmail(String email);
}
