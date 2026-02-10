package com.exam.online.dto;

import lombok.*;

/**
 * LoginRequest DTO - For user login requests
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {
    private String username;
    private String password;
}
