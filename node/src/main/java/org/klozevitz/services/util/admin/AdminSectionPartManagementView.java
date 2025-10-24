package org.klozevitz.services.util.admin;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j;
import org.klozevitz.annotations.TelegramView;
import org.klozevitz.entity.user.util.constants.AdminView;
import org.klozevitz.entity.user.util.Role;
import org.klozevitz.service.AdminService;
import org.klozevitz.service.SectionService;
import org.klozevitz.service.TestQuestionService;
import org.klozevitz.telegram_views.AdminTelegramViewResolver;
import org.klozevitz.updateProcessor.filters.AbstractTelegramView;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.ArrayList;

@Log4j
@TelegramView(name = AdminView.SECTION_PART_MANAGEMENT_VIEW, role = Role.ADMIN)
@RequiredArgsConstructor
public class AdminSectionPartManagementView extends AbstractTelegramView {
    private final AdminService adminService;
    private final TestQuestionService testQuestionService;
    private final SectionService sectionService;
    private final AdminTelegramViewResolver telegramViewResolver;

    @Override
    public ArrayList<Object> processUpdate(Update update) {
        if (!update.hasCallbackQuery()) {
            return null;
        }

        SendMessage answer;
        var command = command(update);

        if (command.startsWith("/question_")) {
            answer = questionUpdateView(update);
            return answerAsList(answer);
        }

        if (command.startsWith("/section")) {
            answer = sectionContentsView(update);
            return answerAsList(answer);
        }

        if (command.equals("/start")) {
            answer = welcomeView(update);
            return answerAsList(answer);
        }

        return null;
    }

    private SendMessage questionUpdateView(Update update) {
        var telegramUserId = telegramUserId(update);
        var command = command(update);
        var id = Long.parseLong(command.replace("/question_", ""));
        var testQuestion = testQuestionService.findById(id).get();

        adminService.setCurrentView(telegramUserId, AdminView.QUESTION_UPDATE_VIEW);

        return telegramViewResolver.questionUpdateView(update, testQuestion);
    }

    private SendMessage sectionContentsView(Update update) {
        var telegramUserId = telegramUserId(update);
        var command = command(update);
        var sectionNumber = Integer.parseInt(command.replace("/section_", ""));
        var sectionName = sectionService.findNameBySectionNumber(sectionNumber);
        var testQuestionsAmount = testQuestionService.questionsAmountBySectionNumber(sectionNumber);

        adminService.setCurrentView(telegramUserId, AdminView.SECTION_CONTENTS_VIEW);

        return telegramViewResolver.sectionContentsView(update, testQuestionsAmount, sectionName);
    }

    private SendMessage welcomeView(Update update) {
        var telegramUserId = telegramUserId(update);
        adminService.setCurrentView(telegramUserId, AdminView.WELCOME_VIEW);

        return telegramViewResolver.welcomeView(update);
    }
}
