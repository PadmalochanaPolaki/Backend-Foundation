package com.demo.task.service;

import com.demo.task.event.TaskEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
public class TaskNotificationService {

    private static final Logger log = LoggerFactory.getLogger(TaskNotificationService.class);
    public static final String TASK_TOPIC = "/topic/tasks";

    private final SimpMessagingTemplate messagingTemplate;

    public TaskNotificationService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    // A rolled-back database change must not produce a notification.
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void notifyTaskChange(TaskEvent event) {
        try {
            messagingTemplate.convertAndSend(TASK_TOPIC, event);
        } catch (MessagingException ex) {
            // The database has already committed. Delivery is best-effort.
            log.warn("Could not deliver task event {} for task {}", event.eventType(), event.taskId(), ex);
        }
    }
}
