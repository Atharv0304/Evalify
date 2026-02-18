package com.exam.online.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreatorLoginRequest {
    private String email;
    private String password;
}
