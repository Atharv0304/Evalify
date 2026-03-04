package com.exam.online.service;

import com.exam.online.dto.*;
import com.exam.online.entity.*;
import com.exam.online.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BatchService {

    private final BatchRepository batchRepository;
    private final BatchMemberRepository batchMemberRepository;
    private final UserRepository userRepository;
    private final CreatorRepository creatorRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;
    private final BatchDeletionOtpRepository batchDeletionOtpRepository;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${server.port:9999}")
    private String serverPort;

    @Transactional
    public BatchResponseDTO createBatch(BatchCreateRequest request, String creatorEmail) {
        try {
            User creator = userRepository.findByEmail(creatorEmail)
                    .orElseThrow(() -> new IllegalArgumentException("Creator not found"));
            
            Integer creatorId = creator.getUserId();
            if (request.getBatchName() == null || request.getBatchName().trim().isEmpty()) {
                throw new IllegalArgumentException("Batch name is required");
            }
            
            // Check if batch name already exists for this creator
            if (batchRepository.existsByBatchNameAndCreatorId(request.getBatchName(), creatorId)) {
                throw new IllegalArgumentException("A batch with this name already exists. Please choose a different name.");
            }
            
            if (request.getBatchPassword() == null || request.getBatchPassword().length() < 6) {
                throw new IllegalArgumentException("Batch password must be at least 6 characters");
            }
            if (request.getStudentEmails() == null || request.getStudentEmails().isEmpty()) {
                throw new IllegalArgumentException("At least one student email is required");
            }

            String batchCode = generateUniqueBatchCode();
            
            // Create batch
            Batch batch = Batch.builder()
                    .batchName(request.getBatchName())
                    .batchCode(batchCode)
                    .description(request.getDescription())
                    .batchPassword(passwordEncoder.encode(request.getBatchPassword()))
                    .creatorId(creatorId)
                    .isActive(true)
                    .build();
            Batch savedBatch = batchRepository.save(batch);
            
            String joinLink = "http://localhost:" + serverPort + "/api/batch/join?batchId=" + savedBatch.getBatchId();
            for (String email : request.getStudentEmails()) {
                try {
                    sendInvitationEmail(email, savedBatch, request.getBatchPassword(), joinLink);
                } catch (Exception emailEx) {
                    // Continue with other emails
                }
            }
            
            return BatchResponseDTO.builder()
                    .batchId(savedBatch.getBatchId())
                    .batchName(savedBatch.getBatchName())
                    .batchCode(savedBatch.getBatchCode())
                    .description(savedBatch.getDescription())
                    .creatorId(savedBatch.getCreatorId())
                    .memberCount(0)
                    .isActive(savedBatch.getIsActive())
                    .createdAt(savedBatch.getCreatedAt())
                    .invitedEmails(request.getStudentEmails())
                    .joinLink(joinLink)
                    .build();
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create batch: " + e.getMessage(), e);
        }
    }

    @Transactional
    public Map<String, Object> joinBatch(BatchJoinRequest request) {
        // Validate input
        if (request.getBatchId() == null) {
            throw new RuntimeException("Batch ID is required");
        }
        if (request.getBatchPassword() == null || request.getBatchPassword().trim().isEmpty()) {
            throw new RuntimeException("Batch password is required");
        }
        if (request.getStudentEmail() == null || request.getStudentEmail().trim().isEmpty()) {
            throw new RuntimeException("Student email is required");
        }

        // Find batch
        Batch batch = batchRepository.findById(request.getBatchId())
                .orElseThrow(() -> new RuntimeException("Batch not found"));

        // Validate batch is active
        if (!batch.getIsActive()) {
            throw new RuntimeException("This batch is no longer active");
        }

        // Validate password
        System.out.println("Attempting to join batch: " + batch.getBatchName());
        System.out.println("Provided password: " + request.getBatchPassword());
        System.out.println("Stored password hash: " + batch.getBatchPassword());
        System.out.println("Password matches: " + passwordEncoder.matches(request.getBatchPassword(), batch.getBatchPassword()));
        
        if (!passwordEncoder.matches(request.getBatchPassword(), batch.getBatchPassword())) {
            throw new RuntimeException("Invalid batch password");
        }

        // Check if student exists
        Optional<User> studentOpt = userRepository.findByEmail(request.getStudentEmail());
        
        if (studentOpt.isEmpty()) {
            // Student doesn't exist - return registration required
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("requiresRegistration", true);
            response.put("message", "Please register first to join this batch");
            response.put("redirectUrl", "/register?email=" + request.getStudentEmail() + "&batchId=" + request.getBatchId());
            return response;
        }

        User student = studentOpt.get();

        // Check if student role
        if (!"STUDENT".equals(student.getRole().getRoleName())) {
            throw new RuntimeException("Only students can join batches");
        }

        // Check if already a member
        boolean alreadyMember = batchMemberRepository.existsByBatchAndStudent(batch, student);
        if (alreadyMember) {
            throw new RuntimeException("You are already a member of this batch");
        }

        // Add student to batch
        BatchMember member = BatchMember.builder()
                .batch(batch)
                .student(student)
                .status(BatchMember.MemberStatus.ACTIVE)
                .joinedAt(LocalDateTime.now())
                .build();
        
        batchMemberRepository.save(member);

        System.out.println("========================================");
        System.out.println("STUDENT JOINED BATCH");
        System.out.println("Student: " + student.getEmail());
        System.out.println("Batch: " + batch.getBatchName());
        System.out.println("========================================");

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Successfully joined batch: " + batch.getBatchName());
        response.put("batchId", batch.getBatchId());
        response.put("batchName", batch.getBatchName());
        response.put("batchCode", batch.getBatchCode());
        return response;
    }

    public List<BatchResponseDTO> getCreatorBatches(String creatorEmail) {
        User creator = userRepository.findByEmail(creatorEmail)
                .orElseThrow(() -> new RuntimeException("Creator not found"));
        
        List<Batch> batches = batchRepository.findByCreatorId(creator.getUserId());
        
        return batches.stream().map(batch -> {
            int memberCount = batchMemberRepository.countByBatchAndStatus(batch, BatchMember.MemberStatus.ACTIVE);
            
            return BatchResponseDTO.builder()
                    .batchId(batch.getBatchId())
                    .batchName(batch.getBatchName())
                    .batchCode(batch.getBatchCode())
                    .description(batch.getDescription())
                    .creatorId(batch.getCreatorId())
                    .memberCount(memberCount)
                    .isActive(batch.getIsActive())
                    .createdAt(batch.getCreatedAt())
                    .build();
        }).collect(Collectors.toList());
    }

    public List<BatchDTO> getStudentBatches(String studentEmail) {
        User student = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        List<BatchMember> memberships = batchMemberRepository.findByStudentAndStatus(student, BatchMember.MemberStatus.ACTIVE);
        
        return memberships.stream().map(member -> {
            Batch batch = member.getBatch();
            return BatchDTO.builder()
                    .batchId(batch.getBatchId())
                    .batchName(batch.getBatchName())
                    .batchCode(batch.getBatchCode())
                    .description(batch.getDescription())
                    .joinedAt(member.getJoinedAt())
                    .build();
        }).collect(Collectors.toList());
    }

    private String generateUniqueBatchCode() {
        String code;
        do {
            code = generateBatchCode();
        } while (batchRepository.existsByBatchCode(code));
        return code;
    }

    private String generateBatchCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }
        return code.toString();
    }

    private void sendInvitationEmail(String toEmail, Batch batch, String plainPassword, String joinLink) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Invitation to Join Batch: " + batch.getBatchName());
            
            String content = "You have been invited to join a batch!\n\n"
                    + "Batch Name: " + batch.getBatchName() + "\n"
                    + "Batch Code: " + batch.getBatchCode() + "\n"
                    + "Batch Password: " + plainPassword + "\n\n"
                    + "Click the link below to join:\n"
                    + joinLink + "\n\n"
                    + "If you don't have an account, please register first at:\n"
                    + "http://localhost:" + serverPort + "/register\n\n"
                    + "After registration, use the join link above.";
            
            message.setText(content);
            mailSender.send(message);
            System.out.println("Invitation email sent to: " + toEmail);
        } catch (Exception e) {
            // Log silently
        }
    }
    
    public String requestBatchDeletion(Integer batchId, String creatorEmail) {
        User creator = userRepository.findByEmail(creatorEmail)
                .orElseThrow(() -> new RuntimeException("Creator not found"));
        
        Integer creatorId = creator.getUserId();
        
        Batch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new RuntimeException("Batch not found"));
        
        if (!batch.getCreatorId().equals(creatorId)) {
            throw new RuntimeException("You are not authorized to delete this batch");
        }
        
        // Generate 6-digit OTP
        String otp = String.format("%06d", new Random().nextInt(999999));
        
        // Save OTP
        BatchDeletionOtp deletionOtp = BatchDeletionOtp.builder()
                .batchId(batchId)
                .creatorId(creatorId)
                .otp(otp)
                .build();
        batchDeletionOtpRepository.save(deletionOtp);
        
        // Send OTP email
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(creatorEmail);
            message.setSubject("Batch Deletion OTP - " + batch.getBatchName());
            message.setText("Batch Deletion Request\n\n"
                    + "Batch: " + batch.getBatchName() + "\n\n"
                    + "Your OTP is: " + otp + "\n\n"
                    + "This OTP is valid for 5 minutes.\n\n"
                    + "If you did not request this, please ignore this email.");
            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send OTP email: " + e.getMessage());
        }
        
        return "OTP sent to your registered email. Please check and confirm deletion.";
    }
    
    @Transactional
    public String deleteBatch(DeleteBatchRequest request, String creatorEmail) {
        User creator = userRepository.findByEmail(creatorEmail)
                .orElseThrow(() -> new RuntimeException("Creator not found"));
        
        Integer creatorId = creator.getUserId();
        
        Batch batch = batchRepository.findById(request.getBatchId())
                .orElseThrow(() -> new RuntimeException("Batch not found"));
        
        if (!batch.getCreatorId().equals(creatorId)) {
            throw new RuntimeException("You are not authorized to delete this batch");
        }
        
        // Verify OTP
        BatchDeletionOtp otpRecord = batchDeletionOtpRepository
                .findByBatchIdAndOtpAndUsedFalse(request.getBatchId(), request.getOtp())
                .orElseThrow(() -> new RuntimeException("Invalid or expired OTP"));
        
        // Check if OTP expired
        if (otpRecord.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("OTP has expired. Please request a new one.");
        }
        
        // Mark OTP as used
        otpRecord.setUsed(true);
        batchDeletionOtpRepository.save(otpRecord);
        
        // Delete batch
        batchRepository.delete(batch);
        
        return "Batch deleted successfully";
    }

    public BatchResponseDTO findByCode(String code) {
        Batch batch = batchRepository.findByBatchCode(code)
                .orElseThrow(() -> new RuntimeException("Batch not found with code: " + code));
        
        int memberCount = batchMemberRepository.countByBatchAndStatus(batch, BatchMember.MemberStatus.ACTIVE);
        
        return BatchResponseDTO.builder()
                .batchId(batch.getBatchId())
                .batchName(batch.getBatchName())
                .batchCode(batch.getBatchCode())
                .description(batch.getDescription())
                .creatorId(batch.getCreatorId())
                .memberCount(memberCount)
                .isActive(batch.getIsActive())
                .createdAt(batch.getCreatedAt())
                .build();
    }
}
