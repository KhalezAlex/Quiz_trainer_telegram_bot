package org.klozevitz;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.Optional;

public class MessageUtil {
    public SendMessage addServiceMessage(SendMessage answer, String error) {
        var message = String.format("%s\n\n%s", error, answer.getText());
        answer.enableHtml(true);
        answer.setText(message);
        return answer;
    }

    public SendMessage blankAnswer(Update update) {
        var chatId = chatId(update);
        return blankAnswer(chatId);
    }

    public SendMessage blankAnswer(long chatId) {
        var answer = new SendMessage();
        answer.setChatId(chatId);
        return answer;
    }

    private long chatId(Update update) {
        return Optional.ofNullable(update)
                .map(u ->
                        u.hasMessage() ? u.getMessage().getFrom().getId() :
                                u.hasCallbackQuery() ? u.getCallbackQuery().getFrom().getId() :
                                        u.hasPollAnswer() ? u.getPollAnswer().getUser().getId() :
                                                null
                )
                .orElseThrow(() -> new IllegalArgumentException("Update пустой"));
    }
}
