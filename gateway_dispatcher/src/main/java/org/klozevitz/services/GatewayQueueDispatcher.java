package org.klozevitz.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j;
import org.klozevitz.RabbitQueue;
import org.klozevitz.entity.user.util.Role;
import org.klozevitz.interfaces.IQueueDispatcher;
import org.klozevitz.service.AppUserService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.Optional;

import static org.klozevitz.RabbitQueue.*;

@Log4j
@Service
@RequiredArgsConstructor
public class GatewayQueueDispatcher implements IQueueDispatcher {
    private final RabbitTemplate rabbitTemplate;
    private final AppUserService appUserService;

    @Override
    @RabbitListener(queues = RabbitQueue.GATEWAY_QUEUE)
    public void dispatch(Update update) {
        long telegramUserId = telegramUserId(update);
        var optionalCurrentAppUser = appUserService.findByTelegramUserId(telegramUserId);

        if (optionalCurrentAppUser.isEmpty()) {
            return;
        }

        var currentAppUser = optionalCurrentAppUser.get();
        var role = currentAppUser.getRole();
        var queue = queueByRole(role);

        assert queue != null;
        rabbitTemplate.convertAndSend(queue, update);
    }

    private long telegramUserId(Update update) {
        return Optional.ofNullable(update)
                .map(u ->
                        u.hasMessage() ? u.getMessage().getFrom().getId() :
                                u.hasCallbackQuery() ? u.getCallbackQuery().getFrom().getId() :
                                        u.hasPollAnswer() ? u.getPollAnswer().getUser().getId() :
                                                null
                )
                .orElseThrow(() -> new IllegalArgumentException("Update пустой"));
    }

    private String queueByRole(String role) {
        if (role.equals(Role.ADMIN)) {
            return ADMIN_UPDATE_QUEUE;
        }
        if (role.equals(Role.MANAGER)) {
            return MANAGER_UPDATE_QUEUE;
        }
        if (role.equals(Role.TRAINEE)) {
            return TRAINEE_UPDATE_QUEUE;
        }
        return null;
    }
}
