package org.klozevitz.services.util.trainee;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j;
import org.klozevitz.annotations.TelegramView;
import org.klozevitz.entity.user.Trainee;
import org.klozevitz.entity.user.util.CurrentTest;
import org.klozevitz.entity.user.util.Role;
import org.klozevitz.entity.user.util.constants.TraineeView;
import org.klozevitz.service.TraineeService;
import org.klozevitz.telegram_views.TraineeTelegramViewResolver;
import org.klozevitz.updateProcessor.filters.AbstractTelegramView;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.ArrayList;
import java.util.List;

@Log4j
@TelegramView(name = TraineeView.TEST_QUESTION_VIEW, role = Role.TRAINEE)
@RequiredArgsConstructor
public class TraineeTestQuestionView extends AbstractTelegramView {
    private final TraineeService traineeService;
    private final TraineeTelegramViewResolver telegramViewResolver;

    @Override
    public ArrayList<Object> processUpdate(Update update) {
        if (!update.hasPollAnswer()) {
            return null;
        }

        var answerIndex = update.getPollAnswer().getOptionIds().get(0);
        var telegramUserId = telegramUserId(update);
        var currentTrainee = traineeService.findByTelegramUserId(telegramUserId);
        var currentTest = traineeService.getTraineeCurrentTest(currentTrainee);

        if (currentTest.isTestOver()) {
            processAnswer(answerIndex, currentTrainee, currentTest);

            return telegramViewResolver.testView(update, currentTest);
        } else {
            processAnswer(answerIndex, currentTrainee, currentTest);
            var rate = rate(currentTest.getAnswers());
            var answer = testResultView(update, rate);

            return answerAsList(answer);
        }

    }

    private void processAnswer(Integer answerIndex, Trainee currentTrainee, CurrentTest currentTest) {
        var isAnswerCorrect = currentTest.isRightAnswer(answerIndex);
        currentTest.getAnswers().add(isAnswerCorrect);
        currentTest.increaseCurrentQuestionNumber();
        traineeService.saveCurrentTest(currentTrainee, currentTest);
    }

    private SendMessage testResultView(Update update, String rate) {
        var telegramUserId = telegramUserId(update);
        traineeService.setCurrentView(telegramUserId, TraineeView.TEST_RESULT_VIEW);

        return telegramViewResolver.testResultView(update, rate);
    }

    private String rate(List<Boolean> results) {
        var correctAnswersAmount = results
                .stream()
                .filter(r -> r)
                .count();

        return "" + results.size() + "_" + correctAnswersAmount;
    }
}
