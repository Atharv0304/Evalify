package com.exam.online.repository;

import com.exam.online.entity.BatchMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BatchMemberRepository extends JpaRepository<BatchMember, Integer> {
    List<BatchMember> findByBatchBatchId(Integer batchId);
    List<BatchMember> findByStudentUserId(Integer studentId);
    List<BatchMember> findByStudentUserIdAndStatus(Integer studentId, BatchMember.MemberStatus status);
    Optional<BatchMember> findByBatchBatchIdAndStudentUserId(Integer batchId, Integer studentId);
    boolean existsByBatchBatchIdAndStudentUserId(Integer batchId, Integer studentId);
    long countByBatchBatchIdAndStatus(Integer batchId, BatchMember.MemberStatus status);
}
