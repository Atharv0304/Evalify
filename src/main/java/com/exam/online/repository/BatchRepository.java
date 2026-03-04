package com.exam.online.repository;

import com.exam.online.entity.Batch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BatchRepository extends JpaRepository<Batch, Integer> {
    List<Batch> findByCreatorId(Integer creatorId);
    List<Batch> findByCreatorIdAndIsActiveTrue(Integer creatorId);
    Optional<Batch> findByBatchCode(String batchCode);
    boolean existsByBatchCode(String batchCode);
    boolean existsByBatchNameAndCreatorId(String batchName, Integer creatorId);
    List<Batch> findByIsActiveTrue();
}
