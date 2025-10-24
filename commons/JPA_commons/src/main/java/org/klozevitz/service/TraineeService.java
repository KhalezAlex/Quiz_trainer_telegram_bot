package org.klozevitz.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j;
import org.klozevitz.entity.user.Admin;
import org.klozevitz.entity.user.Trainee;
import org.klozevitz.entity.user.util.CurrentTest;
import org.klozevitz.service.repository.ITraineeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;

@Log4j
@Service
@RequiredArgsConstructor
public class TraineeService {
    private final EntityManager entityManager;
    private final ITraineeRepository repo;
    private final ObjectMapper objectMapper;

    public Trainee findByTelegramUserId(long telegramUserId) {
        return repo.findByAppUserTelegramUserId(telegramUserId).orElse(null);
    }

    @Transactional
    public void setCurrentView(long telegramUserId, String currentView) {
        try {
            entityManager.createNativeQuery(
                            "UPDATE trainee t " +
                                    "SET current_view = :currentView " +
                                    "WHERE t.app_user = :telegramUserId",
                            Admin.class
                    )
                    .setParameter("currentView", currentView)
                    .setParameter("telegramUserId", telegramUserId)
                    .executeUpdate();
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new RuntimeException("Failed to update current view", e);
        }
    }

    public void save(Trainee trainee) {
        repo.save(trainee);
    }

    public void saveCurrentTest(Trainee trainee, CurrentTest currentTest) {
        JsonNode currentTestNode = objectMapper.valueToTree(currentTest);
        trainee.setCurrentTest(currentTestNode);
        repo.save(trainee);
    }

    public CurrentTest getTraineeCurrentTest(Trainee trainee) {
        JsonNode jsonNode = trainee.getCurrentTest();
        if (jsonNode == null) {
            return null;
        }
        return objectMapper.convertValue(jsonNode, CurrentTest.class);
    }
}
