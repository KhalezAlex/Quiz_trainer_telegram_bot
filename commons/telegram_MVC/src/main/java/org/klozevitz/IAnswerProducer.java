package org.klozevitz;

import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;

public interface IAnswerProducer {
    void produceAnswer(Object botApiMethod);
    void produceBuggedMessage(DeleteMessage deleteMessage);
}
