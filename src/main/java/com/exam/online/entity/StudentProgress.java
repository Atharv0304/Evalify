package com.exam.online.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "student_progress")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer progressId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Column(length = 50)
    private String language;

    @Column(length = 100)
    private String topic;

    @Column(length = 20)
    private String difficulty;

    @Column(name = "total_attempted")
    @Builder.Default
    private Integer totalAttempted = 0;

    @Column(name = "total_correct")
    @Builder.Default
    private Integer totalCorrect = 0;

    @Column(name = "total_time_spent")
    @Builder.Default
    private Integer totalTimeSpent = 0;

    @Column(name = "last_practiced")
    private LocalDateTime lastPracticed;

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

    public double getAccuracyPercentage() {
        if (totalAttempted == 0) return 0.0;
        return (totalCorrect * 100.0) / totalAttempted;
    }
}
