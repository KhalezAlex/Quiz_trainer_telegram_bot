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
@TelegramView(name = TraineeView.WELCOME_VIEW, role = Role.TRAINEE)
@RequiredArgsConstructor
public class TraineeWelcomeView extends AbstractTelegramView {
    private final TraineeService traineeService;
    private final TraineeTelegramViewResolver telegramViewResolver;

    @Override
    public ArrayList<Object> processUpdate(Update update) {
        if (!update.hasCallbackQuery() || !update.getCallbackQuery().getData().startsWith("/")) {
            return null;
        }

        SendMessage answer;
        var command = command(update);

        if (command.equals("/test_type_choice_view")) {
            answer = testTypeChoiceView(update);
            return answerAsList(answer);
        }
        return null;
    }


    private SendMessage testTypeChoiceView(Update update) {
        var telegramUserId = telegramUserId(update);
        traineeService.setCurrentView(telegramUserId, TraineeView.TEST_TYPE_CHOICE_VIEW);

        return telegramViewResolver.testTypeChoiceView(update);
    }
}
