package org.klozevitz.components.io.answerConsumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.klozevitz.components.UpdateController;
import org.klozevitz.util.PhotoMessageDTO;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.polls.SendPoll;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.InputFile;

import java.io.ByteArrayInputStream;
import java.util.Base64;

import static org.klozevitz.RabbitQueue.ANSWER_QUEUE;

@Service
@RequiredArgsConstructor
public class AnswerConsumer implements IAnswerConsumer {
    private final ObjectMapper objectMapper;
    private final UpdateController updateController;

    @Override
    @RabbitListener(queues = ANSWER_QUEUE)
    public void consumeAnswer(Message amqpMessage) {
        String typeHeader = amqpMessage
                .getMessageProperties()
                .getHeader("__TypeId__");
        byte[] body = amqpMessage.getBody();

        try {
            Object telegramMessage;

            if ("org.telegram.telegrambots.meta.api.methods.send.SendMessage".equals(typeHeader)) {
                telegramMessage = objectMapper.readValue(body, SendMessage.class);
            } else if ("org.klozevitz.util.PhotoMessageDTO".equals(typeHeader)) {
                PhotoMessageDTO dto = objectMapper.readValue(body, PhotoMessageDTO.class);
                telegramMessage = dto.sendPhoto();
            } else if ("org.telegram.telegrambots.meta.api.methods.polls.SendPoll".equals(typeHeader)) {
                telegramMessage = objectMapper.readValue(body, SendPoll.class);
            } else {
                throw new IllegalArgumentException("Unknown message type: " + typeHeader);
            }

            updateController.setView(telegramMessage);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
}
