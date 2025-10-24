package org.klozevitz.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j;
import org.klozevitz.entity.user.Admin;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import java.util.Optional;

@Log4j
@Service
@RequiredArgsConstructor
public class AdminService {
    private final EntityManager entityManager;

    public Optional<Admin> findByTelegramUserId(long telegramUserId) {
        try {
            Admin persistentAdmin = (Admin) entityManager.createNativeQuery(
                            "SELECT * FROM admin " +
                                    "WHERE app_user = :telegramUserId",
                            Admin.class
                    )
                    .setParameter("telegramUserId", telegramUserId)
                    .getSingleResult();

            return Optional.of(persistentAdmin);
        } catch (NoResultException e) {
            log.warn(String.format("Пользователь с telegramUserId '{%d}' не найден", telegramUserId), e);
            return Optional.empty();
        } catch (Exception e) {
            log.error(String.format("Ошибка при поиске пользователя с telegramUserId: {%d}", telegramUserId), e);
            return Optional.empty();
        }
    }

    @Transactional
    public void setCurrentView(long telegramUserId, String currentView) {
        try {
            entityManager.createNativeQuery(
                            "UPDATE admin a " +
                                    "SET current_view = :currentView " +
                                    "WHERE a.app_user = :telegramUserId",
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
}
