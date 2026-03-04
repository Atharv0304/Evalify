package com.exam.online.controller;

import com.exam.online.dto.*;
import com.exam.online.service.BatchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/batch")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class BatchController {

    private final BatchService batchService;

    @PostMapping("/create")
    public ResponseEntity<?> createBatch(@Valid @RequestBody BatchCreateRequest request, Authentication auth) {
        try {
            if (auth == null || auth.getName() == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Authentication required"));
            }
            
            String email = auth.getName();
            BatchResponseDTO response = batchService.createBatch(request, email);
            
            System.out.println("========== BATCH CREATION SUCCESS ==========");
            return ResponseEntity.ok(ApiResponse.success("Batch created successfully. Invitations sent!", response));
            
        } catch (IllegalArgumentException e) {
            System.err.println("========== VALIDATION ERROR ==========");
            e.printStackTrace();
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
                
        } catch (Exception e) {
            System.err.println("========== BATCH CREATION FAILED ==========");
            System.err.println("Error Type: " + e.getClass().getName());
            System.err.println("Error Message: " + e.getMessage());
            e.printStackTrace();
            
            String errorMsg = e.getMessage() != null ? e.getMessage() : "Unknown error: " + e.getClass().getSimpleName();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error(errorMsg));
        }
    }

    @PostMapping("/join")
    public ResponseEntity<?> joinBatch(@RequestBody BatchJoinRequest request) {
        try {
            Map<String, Object> response = batchService.joinBatch(request);
            
            if (Boolean.FALSE.equals(response.get("success"))) {
                return ResponseEntity.status(HttpStatus.PRECONDITION_REQUIRED).body(response);
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest()
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/creator")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEST_CREATOR', 'CREATOR')")
    public ResponseEntity<?> getCreatorBatches(Authentication auth) {
        try {
            if (auth == null || auth.getName() == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Authentication required"));
            }
            
            String email = auth.getName();
            List<BatchResponseDTO> batches = batchService.getCreatorBatches(email);
            return ResponseEntity.ok(ApiResponse.success("Batches retrieved", batches));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to get batches", e.getMessage()));
        }
    }

    @GetMapping("/student")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<?> getStudentBatches(Authentication auth) {
        try {
            if (auth == null || auth.getName() == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Authentication required"));
            }
            
            String email = auth.getName();
            List<BatchDTO> batches = batchService.getStudentBatches(email);
            return ResponseEntity.ok(ApiResponse.success("Your batches", batches));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Failed to get batches", e.getMessage()));
        }
    }

    @GetMapping("/find-by-code")
    public ResponseEntity<?> findBatchByCode(@RequestParam String code) {
        try {
            BatchResponseDTO batch = batchService.findByCode(code);
            return ResponseEntity.ok(ApiResponse.success("Batch found", batch));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/request-delete/{batchId}")
    public ResponseEntity<?> requestBatchDeletion(@PathVariable Integer batchId, Authentication auth) {
        try {
            if (auth == null || auth.getName() == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Authentication required"));
            }
            
            String email = auth.getName();
            String message = batchService.requestBatchDeletion(batchId, email);
            return ResponseEntity.ok(ApiResponse.success(message, null));
        } catch (RuntimeException e) {
            System.err.println("========== DELETE REQUEST FAILED ==========");
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            System.err.println("========== DELETE REQUEST ERROR ==========");
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to request deletion: " + e.getMessage()));
        }
    }
    
    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteBatch(@RequestBody DeleteBatchRequest request, Authentication auth) {
        try {
            if (auth == null || auth.getName() == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Authentication required"));
            }
            
            String email = auth.getName();
            String message = batchService.deleteBatch(request, email);
            return ResponseEntity.ok(ApiResponse.success(message, null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
}
