package com.exam.online.dto;

import lombok.Data;

@Data
public class CreatorRegistrationRequest {
    private String username;
    private String email;
    private String password;
    private String confirmPassword;
    private String firstName;
    private String lastName;
}
