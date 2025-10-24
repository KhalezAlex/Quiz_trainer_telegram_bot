package org.klozevitz.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j;
import org.klozevitz.entity.buisiness_entities.TestQuestion;
import org.klozevitz.service.repository.ITestQuestionsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Log4j
@Service
@RequiredArgsConstructor
public class TestQuestionService {
    private final EntityManager entityManager;
    private final ITestQuestionsRepository repo;

    @Transactional
    public int questionsAmountBySectionNumber(int sectionNumber) {
        try {
            return ((Number) entityManager
                    .createNativeQuery(
                            "SELECT COUNT(*) " +
                                    "FROM test_question tqt " +
                                    "JOIN section st " +
                                    "ON tqt.section = st.id " +
                                    "WHERE st.number = :sectionNumber"
                    )
                    .setParameter("sectionNumber", sectionNumber)
                    .getSingleResult())
                    .intValue();
        } catch (Exception e) {
            return 0;
        }
    }

    @Transactional
    public List<TestQuestion> findTestQuestionsBySectionNumberAndOffset(int sectionNumber, int offset) {
        try {
            return (List<TestQuestion>) entityManager.createNativeQuery(
                            "SELECT * " +
                                    "FROM test_question tqt " +
                                    "JOIN section st " +
                                    "ON tqt.section = st.id " +
                                    "WHERE st.number = :sectionNumber " +
                                    "ORDER BY tqt.number ASC " +
                                    "LIMIT 10 OFFSET :offset",
                            TestQuestion.class)
                    .setParameter("sectionNumber", sectionNumber)
                    .setParameter("offset", offset)
                    .getResultList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    @Transactional
    public List<TestQuestion> findTestQuestionsBySectionNumber(int sectionNumber) {
        try {
            return (List<TestQuestion>) entityManager.createNativeQuery(
                            "SELECT * " +
                                    "FROM test_question tqt " +
                                    "JOIN section st " +
                                    "ON tqt.section = st.id " +
                                    "WHERE st.number = :sectionNumber " +
                                    "ORDER BY tqt.number ASC",
                            TestQuestion.class)
                    .setParameter("sectionNumber", sectionNumber)
                    .getResultList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    @Transactional
    public TestQuestion findBySectionNumberAndTestQuestionNumber(int sectionNumber, int testQuestionNumber) {
        try {
            return (TestQuestion) entityManager.createNativeQuery(
                            "SELECT * " +
                                    "FROM test_question tqt " +
                                    "JOIN section st " +
                                    "ON tqt.section = st.id " +
                                    "WHERE st.number = :sectionNumber " +
                                    "AND tqt.number = :testQuestionNumber",
                            TestQuestion.class)
                    .setParameter("sectionNumber", sectionNumber)
                    .setParameter("testQuestionNumber", testQuestionNumber)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }

    @Transactional
    public List<TestQuestion> findAllBySectionId(long sectionId) {
        return repo.findAllBySectionId(sectionId);
    }

    @Transactional
    public Optional<TestQuestion> findById(long id) {
        return repo.findById(id);
    }

    @Transactional
    public void save(TestQuestion testQuestion) {
        repo.save(testQuestion);
    }
}
