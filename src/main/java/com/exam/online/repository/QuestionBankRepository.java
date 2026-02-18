package com.exam.online.repository;

import com.exam.online.entity.QuestionBank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface QuestionBankRepository extends JpaRepository<QuestionBank, Integer> {
    List<QuestionBank> findByCreatorIdAndLanguageAndIsActiveTrue(Integer creatorId, String language);
    List<QuestionBank> findByLanguageAndIsActiveTrue(String language);
    Long countByCreatorIdAndLanguageAndIsActiveTrue(Integer creatorId, String language);
    List<QuestionBank> findByCreatorIdAndIsActiveTrue(Integer creatorId);
}
