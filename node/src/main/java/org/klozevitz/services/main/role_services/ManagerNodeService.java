package org.klozevitz.services.main.role_services;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j;
import org.klozevitz.IAnswerProducer;
import org.klozevitz.annotations.ViewDispatcher;
import org.klozevitz.entity.user.util.Role;
import org.klozevitz.INode;
import org.klozevitz.service.AdminService;
import org.klozevitz.telegram_views.AdminTelegramViewResolver;
import org.klozevitz.updateProcessor.filters.AbstractViewDispatcher;
import org.telegram.telegrambots.meta.api.objects.Update;

@Log4j
@ViewDispatcher(role = Role.MANAGER)
public class ManagerNodeService extends AbstractViewDispatcher implements INode {

    public ManagerNodeService(IAnswerProducer answerProducer) {
        super(answerProducer);
    }

    @Override
    public void processUpdate(Update update) {

    }
}
