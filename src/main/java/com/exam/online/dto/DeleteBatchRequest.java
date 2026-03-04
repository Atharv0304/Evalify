package com.exam.online.dto;

import lombok.Data;

@Data
public class DeleteBatchRequest {
    private Integer batchId;
    private String otp;
}
