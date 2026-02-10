package com.exam.online.service.impl;

import com.exam.online.entity.Exam;
import com.exam.online.entity.ExamSession;
import com.exam.online.entity.User;
import com.exam.online.repository.ExamRepository;
import com.exam.online.repository.ExamSessionRepository;
import com.exam.online.repository.UserRepository;
import com.exam.online.service.ExamSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

/**
 * ExamSessionServiceImpl - Implementation of ExamSessionService
 * Manages exam session lifecycle
 */
@Service
@Transactional
public class ExamSessionServiceImpl implements ExamSessionService {

    @Autowired
    private ExamSessionRepository examSessionRepository;

    @Autowired
    private ExamRepository examRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public ExamSession startExamSession(Integer examId, Integer studentId) {
        // Check if student already has an active session
        ExamSession existingSession = examSessionRepository.findByExamExamIdAndStudentUserId(examId, studentId)
                .orElse(null);

        if (existingSession != null && existingSession.getStatus() == ExamSession.SessionStatus.IN_PROGRESS) {
            throw new RuntimeException("Student already has an active session for this exam");
        }

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        ExamSession session = ExamSession.builder()
                .exam(exam)
                .student(student)
                .status(ExamSession.SessionStatus.IN_PROGRESS)
                .totalTimeSpentSeconds(0)
                .build();

        return examSessionRepository.save(session);
    }

    @Override
    public ExamSession getActiveSession(Integer examId, Integer studentId) {
        return examSessionRepository.findByExamExamIdAndStudentUserId(examId, studentId)
                .orElseThrow(() -> new RuntimeException("Active session not found"));
    }

    @Override
    public ExamSession endExamSession(Integer sessionId) {
        ExamSession session = examSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        session.setEndTime(LocalDateTime.now());
        session.setStatus(ExamSession.SessionStatus.SUBMITTED);

        // Calculate total time spent
        if (session.getStartTime() != null && session.getEndTime() != null) {
            long seconds = java.time.temporal.ChronoUnit.SECONDS.between(
                    session.getStartTime(), session.getEndTime()
            );
            session.setTotalTimeSpentSeconds((int) seconds);
        }

        return examSessionRepository.save(session);
    }

    @Override
    public void expireSession(Integer sessionId) {
        ExamSession session = examSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        session.setStatus(ExamSession.SessionStatus.EXPIRED);
        session.setEndTime(LocalDateTime.now());

        examSessionRepository.save(session);
    }

    @Override
    public Boolean isSessionExpired(Integer sessionId) {
        ExamSession session = examSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        if (session.getStatus() == ExamSession.SessionStatus.EXPIRED) {
            return true;
        }

        // Check if exam duration has exceeded
        int durationMinutes = session.getExam().getDurationMinutes();
        LocalDateTime expiryTime = session.getStartTime().plusMinutes(durationMinutes);

        return LocalDateTime.now().isAfter(expiryTime);
    }

    @Override
    public Integer getRemainingTime(Integer sessionId) {
        ExamSession session = examSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        int durationSeconds = session.getExam().getDurationMinutes() * 60;
        long elapsedSeconds = java.time.temporal.ChronoUnit.SECONDS.between(
                session.getStartTime(), LocalDateTime.now()
        );

        int remaining = (int)(durationSeconds - elapsedSeconds);
        return Math.max(0, remaining);
    }

    @Override
    public ExamSession getSessionById(Integer sessionId) {
        return examSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));
    }
}
