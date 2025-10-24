package org.klozevitz.components.io.answerConsumer;

import org.springframework.amqp.core.Message;

public interface IAnswerConsumer {
    void consumeAnswer(Message answer);
}
