package org.klozevitz.updateProcessor.filters;

import lombok.RequiredArgsConstructor;
import org.klozevitz.IAnswerProducer;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RequiredArgsConstructor

public abstract class AbstractViewDispatcher {
    private final Map<String, AbstractTelegramView> dispatcher;
    protected final IAnswerProducer answerProducer;

    public AbstractViewDispatcher(IAnswerProducer answerProducer) {
        this.dispatcher = new HashMap<>();
        this.answerProducer = answerProducer;
    }

    protected AbstractTelegramView telegramViewByName(String view) {
        return dispatcher.get(view);
    }

    protected long telegramUserId(Update update) {
        return Optional.ofNullable(update)
                .map(u ->
                        u.hasMessage() ? u.getMessage().getFrom().getId() :
                                u.hasCallbackQuery() ? u.getCallbackQuery().getFrom().getId() :
                                        u.hasPollAnswer() ? u.getPollAnswer().getUser().getId() :
                                                null
                )
                .orElseThrow(() -> new IllegalArgumentException("Update пустой"));
    }

    public void registerView(String name, AbstractTelegramView view) {
        dispatcher.put(name, view);
    }

    protected DeleteMessage deleteMessage(long telegramUserId, Integer messageId) {
        return DeleteMessage.builder()
                .messageId(messageId)
                .chatId(telegramUserId)
                .build();
    }

    protected void sendBuggedMessage(Update update, long telegramUserId) {
        var messageId = messageId(update);
        assert messageId != -1;
        var deleteMessage = deleteMessage(telegramUserId, messageId);
        answerProducer.produceBuggedMessage(deleteMessage);
    }

    protected void sendAnswer(ArrayList<Object> answer) {
        for (Object botApiMethod : answer) {
            answerProducer.produceAnswer(botApiMethod);
        }
    }

    protected Integer messageId(Update update) {
        return update.hasMessage()
                ? update.getMessage().getMessageId()
                : update.hasCallbackQuery()
                ? update.getCallbackQuery().getMessage().getMessageId()
                : -1;
    }
}
