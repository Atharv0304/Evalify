package com.exam.online.dto;

import lombok.*;

/**
 * TestCreatorRegistrationRequest - Request to register as a test creator
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestCreatorRegistrationRequest {
    private String username;
    private String email;
    private String password;
    private String firstName;
    private String lastName;
    private String organization;  // Organization/Institute name
    private String department;    // Department
}
