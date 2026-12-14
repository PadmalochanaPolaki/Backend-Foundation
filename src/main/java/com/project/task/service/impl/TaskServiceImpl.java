package com.project.task.service.impl;

import com.project.task.dto.ResponseDto;
import com.project.task.dto.TaskRequestDto;
import com.project.task.dto.TaskResponseDto;
import com.project.task.entity.Task;
import com.project.task.mapper.TaskMapper;
import com.project.task.repositoy.TaskRepository;
import com.project.task.service.TaskService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    public TaskServiceImpl(TaskRepository taskRepository,TaskMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
    }

    @Override
    public ResponseDto<TaskResponseDto> createTask(
            TaskRequestDto taskRequestDto) {

        Task task = taskMapper.toEntity(taskRequestDto);
        Task savedTask = taskRepository.save(task);

        return ResponseDto.success("Task created successfully", taskMapper.toDTO(savedTask));
    }

    @Override
    public List<TaskResponseDto> getAllTasks() {
        return taskMapper.toDTOList(taskRepository.findAll());
    }

    @Override
    public ResponseDto<TaskResponseDto> getTaskById(String taskId) {
        return ResponseDto.success("Task Fetched successfully", taskMapper.toDTO(taskRepository.findById(taskId).orElseThrow(() -> new RuntimeException("No Task Found"))));
    }

    @Override
    public ResponseDto<TaskResponseDto> updateTask(String taskId, TaskRequestDto taskRequestDto) {
        Task existingTask = taskRepository.findById(taskId).orElseThrow(() -> new RuntimeException("No Task Found"));
        taskMapper.updateEntity(taskRequestDto, existingTask);

        Task savedTask = taskRepository.saveAndFlush(existingTask);
        return ResponseDto.success("Task Fetched successfully", taskMapper.toDTO(savedTask));
    }

    @Override
    public String deleteTaskById(String taskId) {
        if (!taskRepository.existsById(taskId)) {
            throw new RuntimeException(taskId + " Not Found!");
        }

        String taskName = taskRepository.findById(taskId).map(Task::getTaskName).orElse("No task found");
        taskRepository.deleteById(taskId);
        return "Task " + taskName + " Deleted successfully";
    }
}
