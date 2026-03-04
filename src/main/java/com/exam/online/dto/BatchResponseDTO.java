package com.exam.online.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class BatchResponseDTO {
    private Integer batchId;
    private String batchName;
    private String batchCode;
    private String description;
    private Integer creatorId;
    private Integer memberCount;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private List<String> invitedEmails;
    private String joinLink;
}
