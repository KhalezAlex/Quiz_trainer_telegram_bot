package org.klozevitz.services.main.role_services;

import lombok.extern.log4j.Log4j;
import org.klozevitz.IAnswerProducer;
import org.klozevitz.INode;
import org.klozevitz.annotations.ViewDispatcher;
import org.klozevitz.entity.user.util.constants.AdminView;
import org.klozevitz.entity.user.util.Role;
import org.klozevitz.service.AdminService;
import org.klozevitz.telegram_views.AdminTelegramViewResolver;
import org.klozevitz.updateProcessor.filters.AbstractViewDispatcher;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.ArrayList;

@Log4j
@ViewDispatcher(role = Role.ADMIN)
public class AdminNodeService extends AbstractViewDispatcher implements INode {
    private final AdminService adminService;
    private final AdminTelegramViewResolver telegramView;

    public AdminNodeService(AdminService adminService, AdminTelegramViewResolver telegramView, IAnswerProducer answerProducer) {
        super(answerProducer);

        this.adminService = adminService;
        this.telegramView = telegramView;
    }

    @Override
    public void processUpdate(Update update) {
        ArrayList<Object> answer = null;
        var telegramUserId = telegramUserId(update);
        var optionalCurrentAdmin = adminService.findByTelegramUserId(telegramUserId);

        if (optionalCurrentAdmin.isEmpty()) {
            return;
        }

        var currentAdmin = optionalCurrentAdmin.get();
        var viewName = currentAdmin.getCurrentView();
        var view = telegramViewByName(viewName);

        try {
            if (update.hasMessage() && update.getMessage().hasText()) {
                var message = update.getMessage().getText();
                if (message.equals("/start")) {
                    answer = welcomeView(update);
                }
            } else {
                answer = view.processUpdate(update);
            }

            if (answer != null) {
                sendAnswer(answer);
            } else {
                sendBuggedMessage(update, telegramUserId);
            }
        } catch (Exception e) {
            log.debug("*******************");
            log.error(e);
            log.info(this);
            log.debug("*******************");
        }
    }


    private ArrayList<Object> welcomeView(Update update) {
        var telegramUserId = telegramUserId(update);
        adminService.setCurrentView(telegramUserId, AdminView.WELCOME_VIEW);

        return new ArrayList<>() {{
            add(telegramView.welcomeView(update));
            add(SendMessage.builder()
                    .text("")
                    .chatId(telegramUserId)
                    .build());
        }};
    }
}
