package com.exam.online.repository;

import com.exam.online.entity.PendingCreatorRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PendingCreatorRegistrationRepository extends JpaRepository<PendingCreatorRegistration, Long> {
    Optional<PendingCreatorRegistration> findByEmail(String email);
    Optional<PendingCreatorRegistration> findByUsername(String username);
    Optional<PendingCreatorRegistration> findByRazorpayOrderId(String orderId);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
}
