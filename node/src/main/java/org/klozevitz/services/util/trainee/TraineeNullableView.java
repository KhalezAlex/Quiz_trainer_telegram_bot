package org.klozevitz.services.util.trainee;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j;
import org.klozevitz.annotations.TelegramView;
import org.klozevitz.entity.user.util.Role;
import org.klozevitz.entity.user.util.constants.TraineeView;
import org.klozevitz.service.TraineeService;
import org.klozevitz.telegram_views.TraineeTelegramViewResolver;
import org.klozevitz.updateProcessor.filters.AbstractTelegramView;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.ArrayList;

@Log4j
@TelegramView(name = TraineeView.NULLABLE_VIEW, role = Role.TRAINEE)
@RequiredArgsConstructor
public class TraineeNullableView extends AbstractTelegramView {
    private final TraineeService traineeService;
    private final TraineeTelegramViewResolver telegramViewResolver;

    @Override
    public ArrayList<Object> processUpdate(Update update) {
        var command = command(update);
        if (command.equals("/start")) {
            var answer = welcomeView(update);
            return answerAsList(answer);
        }
        return null;
    }

    private SendMessage welcomeView(Update update) {
        var telegramUserId = telegramUserId(update);
        traineeService.setCurrentView(telegramUserId, TraineeView.WELCOME_VIEW);
        return telegramViewResolver.welcomeView(update);
    }
}
