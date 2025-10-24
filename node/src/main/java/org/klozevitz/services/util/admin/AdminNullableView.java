package org.klozevitz.services.util.admin;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j;
import org.klozevitz.annotations.TelegramView;
import org.klozevitz.entity.user.util.constants.AdminView;
import org.klozevitz.entity.user.util.Role;
import org.klozevitz.service.AdminService;
import org.klozevitz.telegram_views.AdminTelegramViewResolver;
import org.klozevitz.updateProcessor.filters.AbstractTelegramView;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.ArrayList;

@Log4j
@TelegramView(name = AdminView.NULLABLE_VIEW, role = Role.ADMIN)
@RequiredArgsConstructor
public class AdminNullableView extends AbstractTelegramView {
    private final AdminService adminService;
    private final AdminTelegramViewResolver telegramViewResolver;

    @Override
    public ArrayList<Object> processUpdate(Update update) {
        var command = command(update);
        if (command.equals("/start")) {
            return answerAsList(welcomeView(update));
        }
        return null;
    }

    private SendMessage welcomeView(Update update) {
        var telegramUserId = telegramUserId(update);
        adminService.setCurrentView(telegramUserId, AdminView.WELCOME_VIEW);

        return telegramViewResolver.welcomeView(update);
    }
}
