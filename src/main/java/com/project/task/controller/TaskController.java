package com.project.task.controller;

import com.project.task.dto.ResponseDto;
import com.project.task.dto.TaskRequestDto;
import com.project.task.dto.TaskResponseDto;
import com.project.task.service.TaskService;
import jakarta.validation.Valid;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/task")
@RequiredArgsConstructor
public class TaskController {

    @Autowired
    private TaskService taskService;

    @PostMapping("/createTask")
    public ResponseEntity<@NonNull ResponseDto<TaskResponseDto>> createTask(
            @Valid @RequestBody TaskRequestDto taskRequestDto) {

        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.createTask(taskRequestDto));
    }

    @GetMapping("/getAllTasks")
    public ResponseEntity<@NonNull ResponseDto<List<TaskResponseDto>>> getAllTasks() {

        return ResponseEntity.ok(ResponseDto.success("Tasks retrieved successfully",
                taskService.getAllTasks()));
    }

    @GetMapping("/getTaskById/{taskId}")
    public ResponseEntity<@NonNull ResponseDto<TaskResponseDto>> getTaskById(@PathVariable String taskId){
        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.getTaskById(taskId));
    }


    @PutMapping("/updateTask/{taskId}")
    public ResponseEntity<@NonNull ResponseDto<TaskResponseDto>> updateTask(@PathVariable String taskId, @Valid @RequestBody TaskRequestDto taskRequestDto){
        return ResponseEntity.ok(taskService.updateTask(taskId,taskRequestDto));
    }

    @DeleteMapping("/deleteTask/{taskId}")
    public ResponseEntity<@NonNull String> deleteTask(@PathVariable String taskId){
        return ResponseEntity.ok(taskService.deleteTaskById(taskId));
    }
}
