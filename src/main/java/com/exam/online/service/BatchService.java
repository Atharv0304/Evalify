package com.exam.online.service;

import com.exam.online.dto.BatchCreateRequest;
import com.exam.online.entity.Batch;
import com.exam.online.repository.BatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class BatchService {

    private final BatchRepository batchRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public String createBatch(BatchCreateRequest request) {
        // Generate unique batch code
        String batchCode = generateBatchCode();
        
        // Create batch
        Batch batch = new Batch();
        batch.setBatchName(request.getBatchName());
        batch.setBatchCode(batchCode);
        batch.setDescription(request.getDescription());
        batch.setBatchPassword(passwordEncoder.encode(request.getPassword()));
        batch.setCreatorId(1); // TODO: Get from security context
        batch.setIsActive(true);
        
        batchRepository.save(batch);
        
        // TODO: Send invitation emails to students
        
        return batchCode;
    }

    public List<Batch> getCreatorBatches() {
        // TODO: Get creator ID from security context
        return batchRepository.findByCreatorId(1);
    }

    private String generateBatchCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }
        return code.toString();
    }
}
