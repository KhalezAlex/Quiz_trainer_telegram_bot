package org.klozevitz.service.repository;

import org.klozevitz.entity.buisiness_entities.TestQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ITestQuestionsRepository extends JpaRepository<TestQuestion, Long> {
    List<TestQuestion> findAllBySectionId(long sectionId);
}
