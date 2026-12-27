package com.demo.task;

import com.demo.task.dto.TaskRequestDTO;
import com.demo.task.enums.Priority;
import com.demo.task.enums.Status;
import com.demo.task.enums.TaskEventType;
import com.demo.task.event.TaskEvent;
import com.demo.task.repository.TaskRepo;
import com.demo.task.service.TaskNotificationService;
import com.demo.task.service.TaskService;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.simp.broker.SimpleBrokerMessageHandler;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.lang.reflect.Type;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TaskWebSocketIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private SimpleBrokerMessageHandler broker;

    @Autowired
    private TransactionTemplate transactions;

    @Autowired
    private TaskService taskService;

    @Autowired
    private TaskRepo taskRepo;

    @Test
    void committedCrudChangesReachBothSubscribersButRollbackDoesNot() throws Exception {
        WebSocketStompClient client = new WebSocketStompClient(new StandardWebSocketClient());
        client.setMessageConverter(new MappingJackson2MessageConverter());
        BlockingQueue<TaskEvent> firstEvents = new LinkedBlockingQueue<>();
        BlockingQueue<TaskEvent> secondEvents = new LinkedBlockingQueue<>();
        StompSession first = null;
        StompSession second = null;

        try {
            first = connect(client);
            second = connect(client);
            subscribe(first, firstEvents);
            subscribe(second, secondEvents);
            awaitSubscriptions();

            String name = "WebSocket test " + UUID.randomUUID();
            TaskRequestDTO request = TaskRequestDTO.builder()
                    .taskName(name)
                    .taskPriority(Priority.HIGH)
                    .taskStatus(Status.TODO)
                    .taskDescription("Integration test")
                    .build();

            ResponseEntity<JsonNode> created = rest.postForEntity(
                    "/task/createTask", request, JsonNode.class);
            assertEquals(HttpStatus.CREATED, created.getStatusCode());
            assertNotNull(created.getBody());
            JsonNode idNode = created.getBody().path("data").path("taskRid");
            assertTrue(idNode.isIntegralNumber(), "REST result must contain the task ID");
            long id = idNode.asLong();

            assertEvent(firstEvents, id, TaskEventType.CREATED);
            assertEvent(secondEvents, id, TaskEventType.CREATED);

            transactions.executeWithoutResult(transaction -> {
                request.setTaskStatus(Status.IN_PROGRESS);
                taskService.updateTaskById(id, request);
                transaction.setRollbackOnly();
            });
            assertEquals(Status.TODO, taskRepo.findById(id).orElseThrow().getTaskStatus());
            assertNull(firstEvents.poll(500, TimeUnit.MILLISECONDS));
            assertNull(secondEvents.poll(500, TimeUnit.MILLISECONDS));

            ResponseEntity<JsonNode> updated = rest.exchange(
                    "/task/updateTaskById/" + id, HttpMethod.PUT,
                    new HttpEntity<>(request), JsonNode.class);
            assertEquals(HttpStatus.OK, updated.getStatusCode());
            assertEvent(firstEvents, id, TaskEventType.UPDATED);
            assertEvent(secondEvents, id, TaskEventType.UPDATED);

            ResponseEntity<JsonNode> deleted = rest.exchange(
                    "/task/deleteTaskById/" + id, HttpMethod.DELETE,
                    HttpEntity.EMPTY, JsonNode.class);
            assertEquals(HttpStatus.OK, deleted.getStatusCode());
            assertEvent(firstEvents, id, TaskEventType.DELETED);
            assertEvent(secondEvents, id, TaskEventType.DELETED);
            assertFalse(taskRepo.existsById(id));
        } finally {
            if (first != null && first.isConnected()) {
                first.disconnect();
            }
            if (second != null && second.isConnected()) {
                second.disconnect();
            }
            client.stop();
        }
    }

    private StompSession connect(WebSocketStompClient client) throws Exception {
        return client.connectAsync("ws://localhost:" + port + "/ws",
                new StompSessionHandlerAdapter() {})
                .get(10, TimeUnit.SECONDS);
    }

    private void subscribe(StompSession session, BlockingQueue<TaskEvent> events) {
        session.subscribe(TaskNotificationService.TASK_TOPIC, new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return TaskEvent.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                events.add((TaskEvent) payload);
            }
        });
    }

    private void awaitSubscriptions() throws InterruptedException {
        // Check the broker's actual subscription registry, rather than sleeping
        // for a fixed amount of time and racing the asynchronous SUBSCRIBE frames.
        SimpMessageHeaderAccessor headers = SimpMessageHeaderAccessor.create(SimpMessageType.MESSAGE);
        headers.setDestination(TaskNotificationService.TASK_TOPIC);
        var probe = MessageBuilder.createMessage(new byte[0], headers.getMessageHeaders());
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (System.nanoTime() < deadline) {
            if (broker.getSubscriptionRegistry().findSubscriptions(probe).size() >= 2) {
                return;
            }
            Thread.sleep(25);
        }
        fail("Both WebSocket clients must be registered before publishing events");
    }

    private void assertEvent(BlockingQueue<TaskEvent> events, long id, TaskEventType type)
            throws InterruptedException {
        assertEquals(new TaskEvent(id, type), events.poll(10, TimeUnit.SECONDS));
    }
}
