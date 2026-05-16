package com.divyanshu.taskmanager.service;

import com.divyanshu.taskmanager.dto.TaskRequest;
import com.divyanshu.taskmanager.dto.TaskResponse;
import com.divyanshu.taskmanager.entity.Task;
import com.divyanshu.taskmanager.entity.Task.TaskStatus;
import com.divyanshu.taskmanager.entity.User;
import com.divyanshu.taskmanager.repository.TaskRepository;
import com.divyanshu.taskmanager.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskService {

    private static final Logger logger = LoggerFactory.getLogger(TaskService.class);

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    public TaskResponse createTask(TaskRequest request, String username) {
        logger.debug("Creating task '{}' for user: {}", request.getTitle(), username);

        User user = getUser(username);
        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : TaskStatus.TODO)
                .priority(request.getPriority() != null ? request.getPriority() : Task.Priority.MEDIUM)
                .dueDate(request.getDueDate())
                .user(user)
                .build();

        Task saved = taskRepository.save(task);
        logger.info("Task created with id: {} for user: {}", saved.getId(), username);
        return TaskResponse.from(saved);
    }

    public List<TaskResponse> getUserTasks(String username, TaskStatus status) {
        logger.debug("Fetching tasks for user: {}, status filter: {}", username, status);
        User user = getUser(username);
        List<Task> tasks = taskRepository.findByUserIdWithFilter(user.getId(), status);
        return tasks.stream().map(TaskResponse::from).collect(Collectors.toList());
    }

    public TaskResponse getTaskById(Long taskId, String username) {
        logger.debug("Fetching task id: {} for user: {}", taskId, username);
        Task task = getTaskAndVerifyOwner(taskId, username);
        return TaskResponse.from(task);
    }

    public TaskResponse updateTask(Long taskId, TaskRequest request, String username) {
        logger.debug("Updating task id: {} for user: {}", taskId, username);
        Task task = getTaskAndVerifyOwner(taskId, username);

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        if (request.getStatus() != null) task.setStatus(request.getStatus());
        if (request.getPriority() != null) task.setPriority(request.getPriority());
        if (request.getDueDate() != null) task.setDueDate(request.getDueDate());

        Task updated = taskRepository.save(task);
        logger.info("Task id: {} updated successfully", taskId);
        return TaskResponse.from(updated);
    }

    public void deleteTask(Long taskId, String username) {
        logger.debug("Deleting task id: {} for user: {}", taskId, username);
        Task task = getTaskAndVerifyOwner(taskId, username);
        taskRepository.delete(task);
        logger.info("Task id: {} deleted successfully", taskId);
    }

    // Admin: get all tasks
    public List<TaskResponse> getAllTasks() {
        logger.debug("Admin fetching all tasks");
        return taskRepository.findAll().stream()
                .map(TaskResponse::from)
                .collect(Collectors.toList());
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }

    private Task getTaskAndVerifyOwner(Long taskId, String username) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + taskId));

        if (!task.getUser().getUsername().equals(username)) {
            logger.warn("Unauthorized access to task id: {} by user: {}", taskId, username);
            throw new AccessDeniedException("You don't have permission to access this task");
        }
        return task;
    }
}
