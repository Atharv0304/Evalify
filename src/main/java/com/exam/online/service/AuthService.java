package com.exam.online.service;

import com.exam.online.dto.InternalRegisterRequest;
import com.exam.online.dto.LoginRequest;
import com.exam.online.dto.LoginResponse;
import com.exam.online.dto.RegisterRequest;
import com.exam.online.dto.UserDTO;
import com.exam.online.entity.User;

/**
 * AuthService - Handles authentication and authorization
 * Manages user login, registration, and token generation
 */
public interface AuthService {
    LoginResponse login(LoginRequest loginRequest);
    void register(RegisterRequest registerRequest);
    Integer registerAsCreator(InternalRegisterRequest registerRequest);
    void verifyOtp(String email, String otp);
    void resendVerificationOtp(String email);
    UserDTO getCurrentUser();
    void logout();
    Boolean validateToken(String token);
}
