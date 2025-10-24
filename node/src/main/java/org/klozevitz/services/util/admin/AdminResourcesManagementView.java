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
@TelegramView(name = AdminView.RESOURCES_MANAGEMENT_VIEW, role = Role.ADMIN)
@RequiredArgsConstructor
public class AdminResourcesManagementView extends AbstractTelegramView {
    private final AdminService adminService;
    private final SectionService sectionService;
    private final TestQuestionService testQuestionService;
    private final AdminTelegramViewResolver telegramViewResolver;

    @Override
    public ArrayList<Object> processUpdate(Update update) {
        if (!update.hasCallbackQuery()) {
            return null;
        }

        var command = command(update);
        SendMessage answer = null;

        if (command.equals("/add_resource")) {
            answer = resourceRequestView(update);
        }

        if (command.startsWith("/section_")) {
            answer = sectionContentsView(update);
        }
        
        if (command.equals("/start")) {
            answer = welcomeView(update);
        }

        return answerAsList(answer);
    }

    private SendMessage welcomeView(Update update) {
        var telegramUserId = telegramUserId(update);
        adminService.setCurrentView(telegramUserId, AdminView.WELCOME_VIEW);
        return telegramViewResolver.welcomeView(update);
    }

    private SendMessage resourceRequestView(Update update) {
        var telegramUserId = telegramUserId(update);
        adminService.setCurrentView(telegramUserId, AdminView.RESOURCE_REQUEST_VIEW);
        return telegramViewResolver.resourceRequestView(update);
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
}
