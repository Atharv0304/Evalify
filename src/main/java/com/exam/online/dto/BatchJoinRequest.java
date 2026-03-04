package com.exam.online.dto;

import lombok.Data;

@Data
public class BatchJoinRequest {
    private Integer batchId;
    private String batchPassword;
    private String studentEmail;
}
