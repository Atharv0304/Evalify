package com.exam.onlineexam.repository;

import com.exam.onlineexam.entity.Role;
import com.exam.onlineexam.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    List<User> findByRoleAndEnabled(Role role, boolean enabled);
}
