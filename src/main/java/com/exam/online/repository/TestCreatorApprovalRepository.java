package com.exam.online.repository;

import com.exam.online.entity.TestCreatorApproval;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TestCreatorApprovalRepository extends JpaRepository<TestCreatorApproval, Integer> {
    
    Optional<TestCreatorApproval> findByCreatorUserId(Integer creatorId);
    
    List<TestCreatorApproval> findByStatus(TestCreatorApproval.ApprovalStatus status);
    
    List<TestCreatorApproval> findByStatusOrderByCreatedAtDesc(TestCreatorApproval.ApprovalStatus status);
    
    @Query("SELECT COUNT(tca) FROM TestCreatorApproval tca WHERE tca.status = 'PENDING'")
    long countPendingApprovals();
}
