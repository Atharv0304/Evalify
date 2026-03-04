package com.exam.online.service.impl;

import com.exam.online.dto.CreateExamWithQuestionsDTO;
import com.exam.online.dto.ExamDTO;
import com.exam.online.dto.QuestionDTO;
import com.exam.online.entity.Exam;
import com.exam.online.entity.Question;
import com.exam.online.entity.QuestionBank;
import com.exam.online.entity.User;
import com.exam.online.repository.ExamRepository;
import com.exam.online.repository.QuestionBankRepository;
import com.exam.online.repository.UserRepository;
import com.exam.online.service.EmailService;
import com.exam.online.service.ExamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ExamServiceImpl - Implementation of ExamService
 * Manages exam operations, publication, and retrieval
 */
@Service
@Transactional
public class ExamServiceImpl implements ExamService {

    @Autowired
    private ExamRepository examRepository;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private QuestionBankRepository questionBankRepository;
    
    @Autowired
    private EmailService emailService;

    @Override
    public ExamDTO createExam(ExamDTO examDTO) {
        // Get current user (admin)
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User admin = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Admin user not found"));

        Exam exam = Exam.builder()
                .examName(examDTO.getExamName())
                .description(examDTO.getDescription())
                .subject(examDTO.getSubject())
                .totalQuestions(examDTO.getTotalQuestions())
                .durationMinutes(examDTO.getDurationMinutes())
                .totalMarks(examDTO.getTotalMarks())
                .passingPercentage(examDTO.getPassingPercentage())
                .createdBy(admin)
                .isPublished(false)
                .isActive(true)
                .startDate(examDTO.getStartDate())
                .endDate(examDTO.getEndDate())
                .build();

        Exam savedExam = examRepository.save(exam);
        return mapToDTO(savedExam);
    }

    @Override
    public ExamDTO updateExam(Integer examId, ExamDTO examDTO) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        if (examDTO.getExamName() != null) exam.setExamName(examDTO.getExamName());
        if (examDTO.getDescription() != null) exam.setDescription(examDTO.getDescription());
        if (examDTO.getSubject() != null) exam.setSubject(examDTO.getSubject());
        if (examDTO.getTotalQuestions() != null) exam.setTotalQuestions(examDTO.getTotalQuestions());
        if (examDTO.getDurationMinutes() != null) exam.setDurationMinutes(examDTO.getDurationMinutes());
        if (examDTO.getTotalMarks() != null) exam.setTotalMarks(examDTO.getTotalMarks());
        if (examDTO.getPassingPercentage() != null) exam.setPassingPercentage(examDTO.getPassingPercentage());

