# Backend Foundation — Task WebSocket notifications

This Spring Boot project keeps its existing REST CRUD endpoints and adds real-time task-change notifications over STOMP/WebSocket.

## Run locally

Java 17+ (use Java 17 or 21), Maven Wrapper, and an internet connection to download dependencies on the first run.

Windows:
```powershell
.\mvnw.cmd spring-boot:run
```

macOS/Linux:
```bash
bash mvnw spring-boot:run
```

The application uses its existing in-memory H2 database.

## Test the WebSocket feature

1. Open http://localhost:8080/ws-test.html in two browser tabs.
2. Wait for both pages to display **Connected**. Keep the pages open.
3. In Postman, send `POST http://localhost:8080/task/createTask` with Content-Type `application/json` and this body:

```json
{
  "taskName": "WebSocket demo",
  "taskDescription": "Test real-time task notifications",
  "taskPriority": "HIGH",
  "taskStatus": "TODO"
}
```

4. Both tabs should receive `{"taskId":1,"eventType":"CREATED"}` (your actual ID may differ). Read `data.taskRid` from the API response.
5. Send `PUT http://localhost:8080/task/updateTaskById/{id}`, using your actual ID and the same JSON with `taskStatus` changed to `IN_PROGRESS`. Both tabs should receive an `UPDATED` event.
6. Send `DELETE http://localhost:8080/task/deleteTaskById/{id}`. Both tabs should receive a `DELETED` event.
7. Try an invalid API request (e.g. missing taskName). No change notification should be published.

The test page loads STOMP.js from a pinned CDN URL and needs internet access. Your browser's Network > WS panel shows the WebSocket connection and STOMP frames. The page reconnects automatically but does not replay messages missed while disconnected.

## How it works

- `WebSocketConfig` exposes native WebSocket at `/ws` and enables Spring's simple broker for `/topic`. The test page connects from the same origin.
- Clients subscribe to `/topic/tasks`. Client STOMP SEND messages are rejected; use REST to modify tasks.
- `TaskServiceImpl` publishes a small `TaskEvent` in the database transaction. The WebSocket listener only runs after a successful commit.
- `TaskNotificationService` uses `SimpMessagingTemplate` to broadcast the event. Only the task identifier and event type are sent; fetch current data via REST.
- `TaskMapper` maps the entity's `taskId` to the existing response field `taskRid`, making it possible to retrieve or update the same task.

## Automated tests

```bash
bash mvnw test
```

On Windows use `.\mvnw.cmd test`. The integration test opens two real STOMP clients, exercises create/update/delete REST endpoints, and checks that a rolled-back change emits no event.

## Limitations

This is a local-learning implementation, not production-ready. The REST API and subscriptions are unauthenticated. All connected subscribers can see task IDs and event types. Do not expose it publicly without authentication and authorization. The simple broker is in-memory, does not retain messages, and does not provide durable delivery across multiple server instances. A client must resynchronize from REST after disconnecting. For production, add TLS, access controls, observability and durable event delivery if required.
