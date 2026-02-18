package com.exam.online.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreatorResponse {
    private Integer id;
    private String name;
    private String email;
    private String role;
    private Boolean isVerified;
    private String token;
}
