package com.exam.online.repository;

import com.exam.online.entity.Creator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CreatorRepository extends JpaRepository<Creator, Integer> {
    Optional<Creator> findByEmail(String email);
    Optional<Creator> findByVerificationToken(String token);
    Boolean existsByEmail(String email);
}
