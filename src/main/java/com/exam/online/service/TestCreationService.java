package com.exam.online.service;

import com.exam.online.dto.AddQuestionDTO;
import com.exam.online.dto.CreateTestDTO;
import com.exam.online.entity.*;
import com.exam.online.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.mail.internet.MimeMessage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TestCreationService {
    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;
    private final ExamAllowedStudentRepository allowedStudentRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;

    @Transactional
    public Map<String, Object> createTest(CreateTestDTO dto, Integer creatorId) {
        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new RuntimeException("Creator not found"));

        Exam exam = Exam.builder()
                .examName(dto.getTestName())
                .testPassword(passwordEncoder.encode(dto.getTestPassword()))
                .durationMinutes(dto.getDurationHours() * 60)
                .totalQuestions(0)
                .totalMarks(0)
                .createdBy(creator)
                .isPublished(false)
                .isActive(true)
                .build();

        Exam savedExam = examRepository.save(exam);

        if (dto.getAllowedEmails() != null) {
            for (String email : dto.getAllowedEmails()) {
                ExamAllowedStudent allowed = ExamAllowedStudent.builder()
                        .examId(savedExam.getExamId())
                        .studentEmail(email)
                        .build();
                allowedStudentRepository.save(allowed);
            }
        }

        Map<String, Object> response = new HashMap<>();
        response.put("examId", savedExam.getExamId());
        response.put("testName", savedExam.getExamName());
        response.put("marksPerQuestion", dto.getMarksPerQuestion());
        response.put("message", "Test created. Now add questions.");
        return response;
    }

    @Transactional
    public Map<String, Object> createTestByUsername(CreateTestDTO dto, String usernameOrEmail) {
        System.out.println("Looking for user with: " + usernameOrEmail);
        
        // Try to find in users table first
        User creator = userRepository.findByUsername(usernameOrEmail)
                .or(() -> userRepository.findByEmail(usernameOrEmail))
                .orElse(null);
        
        if (creator != null) {
            System.out.println("Found user in users table: " + creator.getUserId());
            return createTest(dto, creator.getUserId());
        }
        
        // If not found in users, check if it's a Creator from creators table
        // Create a temporary user entry for the creator
        throw new RuntimeException("Creator login detected. Please register as TEST_CREATOR role in the main system first.");
    }

    @Transactional
    public Map<String, Object> addQuestion(AddQuestionDTO dto, Integer marksPerQuestion) {
        Exam exam = examRepository.findById(dto.getExamId())
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        Question question = Question.builder()
                .exam(exam)
                .questionText(dto.getQuestionText())
                .questionType(Question.QuestionType.MULTIPLE_CHOICE)
                .optionA(dto.getOptionA())
                .optionB(dto.getOptionB())
                .optionC(dto.getOptionC())
                .optionD(dto.getOptionD())
                .correctAnswer(dto.getCorrectAnswer())
                .marks(marksPerQuestion)
                .isActive(true)
                .build();

        questionRepository.save(question);

        exam.setTotalQuestions(exam.getTotalQuestions() + 1);
        exam.setTotalMarks(exam.getTotalMarks() + marksPerQuestion);
        examRepository.save(exam);

        Map<String, Object> response = new HashMap<>();
        response.put("questionAdded", true);
        response.put("totalQuestions", exam.getTotalQuestions());
        response.put("totalMarks", exam.getTotalMarks());
        return response;
    }

    @Transactional
    public Map<String, Object> completeTest(Integer examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        if (exam.getTotalQuestions() == 0) {
            throw new RuntimeException("Add at least one question");
        }

        exam.setIsPublished(true);
        examRepository.save(exam);
        
        // Send emails to allowed students
        List<ExamAllowedStudent> allowedStudents = allowedStudentRepository.findByExamId(examId);
        for (ExamAllowedStudent student : allowedStudents) {
            sendTestInvitationEmail(student.getStudentEmail(), exam);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Test created successfully!");
        response.put("examId", exam.getExamId());
        response.put("testName", exam.getExamName());
        response.put("totalQuestions", exam.getTotalQuestions());
        response.put("totalMarks", exam.getTotalMarks());
        return response;
    }
    
    private void sendTestInvitationEmail(String email, Exam exam) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            
            helper.setTo(email);
            helper.setSubject("Test Assigned: " + exam.getExamName());
            
            String content = "<h3>You have been assigned a test</h3>"
                + "<p><strong>Test Name:</strong> " + exam.getExamName() + "</p>"
                + "<p><strong>Duration:</strong> " + exam.getDurationMinutes() + " minutes</p>"
                + "<p><strong>Total Marks:</strong> " + exam.getTotalMarks() + "</p>"
                + "<p><strong>Total Questions:</strong> " + exam.getTotalQuestions() + "</p>"
                + "<p>Please login to take the test. You will need the test password to start.</p>"
                + "<p>If you don't have an account, please register as a student first.</p>"
                + "<p><a href='http://localhost:8081/login'>Login Here</a></p>";
            
            helper.setText(content, true);
            mailSender.send(message);
        } catch (Exception e) {
            // Log error but don't fail the test creation
            System.err.println("Failed to send email to " + email + ": " + e.getMessage());
        }
    }
}
