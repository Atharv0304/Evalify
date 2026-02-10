package com.exam.online.dto;

import lombok.*;

/**
 * LoginResponse DTO - For user login responses (includes JWT token)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponse {
    private String token;
    @Builder.Default
    private String type = "Bearer";
    private Integer userId;
    private String username;
    private String email;
    private String roleId;
    private String message;
}
