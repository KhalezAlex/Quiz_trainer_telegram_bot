package org.klozevitz;

public class RabbitQueue {
    private RabbitQueue() {
    }

    public static final String GATEWAY_QUEUE = "gateway_queue";
    public static final String ADMIN_UPDATE_QUEUE = "admin_update_queue";
    public static final String MANAGER_UPDATE_QUEUE = "manager_update_queue";
    public static final String TRAINEE_UPDATE_QUEUE = "trainee_update_queue";

    public static final String ANSWER_QUEUE = "answer_message_queue";
    public static final String DELETION_QUEUE = "deletion_queue";

}
