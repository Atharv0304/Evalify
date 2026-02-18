package com.exam.online.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreatorRegistrationRequest {
    private String name;
    private String email;
    private String password;
}
