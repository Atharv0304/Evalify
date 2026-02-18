package com.exam.online.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "test_invitations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestInvitation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "invitation_id")
    private Integer invitationId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_id", nullable = false)
    private Exam exam;
    
    @Column(name = "candidate_email", nullable = false, length = 100)
    private String candidateEmail;
    
    @Column(name = "candidate_name", length = 200)
    private String candidateName;
    
    @Column(name = "access_token", nullable = false, unique = true)
    private String accessToken;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "invitation_status")
    @Builder.Default
    private InvitationStatus invitationStatus = InvitationStatus.PENDING;
    
    @Column(name = "sent_at")
    private LocalDateTime sentAt;
    
    @Column(name = "accessed_at")
    private LocalDateTime accessedAt;
    
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;
    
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
    
    public enum InvitationStatus {
        PENDING, SENT, ACCEPTED, EXPIRED, REVOKED
    }
}
