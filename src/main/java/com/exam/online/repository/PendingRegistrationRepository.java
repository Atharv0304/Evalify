package com.exam.online.repository;

import com.exam.online.entity.PendingRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PendingRegistrationRepository extends JpaRepository<PendingRegistration, Long> {
    Optional<PendingRegistration> findByEmail(String email);
    Optional<PendingRegistration> findByUsername(String username);
    Optional<PendingRegistration> findByPhoneNumber(String phoneNumber);
    Optional<PendingRegistration> findByEmailOtp(String emailOtp);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByPhoneNumber(String phoneNumber);
}
