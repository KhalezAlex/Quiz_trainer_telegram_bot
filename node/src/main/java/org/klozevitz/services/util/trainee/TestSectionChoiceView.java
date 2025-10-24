package org.klozevitz.services.util.trainee;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j;
import org.klozevitz.annotations.TelegramView;
import org.klozevitz.entity.user.util.Role;
import org.klozevitz.entity.user.util.constants.TraineeView;
import org.klozevitz.service.SectionService;
import org.klozevitz.service.TestQuestionService;
import org.klozevitz.service.TraineeService;
import org.klozevitz.telegram_views.TraineeTelegramViewResolver;
import org.klozevitz.updateProcessor.filters.AbstractTelegramView;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.ArrayList;

@Log4j
@TelegramView(name = TraineeView.TEST_SECTION_CHOICE_VIEW, role = Role.TRAINEE)
@RequiredArgsConstructor
public class TestSectionChoiceView extends AbstractTelegramView {
    private final TraineeService traineeService;
    private final TestQuestionService testQuestionService;
    private final SectionService sectionService;
    private final TraineeTelegramViewResolver telegramViewResolver;

    @Override
    public ArrayList<Object> processUpdate(Update update) {
        if (!update.hasCallbackQuery() || !update.getCallbackQuery().getData().startsWith("/")) {
            return null;
        }

        SendMessage answer;
        var command = command(update);

        if (command.equals("/start")) {
            answer = welcomeView(update);
            return answerAsList(answer);
        }

        if (command.startsWith("/section_")) {
            answer = questionsChoiceView(update);
            return answerAsList(answer);
        }
        return null;
    }

    private SendMessage welcomeView(Update update) {
        var telegramUserId = telegramUserId(update);
        traineeService.setCurrentView(telegramUserId, TraineeView.WELCOME_VIEW);
        return telegramViewResolver.welcomeView(update);
    }

    private SendMessage questionsChoiceView(Update update) {
        var telegramUserId = telegramUserId(update);
        var command = command(update);
        var sectionNumber = Integer.parseInt(command.split("_")[1]);
        var sectionName = sectionService.findNameBySectionNumber(sectionNumber);
        var testQuestionsAmount = testQuestionService.questionsAmountBySectionNumber(sectionNumber);

        traineeService.setCurrentView(telegramUserId, TraineeView.TEST_QUESTIONS_CHOICE_VIEW);

        return telegramViewResolver.testQuestionsChoiceView(update, testQuestionsAmount, sectionName);
    }
}
