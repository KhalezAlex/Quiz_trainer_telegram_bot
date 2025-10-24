package org.klozevitz.services.util.trainee;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j;
import org.klozevitz.annotations.TelegramView;
import org.klozevitz.entity.buisiness_entities.TestQuestion;
import org.klozevitz.entity.buisiness_entities.util.TestQuestionDTO;
import org.klozevitz.entity.user.util.CurrentTest;
import org.klozevitz.entity.user.util.Role;
import org.klozevitz.entity.user.util.constants.TraineeView;
import org.klozevitz.service.TestQuestionService;
import org.klozevitz.service.TraineeService;
import org.klozevitz.telegram_views.TraineeTelegramViewResolver;
import org.klozevitz.updateProcessor.filters.AbstractTelegramView;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Log4j
@TelegramView(name = TraineeView.TEST_QUESTIONS_CHOICE_VIEW, role = Role.TRAINEE)
@RequiredArgsConstructor
public class TraineeTestQuestionsChoiceView extends AbstractTelegramView {
    private final TraineeService traineeService;
    private final TestQuestionService testQuestionService;
    private final TraineeTelegramViewResolver telegramViewResolver;

    @Override
    public ArrayList<Object> processUpdate(Update update) {
        if (!update.hasCallbackQuery()) {
            return null;
        }

        var command = command(update);
        ArrayList<Object> answer = null;

        if (command.matches("^(1000|[1-9]\\d{0,2}|0)$")) {
            answer = startTest(update, false);
        }

        if (command.matches("^(\\d{1,4})_(\\d{1,4})$")) {
            answer = startTest(update, true);
        }

        return answer;
    }

    private ArrayList<Object> startTest(Update update, boolean isPart) {
        var command = command(update);
        var currentTest = generateTest(command, isPart);
        var telegramUserId = telegramUserId(update);
        var currentTrainee = traineeService.findByTelegramUserId(telegramUserId);

        currentTrainee.setCurrentView(TraineeView.TEST_QUESTION_VIEW);
        traineeService.saveCurrentTest(currentTrainee, currentTest);

        return telegramViewResolver.testView(update, currentTest);
    }

    private CurrentTest generateTest(String command, boolean isPart) {
        List<TestQuestion> testQuestions;
        int sectionNumber;
        int startQuestionNumber;
        int finishQuestionNumber;

        if (isPart) {
            sectionNumber = Integer.parseInt(command.split("_")[0]);
            var offset = Integer.parseInt(command.split("_")[1]);
            testQuestions = testQuestionService.findTestQuestionsBySectionNumberAndOffset(sectionNumber, offset);
        } else {
            sectionNumber = Integer.parseInt(command);
            testQuestions = testQuestionService.findTestQuestionsBySectionNumber(sectionNumber);
        }

        startQuestionNumber = testQuestions.get(0).getNumber();
        finishQuestionNumber = testQuestions.get(testQuestions.size() - 1).getNumber();

        return CurrentTest.builder()
                .section(sectionNumber)
                .startQuestionNumber(startQuestionNumber)
                .finishQuestionNumber(finishQuestionNumber)
                .currentQuestionNumber(0)
                .testQuestions(
                        testQuestions.stream()
                                .map(TestQuestionDTO::new)
                                .collect(Collectors.toList())
                )
                .answers(new ArrayList<>())
                .build();
    }
}
