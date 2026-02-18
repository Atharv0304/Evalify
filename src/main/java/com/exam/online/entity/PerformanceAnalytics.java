package com.exam.online.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "performance_analytics")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PerformanceAnalytics {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer analyticsId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_id")
    private Exam test;

    @Column(nullable = false)
    private LocalDate date;

    @Column(name = "questions_attempted")
    @Builder.Default
    private Integer questionsAttempted = 0;

    @Column(name = "questions_correct")
    @Builder.Default
    private Integer questionsCorrect = 0;

    @Column(name = "average_time_per_question")
    @Builder.Default
    private Integer averageTimePerQuestion = 0;

    @Column(name = "score_percentage", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal scorePercentage = BigDecimal.ZERO;

    @Column(name = "improvement_rate", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal improvementRate = BigDecimal.ZERO;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
