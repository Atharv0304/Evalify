package com.exam.online.dto;

import lombok.Data;
import java.util.List;

@Data
public class BatchCreateRequest {
    private String batchName;
    private String description;
    private String password;
    private List<String> studentEmails;
}
