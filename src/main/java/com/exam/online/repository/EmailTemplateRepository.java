package com.exam.online.repository;

import com.exam.online.entity.EmailTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface EmailTemplateRepository extends JpaRepository<EmailTemplate, Integer> {
    
    Optional<EmailTemplate> findByTemplateNameAndIsActive(String templateName, Boolean isActive);
    
    Optional<EmailTemplate> findByTemplateName(String templateName);
}
