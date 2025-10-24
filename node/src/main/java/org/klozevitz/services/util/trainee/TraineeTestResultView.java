package org.klozevitz.services.util.trainee;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j;
import org.klozevitz.annotations.TelegramView;
import org.klozevitz.entity.user.util.Role;
import org.klozevitz.entity.user.util.constants.TraineeView;
import org.klozevitz.service.TraineeService;
import org.klozevitz.telegram_views.TraineeTelegramViewResolver;
import org.klozevitz.updateProcessor.filters.AbstractTelegramView;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.ArrayList;

@Log4j
@TelegramView(name = TraineeView.TEST_RESULT_VIEW, role = Role.TRAINEE)
@RequiredArgsConstructor
public class TraineeTestResultView extends AbstractTelegramView {
    private final TraineeService traineeService;
    private final TraineeTelegramViewResolver telegramViewResolver;


    @Override
    public ArrayList<Object> processUpdate(Update update) {

        return null;
    }
}
