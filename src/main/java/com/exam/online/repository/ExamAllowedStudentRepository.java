package com.exam.online.repository;

import com.exam.online.entity.ExamAllowedStudent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ExamAllowedStudentRepository extends JpaRepository<ExamAllowedStudent, Integer> {
    List<ExamAllowedStudent> findByExamId(Integer examId);
    boolean existsByExamIdAndStudentEmail(Integer examId, String studentEmail);
}
