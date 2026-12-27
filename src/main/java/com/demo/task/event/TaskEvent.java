package com.demo.task.event;

import com.demo.task.enums.TaskEventType;

// A small notification: clients fetch the latest task data from REST.
public record TaskEvent(Long taskId, TaskEventType eventType) {
}
