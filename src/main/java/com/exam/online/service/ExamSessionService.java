package com.exam.online.service;

import com.exam.online.entity.ExamSession;
import java.time.LocalDateTime;

/**
 * ExamSessionService - Manages student exam sessions
 * Tracks when students start and complete exams
 */
public interface ExamSessionService {
    ExamSession startExamSession(Integer examId, Integer studentId);
    ExamSession getActiveSession(Integer examId, Integer studentId);
    ExamSession endExamSession(Integer sessionId);
    void expireSession(Integer sessionId);
    Boolean isSessionExpired(Integer sessionId);
    Integer getRemainingTime(Integer sessionId);
    ExamSession getSessionById(Integer sessionId);
}
