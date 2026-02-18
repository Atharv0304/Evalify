package com.exam.online.repository;

import com.exam.online.entity.TestAccess;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TestAccessRepository extends JpaRepository<TestAccess, Integer> {
    List<TestAccess> findByTestExamId(Integer testId);
    List<TestAccess> findByBatchBatchId(Integer batchId);
    Optional<TestAccess> findByTestExamIdAndStudentUserId(Integer testId, Integer studentId);
    List<TestAccess> findByStudentUserIdAndIsActiveTrue(Integer studentId);
    boolean existsByTestExamIdAndBatchBatchId(Integer testId, Integer batchId);
}
