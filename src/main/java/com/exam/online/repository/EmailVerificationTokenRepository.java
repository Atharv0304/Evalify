package com.exam.online.repository;

import com.exam.online.entity.EmailVerificationToken;
import com.exam.online.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, Integer> {
    Optional<EmailVerificationToken> findByOtp(String otp);
    Optional<EmailVerificationToken> findByUser(User user);
    java.util.List<EmailVerificationToken> findByUserAndUsed(User user, boolean used);
    void deleteByUser(User user);
}
