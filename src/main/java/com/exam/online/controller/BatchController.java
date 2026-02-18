package com.exam.online.controller;

import com.exam.online.dto.ApiResponse;
import com.exam.online.dto.BatchCreateRequest;
import com.exam.online.service.BatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/batch")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class BatchController {

    private final BatchService batchService;

    @PostMapping("/create")
    public ResponseEntity<ApiResponse> createBatch(@RequestBody BatchCreateRequest request) {
        try {
            String batchCode = batchService.createBatch(request);
            return ResponseEntity.ok(ApiResponse.success("Batch created successfully", 
                java.util.Map.of("batchCode", batchCode)));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to create batch", e.getMessage()));
        }
    }

    @GetMapping("/creator")
    public ResponseEntity<ApiResponse> getCreatorBatches() {
        try {
            return ResponseEntity.ok(ApiResponse.success("Batches retrieved", 
                batchService.getCreatorBatches()));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to get batches", e.getMessage()));
        }
    }
}
