package org.klozevitz.services.util.admin;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j;
import org.klozevitz.annotations.TelegramView;
import org.klozevitz.entity.buisiness_entities.Section;
import org.klozevitz.entity.user.util.constants.AdminView;
import org.klozevitz.entity.user.util.Role;
import org.klozevitz.service.AdminService;
import org.klozevitz.service.SectionService;
import org.klozevitz.telegram_views.AdminTelegramViewResolver;
import org.klozevitz.updateProcessor.filters.AbstractTelegramView;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.ArrayList;
import java.util.List;

@Log4j
@TelegramView(name = AdminView.WELCOME_VIEW, role = Role.ADMIN)
@RequiredArgsConstructor
public class AdminWelcomeView extends AbstractTelegramView {
    private final AdminService adminService;
    private final SectionService sectionService;
    private final AdminTelegramViewResolver telegramViewResolver;

    @Override
    public ArrayList<Object> processUpdate(Update update) {
        if (!isCorrectCommand(update)) {
            return null;
        }

        var command = command(update);

        if (command.equals("/resources_management")) {
            return resourcesManagementView(update);
        }
        return null;
    }

    private ArrayList<Object> resourcesManagementView(Update update) {
        var telegramUserId = telegramUserId(update);

        adminService.setCurrentView(telegramUserId, AdminView.RESOURCES_MANAGEMENT_VIEW);
        List<Section> sections = sectionService.all();

        var answer = telegramViewResolver.resourcesManagementView(update, sections);

        return answerAsList(answer);
    }


    private boolean isCorrectCommand(Update update) {
        if (!update.hasCallbackQuery()) {
            return false;
        }
        var command = command(update);
        return command.equals("/managers_management") || command.equals("/resources_management");
    }
}