        Exam updatedExam = examRepository.save(exam);
        return mapToDTO(updatedExam);
    }

    @Override
    public void deleteExam(Integer examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));
        exam.setIsActive(false);
        examRepository.save(exam);
    }

    @Override
    public ExamDTO getExamById(Integer examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));
        return mapToDTO(exam);
    }

    @Override
    public List<ExamDTO> getAllExams() {
        return examRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ExamDTO> getPublishedExams() {
        return examRepository.findByIsPublishedAndIsActive(true, true)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ExamDTO> getExamsByAdmin(Integer adminId) {
        return examRepository.findExamsByAdmin(adminId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public void publishExam(Integer examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));
        exam.setIsPublished(true);
        examRepository.save(exam);
        
        // Send email notifications to all students
        notifyStudentsAboutNewExam(exam);
    }

    @Override
    public void unpublishExam(Integer examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));
        exam.setIsPublished(false);
        examRepository.save(exam);
    }

    @Override
    public List<ExamDTO> getAvailableExamsForStudent() {
        return getPublishedExams();
    }

    @Override
    public List<ExamDTO> searchExamsBySubject(String subject) {
        return examRepository.findBySubject(subject)
                .stream()
                .filter(exam -> exam.getIsPublished() && exam.getIsActive())
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ExamDTO createExamByCreator(ExamDTO examDTO, String creatorUsername) {
        User creator = userRepository.findByUsername(creatorUsername)
                .orElseThrow(() -> new RuntimeException("Creator user not found"));

        Exam exam = Exam.builder()
                .examName(examDTO.getExamName())
                .description(examDTO.getDescription())
                .subject(examDTO.getSubject())
                .totalQuestions(examDTO.getTotalQuestions())
                .durationMinutes(examDTO.getDurationMinutes())
                .totalMarks(examDTO.getTotalMarks())
                .passingPercentage(examDTO.getPassingPercentage())
                .createdBy(creator)
                .isPublished(false)
                .isActive(true)
                .startDate(examDTO.getStartDate())
                .endDate(examDTO.getEndDate())
                .build();

        Exam savedExam = examRepository.save(exam);
        return mapToDTO(savedExam);
    }

    @Override
    public List<ExamDTO> getExamsByCreator(String creatorUsername) {
        User creator = userRepository.findByUsername(creatorUsername)
                .orElseThrow(() -> new RuntimeException("Creator user not found"));

        return examRepository.findByCreatedBy(creator)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ExamDTO updateExamByCreator(Integer examId, ExamDTO examDTO, String creatorUsername) {
        User creator = userRepository.findByUsername(creatorUsername)
                .orElseThrow(() -> new RuntimeException("Creator user not found"));

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        // Verify that the creator owns this exam
        if (!exam.getCreatedBy().getUserId().equals(creator.getUserId())) {
            throw new RuntimeException("You don't have permission to update this exam");
        }

        if (examDTO.getExamName() != null) exam.setExamName(examDTO.getExamName());
        if (examDTO.getDescription() != null) exam.setDescription(examDTO.getDescription());
        if (examDTO.getSubject() != null) exam.setSubject(examDTO.getSubject());
        if (examDTO.getTotalQuestions() != null) exam.setTotalQuestions(examDTO.getTotalQuestions());
        if (examDTO.getDurationMinutes() != null) exam.setDurationMinutes(examDTO.getDurationMinutes());
        if (examDTO.getTotalMarks() != null) exam.setTotalMarks(examDTO.getTotalMarks());
        if (examDTO.getPassingPercentage() != null) exam.setPassingPercentage(examDTO.getPassingPercentage());

        Exam updatedExam = examRepository.save(exam);
        return mapToDTO(updatedExam);
    }

    @Override
    public ExamDTO publishExamByCreator(Integer examId, String creatorUsername) {
        User creator = userRepository.findByUsername(creatorUsername)
                .orElseThrow(() -> new RuntimeException("Creator user not found"));

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        // Verify ownership
        if (!exam.getCreatedBy().getUserId().equals(creator.getUserId())) {
            throw new RuntimeException("You don't have permission to publish this exam");
        }

        exam.setIsPublished(true);
        Exam updatedExam = examRepository.save(exam);
        
        // Send email notifications to all students
        notifyStudentsAboutNewExam(updatedExam);
        
        return mapToDTO(updatedExam);
    }

    @Override
    public QuestionDTO createQuestionByCreator(Integer examId, QuestionDTO questionDTO, String creatorUsername) {
        User creator = userRepository.findByUsername(creatorUsername)
                .orElseThrow(() -> new RuntimeException("Creator user not found"));

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        // Verify ownership
        if (!exam.getCreatedBy().getUserId().equals(creator.getUserId())) {
            throw new RuntimeException("You don't have permission to add questions to this exam");
        }

        Question question = Question.builder()
                .exam(exam)
                .questionText(questionDTO.getQuestionText())
                .questionType(Question.QuestionType.valueOf(questionDTO.getQuestionType()))
                .optionA(questionDTO.getOptionA())
                .optionB(questionDTO.getOptionB())
                .optionC(questionDTO.getOptionC())
                .optionD(questionDTO.getOptionD())
                .correctAnswer(questionDTO.getCorrectAnswer())
                .marks(questionDTO.getMarks())
                .difficultyLevel(Question.DifficultyLevel.valueOf(questionDTO.getDifficultyLevel()))
                .questionNumber(questionDTO.getQuestionNumber())
                .isActive(true)
                .build();

        // Note: Assuming there's a QuestionRepository, this would be saved there
        // For now, we add it to exam's questions list
        if (exam.getQuestions() == null) {
            exam.setQuestions(new java.util.ArrayList<>());
        }
        exam.getQuestions().add(question);
        examRepository.save(exam);

        return mapQuestionToDTO(question);
    }

    @Override
    public List<QuestionDTO> getQuestionsByExam(Integer examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        if (exam.getQuestions() == null) {
            return new java.util.ArrayList<>();
        }

        return exam.getQuestions().stream()
                .map(this::mapQuestionToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<?> getStudentResults(String studentEmail) {
        // This would fetch results from ResultRepository based on student email
        // For now, returning empty list
        return new java.util.ArrayList<>();
    }

    @Override
    public Object getStudentExamResult(String studentEmail, Integer examId) {
        // This would fetch specific exam result from ResultRepository
        // For now, returning null
        return null;
    }
    
    @Override
    public ExamDTO createExamFromQuestionBank(CreateExamWithQuestionsDTO dto, Integer creatorId) {
        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new RuntimeException("Creator not found"));
        
        List<QuestionBank> bankQuestions = questionBankRepository.findAllById(dto.getSelectedQuestionBankIds());
        
        if (bankQuestions.isEmpty()) {
            throw new RuntimeException("No questions selected");
        }
        
        int totalMarks = bankQuestions.stream().mapToInt(QuestionBank::getMarks).sum();
        
        Exam exam = Exam.builder()
                .examName(dto.getExamName())
                .description(dto.getDescription())
                .subject(dto.getSubject())
                .totalQuestions(bankQuestions.size())
                .durationMinutes(dto.getDurationMinutes())
                .totalMarks(totalMarks)
                .passingPercentage(dto.getPassingPercentage())
                .createdBy(creator)
                .isPublished(false)
                .isActive(true)
                .build();
        
        Exam savedExam = examRepository.save(exam);
        
        List<Question> questions = bankQuestions.stream().map(bq -> Question.builder()
                .exam(savedExam)
                .questionText(bq.getQuestionText())
                .questionType(Question.QuestionType.valueOf(bq.getQuestionType().name()))
                .optionA(bq.getOptionA())
                .optionB(bq.getOptionB())
                .optionC(bq.getOptionC())
                .optionD(bq.getOptionD())
                .correctAnswer(bq.getCorrectAnswer())
                .marks(bq.getMarks())
                .difficultyLevel(Question.DifficultyLevel.valueOf(bq.getDifficultyLevel().name()))
                .language(bq.getLanguage())
                .topic(bq.getTopic())
                .explanation(bq.getExplanation())
                .isActive(true)
                .build()
        ).collect(Collectors.toList());
        
        savedExam.setQuestions(questions);
        examRepository.save(savedExam);
        
        return mapToDTO(savedExam);
    }

    private ExamDTO mapToDTO(Exam exam) {
        return ExamDTO.builder()
                .examId(exam.getExamId())
                .examName(exam.getExamName())
                .description(exam.getDescription())
                .subject(exam.getSubject())
                .totalQuestions(exam.getTotalQuestions())
                .durationMinutes(exam.getDurationMinutes())
                .totalMarks(exam.getTotalMarks())
                .passingPercentage(exam.getPassingPercentage())
                .createdByUsername(exam.getCreatedBy().getUsername())
                .isPublished(exam.getIsPublished())
                .isActive(exam.getIsActive())
                .startDate(exam.getStartDate())
                .endDate(exam.getEndDate())
                .createdAt(exam.getCreatedAt())
                .build();
    }

    private QuestionDTO mapQuestionToDTO(Question q) {
        return QuestionDTO.builder()
                .questionId(q.getQuestionId())
                .examId(q.getExam().getExamId())
                .questionText(q.getQuestionText())
                .questionType(q.getQuestionType().toString())
                .optionA(q.getOptionA())
                .optionB(q.getOptionB())
                .optionC(q.getOptionC())
                .optionD(q.getOptionD())
                .correctAnswer(q.getCorrectAnswer())
                .marks(q.getMarks())
                .difficultyLevel(q.getDifficultyLevel().toString())
                .questionNumber(q.getQuestionNumber())
                .isActive(q.getIsActive())
                .build();
    }
    
    private void notifyStudentsAboutNewExam(Exam exam) {
        try {
            // Get all students
            List<User> students = userRepository.findByRoleRoleName("STUDENT");
            
            String subject = "New Exam Published: " + exam.getExamName();
            String body = buildExamNotificationEmail(exam);
            
            // Send email to each student
            for (User student : students) {
                try {
                    emailService.sendReminderEmail(student.getEmail(), subject, body);
                } catch (Exception e) {
                    System.err.println("Failed to send email to: " + student.getEmail());
                }
            }
            
            System.out.println("Sent exam notification to " + students.size() + " students");
        } catch (Exception e) {
            System.err.println("Error sending exam notifications: " + e.getMessage());
        }
    }
    
    private String buildExamNotificationEmail(Exam exam) {
        StringBuilder html = new StringBuilder();
        html.append("<html><body style='font-family: Arial, sans-serif;'>");
        html.append("<div style='max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #ddd; border-radius: 10px;'>");
        html.append("<h2 style='color: #4CAF50;'>New Exam Available!</h2>");
        html.append("<p>A new exam has been published and is now available for you to take.</p>");
        html.append("<div style='background-color: #f9f9f9; padding: 15px; border-radius: 5px; margin: 20px 0;'>");
        html.append("<h3 style='margin-top: 0; color: #333;'>").append(exam.getExamName()).append("</h3>");
        
        if (exam.getDescription() != null) {
            html.append("<p><strong>Description:</strong> ").append(exam.getDescription()).append("</p>");
        }
        
        html.append("<p><strong>Subject:</strong> ").append(exam.getSubject() != null ? exam.getSubject() : "General").append("</p>");
        html.append("<p><strong>Total Questions:</strong> ").append(exam.getTotalQuestions()).append("</p>");
        html.append("<p><strong>Duration:</strong> ").append(exam.getDurationMinutes()).append(" minutes</p>");
        html.append("<p><strong>Total Marks:</strong> ").append(exam.getTotalMarks()).append("</p>");
        html.append("<p><strong>Passing Percentage:</strong> ").append(exam.getPassingPercentage()).append("%</p>");
        
        if (exam.getStartDate() != null) {
            html.append("<p><strong>Start Date:</strong> ").append(exam.getStartDate()).append("</p>");
        }
        if (exam.getEndDate() != null) {
            html.append("<p><strong>End Date:</strong> ").append(exam.getEndDate()).append("</p>");
        }
        
        html.append("</div>");
        html.append("<p style='text-align: center;'>");
        html.append("<a href='http://localhost:8081/student/dashboard' ");
        html.append("style='display: inline-block; padding: 12px 30px; background-color: #4CAF50; color: white; ");
        html.append("text-decoration: none; border-radius: 5px; font-weight: bold;'>");
        html.append("View Exam</a>");
        html.append("</p>");
        html.append("<p style='color: #666; font-size: 12px; margin-top: 30px;'>");
        html.append("This is an automated notification from the Online Exam System.");
        html.append("</p>");
        html.append("</div>");
        html.append("</body></html>");
        
        return html.toString();
    }
}
