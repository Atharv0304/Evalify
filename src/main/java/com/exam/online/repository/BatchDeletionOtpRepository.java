package com.exam.online.repository;

import com.exam.online.entity.BatchDeletionOtp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface BatchDeletionOtpRepository extends JpaRepository<BatchDeletionOtp, Integer> {
    Optional<BatchDeletionOtp> findByBatchIdAndOtpAndUsedFalse(Integer batchId, String otp);
}
