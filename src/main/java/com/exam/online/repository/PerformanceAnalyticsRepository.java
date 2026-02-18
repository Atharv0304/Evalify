package com.exam.online.repository;

import com.exam.online.entity.PerformanceAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PerformanceAnalyticsRepository extends JpaRepository<PerformanceAnalytics, Integer> {
    List<PerformanceAnalytics> findByStudentUserId(Integer studentId);
    List<PerformanceAnalytics> findByStudentUserIdOrderByDateDesc(Integer studentId);
    List<PerformanceAnalytics> findByStudentUserIdAndDateBetween(Integer studentId, LocalDate startDate, LocalDate endDate);
    Optional<PerformanceAnalytics> findByStudentUserIdAndTestExamIdAndDate(Integer studentId, Integer testId, LocalDate date);
    List<PerformanceAnalytics> findByTestExamId(Integer testId);
}
