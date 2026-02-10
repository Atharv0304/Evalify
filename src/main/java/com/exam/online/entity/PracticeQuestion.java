package com.exam.online.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "practice_questions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PracticeQuestion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "question_text", columnDefinition = "TEXT", nullable = false)
    private String questionText;
    
    @Column(name = "option_a", length = 500)
    private String optionA;
    
    @Column(name = "option_b", length = 500)
    private String optionB;
    
    @Column(name = "option_c", length = 500)
    private String optionC;
    
    @Column(name = "option_d", length = 500)
    private String optionD;
    
    @Column(name = "correct_answer", nullable = false)
    private String correctAnswer;
    
    @Column(name = "explanation", columnDefinition = "TEXT")
    private String explanation;
    
    @Column(name = "language", length = 50, nullable = false)
    private String language;
    
    @Column(name = "topic", length = 100, nullable = false)
    private String topic;
    
    @Column(name = "difficulty")
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Difficulty difficulty = Difficulty.MEDIUM;
    
    @Column(name = "question_type")
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private QuestionType questionType = QuestionType.MCQ;
    
    @Column(name = "practice_type")
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private PracticeType practiceType = PracticeType.PROGRAMMING;
    
    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    public enum Difficulty {
        EASY, MEDIUM, HARD
    }
    
    public enum QuestionType {
        MCQ, OUTPUT, CODE_TRACE, ERROR_IDENTIFICATION, CONCEPTUAL
    }
    
    public enum PracticeType {
        PROGRAMMING, APTITUDE
    }
}
