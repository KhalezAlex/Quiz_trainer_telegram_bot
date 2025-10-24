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
@TelegramView(name = AdminView.QUESTION_UPDATE_VIEW, role = Role.ADMIN)
@RequiredArgsConstructor
public class AdminQuestionUpdateView extends AbstractTelegramView {
    private final AdminService adminService;
    private final AdminTelegramViewResolver telegramViewResolver;


    @Override
    public ArrayList<Object> processUpdate(Update update) {
        if (!update.hasCallbackQuery() || !update.getCallbackQuery().getData().startsWith("/")) {
            return null;
        }

        SendMessage answer;
        var command = command(update);

        if (command.startsWith("/image")) {
            answer = questionImageUpdateView(update);

            return answerAsList(answer);
        }

        return null;
    }

    private SendMessage questionImageUpdateView(Update update) {
        var telegramUserId = telegramUserId(update);
        adminService.setCurrentView(telegramUserId, AdminView.QUESTION_IMAGE_UPDATE_VIEW);
        return telegramViewResolver.questionImageUpdateView(update);
    }
}
