package org.klozevitz.services.main.role_services;

import lombok.extern.log4j.Log4j;
import org.klozevitz.IAnswerProducer;
import org.klozevitz.INode;
import org.klozevitz.annotations.ViewDispatcher;
import org.klozevitz.entity.user.util.Role;
import org.klozevitz.entity.user.util.constants.TraineeView;
import org.klozevitz.service.TraineeService;
import org.klozevitz.telegram_views.TraineeTelegramViewResolver;
import org.klozevitz.updateProcessor.filters.AbstractViewDispatcher;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.ArrayList;

@Log4j
@ViewDispatcher(role = Role.TRAINEE)
public class TraineeNodeService extends AbstractViewDispatcher implements INode {
    private final TraineeService traineeService;
    private final TraineeTelegramViewResolver telegramView;

    public TraineeNodeService(TraineeService traineeService, TraineeTelegramViewResolver telegramView, IAnswerProducer answerProducer) {
        super(answerProducer);

        this.traineeService = traineeService;
        this.telegramView = telegramView;
    }

    @Override
    public void processUpdate(Update update) {
        ArrayList<Object> answer = null;
        var telegramUserId = telegramUserId(update);
        var currentTrainee = traineeService.findByTelegramUserId(telegramUserId);
        var viewName = currentTrainee.getCurrentView();
        var view = telegramViewByName(viewName);

        try {
            if (update.hasMessage() && update.getMessage().hasText()) {
                var message = update.getMessage().getText();
                if (message.equals("/start")) {
                    answer = welcomeView(update);
                }
            } else {
                answer = view.processUpdate(update);
            }

            if (answer != null) {
                sendAnswer(answer);
            } else {
                sendBuggedMessage(update, telegramUserId);
            }
        } catch (Exception e) {
            log.debug("*******************");
            log.error(e);
            log.info(this);
            log.debug("*******************");
        }
    }


    private ArrayList<Object> welcomeView(Update update) {
        var telegramUserId = telegramUserId(update);
        traineeService.setCurrentView(telegramUserId, TraineeView.WELCOME_VIEW);

        return new ArrayList<>() {{
            add(telegramView.welcomeView(update));
            add(SendMessage.builder()
                    .text("")
                    .chatId(telegramUserId)
                    .build());
        }};
    }
}
