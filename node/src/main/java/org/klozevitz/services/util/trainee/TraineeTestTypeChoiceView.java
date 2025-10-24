package org.klozevitz.services.util.trainee;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j;
import org.klozevitz.annotations.TelegramView;
import org.klozevitz.entity.buisiness_entities.Section;
import org.klozevitz.entity.user.util.Role;
import org.klozevitz.entity.user.util.constants.TraineeView;
import org.klozevitz.service.SectionService;
import org.klozevitz.service.TraineeService;
import org.klozevitz.telegram_views.TraineeTelegramViewResolver;
import org.klozevitz.updateProcessor.filters.AbstractTelegramView;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.ArrayList;
import java.util.Map;
import java.util.stream.Collectors;

@Log4j
@TelegramView(name = TraineeView.TEST_TYPE_CHOICE_VIEW, role = Role.TRAINEE)
@RequiredArgsConstructor
public class TraineeTestTypeChoiceView extends AbstractTelegramView {
    private final TraineeService traineeService;
    private final SectionService sectionService;
    private final TraineeTelegramViewResolver telegramViewResolver;

    @Override
    public ArrayList<Object> processUpdate(Update update) {
        if (!update.hasCallbackQuery() || !update.getCallbackQuery().getData().startsWith("/")) {
            return null;
        }

        SendMessage answer;
        var command = command(update);

        if (command.equals("/test_section_choice_view")) {
            answer = testSectionChoiceView(update);
            return answerAsList(answer);
        }

        if (command.equals("/start")) {
            answer = welcomeView(update);
            return answerAsList(answer);
        }

        return null;
    }

    private SendMessage welcomeView(Update update) {
        var telegramUserId = telegramUserId(update);
        traineeService.setCurrentView(telegramUserId, TraineeView.WELCOME_VIEW);
        return telegramViewResolver.welcomeView(update);
    }

    private SendMessage testSectionChoiceView(Update update) {
        var telegramUserId = telegramUserId(update);
        var sections = sectionService.all();
        Map<Integer, String> sectionsDTO = sections
                .stream()
                .collect(Collectors
                        .toMap(Section::getNumber, Section::getName)
                );

        traineeService.setCurrentView(telegramUserId, TraineeView.TEST_SECTION_CHOICE_VIEW);

        return telegramViewResolver.testSectionChoiceView(update, sectionsDTO);
    }
}
