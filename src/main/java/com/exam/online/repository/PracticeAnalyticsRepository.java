package com.exam.online.repository;

import com.exam.online.entity.PracticeAnalytics;
import com.exam.online.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PracticeAnalyticsRepository extends JpaRepository<PracticeAnalytics, Long> {
    List<PracticeAnalytics> findByUser(User user);
    Optional<PracticeAnalytics> findByUserAndLanguageAndLevel(User user, String language, String level);
    List<PracticeAnalytics> findByUserOrderByAccuracyPercentageAsc(User user);
}
