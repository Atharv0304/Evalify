package com.exam.online.repository;

import com.exam.online.entity.StudentProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudentProgressRepository extends JpaRepository<StudentProgress, Integer> {
    List<StudentProgress> findByStudentUserId(Integer studentId);
    Optional<StudentProgress> findByStudentUserIdAndLanguageAndTopicAndDifficulty(
        Integer studentId, String language, String topic, String difficulty);
    List<StudentProgress> findByStudentUserIdAndLanguage(Integer studentId, String language);
    List<StudentProgress> findByStudentUserIdOrderByLastPracticedDesc(Integer studentId);
}
