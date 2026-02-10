package com.exam.online.dto;

import lombok.*;

/**
 * UserDTO - Used for user registration and login requests/responses
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {
    private Integer userId;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String roleName;
    private Boolean isActive;
}
