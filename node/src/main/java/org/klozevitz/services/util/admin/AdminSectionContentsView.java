package org.klozevitz.services.util.admin;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j;
import org.klozevitz.annotations.TelegramView;
import org.klozevitz.entity.user.util.constants.AdminView;
import org.klozevitz.entity.user.util.Role;
import org.klozevitz.service.AdminService;
import org.klozevitz.service.TestQuestionService;
import org.klozevitz.telegram_views.AdminTelegramViewResolver;
import org.klozevitz.updateProcessor.filters.AbstractTelegramView;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.ArrayList;

@Log4j
@TelegramView(name = AdminView.SECTION_CONTENTS_VIEW, role = Role.ADMIN)
@RequiredArgsConstructor
public class AdminSectionContentsView extends AbstractTelegramView {
    private final AdminService adminService;
    private final TestQuestionService testQuestionService;
    private final AdminTelegramViewResolver telegramViewResolver;

    @Override
    public ArrayList<Object> processUpdate(Update update) {
        if (!update.hasCallbackQuery()) {
            return null;
        }

        SendMessage answer = null;

        var command = command(update);

        if (command.matches("^(\\d{1,4})_(\\d{1,4})$")) {
            answer = sectionPartManagementView(update);
//            return answerAsList(answer);
        } else if (command.equals("/start")) {
            answer = welcomeView(update);
//            return answerAsList(answer);
        }

        return answer == null ? null : answerAsList(answer);
    }

    private SendMessage sectionPartManagementView(Update update) {
        var command = command(update);
        var telegramUserId = telegramUserId(update);
        var sectionNumber = Integer.parseInt(command.split("_")[0]);
        var offset = Integer.parseInt(command.split("_")[1]);
        var testQuestions = testQuestionService.findTestQuestionsBySectionNumberAndOffset(sectionNumber, offset);

        adminService.setCurrentView(telegramUserId, AdminView.SECTION_PART_MANAGEMENT_VIEW);

        return telegramViewResolver.sectionPartManagementView(update, testQuestions, sectionNumber);
    }

    private SendMessage welcomeView(Update update) {
        var telegramUserId = telegramUserId(update);

        adminService.setCurrentView(telegramUserId, AdminView.WELCOME_VIEW);

        return telegramViewResolver.welcomeView(update);
    }
}
