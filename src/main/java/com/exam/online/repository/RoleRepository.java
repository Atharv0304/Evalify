package com.exam.online.repository;

import com.exam.online.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * RoleRepository - JPA Repository for Role entity
 * Provides CRUD operations and custom queries for roles
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Integer> {
    Optional<Role> findByRoleName(String roleName);
}
