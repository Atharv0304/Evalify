package com.exam.online.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;
import java.util.List;

@Data
@ToString
public class BatchCreateRequest {
    
    @JsonProperty("batchName")
    @NotBlank(message = "Batch name is required")
    @Size(min = 3, max = 200, message = "Batch name must be between 3 and 200 characters")
    private String batchName;
    
    @JsonProperty("batchPassword")
    @NotBlank(message = "Batch password is required")
    @Size(min = 6, max = 50, message = "Batch password must be between 6 and 50 characters")
    private String batchPassword;
    
    @JsonProperty("description")
    private String description;
    
    @JsonProperty("studentEmails")
    @NotNull(message = "Student emails list cannot be null")
    @NotEmpty(message = "At least one student email is required")
    private List<String> studentEmails;
}
