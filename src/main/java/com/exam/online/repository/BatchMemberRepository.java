package com.exam.online.repository;

import com.exam.online.entity.Batch;
import com.exam.online.entity.BatchMember;
import com.exam.online.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BatchMemberRepository extends JpaRepository<BatchMember, Integer> {
    List<BatchMember> findByBatchBatchId(Integer batchId);
    List<BatchMember> findByStudentUserId(Integer studentId);
    List<BatchMember> findByStudentAndStatus(User student, BatchMember.MemberStatus status);
    List<BatchMember> findByStudentUserIdAndStatus(Integer studentId, BatchMember.MemberStatus status);
    Optional<BatchMember> findByBatchBatchIdAndStudentUserId(Integer batchId, Integer studentId);
    boolean existsByBatchAndStudent(Batch batch, User student);
    boolean existsByBatchBatchIdAndStudentUserId(Integer batchId, Integer studentId);
    int countByBatchAndStatus(Batch batch, BatchMember.MemberStatus status);
    long countByBatchBatchIdAndStatus(Integer batchId, BatchMember.MemberStatus status);
}
