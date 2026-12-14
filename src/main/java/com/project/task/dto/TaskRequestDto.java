package com.project.task.dto;

import com.project.task.enums.Priority;
import com.project.task.enums.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TaskRequestDto {

    @NotBlank(message = "Name is Mandatory")
    @Size(min = 1, max = 256, message = "Name cannot exceed 256 characters")
    private String taskName;

    @Size(min = 1, max = 1024, message = "Description cannot exceed 256 characters")
    private String taskDescription;

    @NotNull(message = "Status is required")
    private Status taskStatus;

    @NotNull(message = "Priority is required")
    private Priority taskPriority;

    private LocalDate taskDueDate;
}
