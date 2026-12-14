package com.project.task.service;

import com.project.task.dto.ResponseDto;
import com.project.task.dto.TaskRequestDto;
import com.project.task.dto.TaskResponseDto;
import com.project.task.entity.Task;
import org.jspecify.annotations.Nullable;

import java.util.List;

public interface TaskService {
    ResponseDto<TaskResponseDto> createTask(TaskRequestDto taskRequestDto);
    List<TaskResponseDto> getAllTasks();
    ResponseDto<TaskResponseDto> updateTask(String taskId, TaskRequestDto taskRequestDto);
    String deleteTaskById(String taskId);
    ResponseDto<TaskResponseDto> getTaskById(String taskId);
}
