package com.exam.online.repository;

import com.exam.online.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

/**
 * UserRepository - JPA Repository for User entity
 * Provides CRUD operations and custom queries for users
 */
@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    Optional<User> findByUsernameOrEmail(String username, String email);
    List<User> findByRoleRoleName(String roleName);
    Boolean existsByUsername(String username);
    Boolean existsByEmail(String email);
}
