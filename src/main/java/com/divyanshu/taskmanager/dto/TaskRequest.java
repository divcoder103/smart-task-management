package com.divyanshu.taskmanager.dto;

import com.divyanshu.taskmanager.entity.Task.Priority;
import com.divyanshu.taskmanager.entity.Task.TaskStatus;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TaskRequest {
    @NotBlank(message = "Title is required")
    @Size(max = 100, message = "Title must be under 100 characters")
    private String title;

    @Size(max = 500, message = "Description must be under 500 characters")
    private String description;

    private TaskStatus status;
    private Priority priority;
    private LocalDateTime dueDate;
}
