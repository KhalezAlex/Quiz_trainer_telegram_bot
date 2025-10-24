package org.klozevitz.service.repository;

import org.klozevitz.entity.user.Trainee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ITraineeRepository extends JpaRepository<Trainee, Long> {
    Optional<Trainee> findByAppUserTelegramUserId(long telegramUserId);

}
