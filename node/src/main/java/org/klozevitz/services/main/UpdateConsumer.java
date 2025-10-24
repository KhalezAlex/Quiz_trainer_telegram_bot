package org.klozevitz.services.main;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j;
import org.klozevitz.RabbitQueue;
import org.klozevitz.INode;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.telegram.telegrambots.meta.api.objects.Update;

@Log4j
//@Service
@RequiredArgsConstructor
public class UpdateConsumer {
    private final INode adminNodeService;
    private final INode managerNodeService;
    private final INode traineeNodeService;

    @RabbitListener(queues = RabbitQueue.ADMIN_UPDATE_QUEUE)
    public void consumeAdminUpdate(Update update) {
        adminNodeService.processUpdate(update);
    }

    @RabbitListener(queues = RabbitQueue.MANAGER_UPDATE_QUEUE)
    public void consumeManagerQueue(Update update) {
        managerNodeService.processUpdate(update);
    }

    @RabbitListener(queues = RabbitQueue.TRAINEE_UPDATE_QUEUE)
    public void consumeTraineeUpdate(Update update) {
        traineeNodeService.processUpdate(update);
    }
}
