package com.exam.online.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BatchDTO {
    private Integer batchId;
    private String batchName;
    private String batchCode;
    private String description;
    private Integer creatorId;
    private String creatorName;
    private Boolean isActive;
    private Integer memberCount;
    private String createdAt;
}
