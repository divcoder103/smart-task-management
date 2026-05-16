package com.divyanshu.taskmanager.service;

import com.divyanshu.taskmanager.dto.TaskRequest;
import com.divyanshu.taskmanager.dto.TaskResponse;
import com.divyanshu.taskmanager.entity.Role;
import com.divyanshu.taskmanager.entity.Task;
import com.divyanshu.taskmanager.entity.Task.Priority;
import com.divyanshu.taskmanager.entity.Task.TaskStatus;
import com.divyanshu.taskmanager.entity.User;
import com.divyanshu.taskmanager.repository.TaskRepository;
import com.divyanshu.taskmanager.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TaskService Unit Tests")
class TaskServiceTest {

    @Mock private TaskRepository taskRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks private TaskService taskService;

    private User mockUser;
    private Task mockTask;

    @BeforeEach
    void setUp() {
        mockUser = User.builder()
                .id(1L)
                .username("divyanshu")
                .email("divyanshu@test.com")
                .password("encoded_password")
                .role(Role.ROLE_USER)
                .build();

        mockTask = Task.builder()
                .id(1L)
                .title("Test Task")
                .description("Test Description")
                .status(TaskStatus.TODO)
                .priority(Priority.MEDIUM)
                .user(mockUser)
                .build();
    }

    @Test
    @DisplayName("Should create task successfully")
    void createTask_Success() {
        TaskRequest request = new TaskRequest();
        request.setTitle("New Task");
        request.setDescription("Description");
        request.setStatus(TaskStatus.TODO);
        request.setPriority(Priority.HIGH);

        when(userRepository.findByUsername("divyanshu")).thenReturn(Optional.of(mockUser));
        when(taskRepository.save(any(Task.class))).thenReturn(mockTask);

        TaskResponse response = taskService.createTask(request, "divyanshu");

        assertThat(response).isNotNull();
        assertThat(response.getTitle()).isEqualTo("Test Task");
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    @DisplayName("Should return all tasks for a user")
    void getUserTasks_ReturnsTaskList() {
        when(userRepository.findByUsername("divyanshu")).thenReturn(Optional.of(mockUser));
        when(taskRepository.findByUserIdWithFilter(1L, null)).thenReturn(List.of(mockTask));

        List<TaskResponse> tasks = taskService.getUserTasks("divyanshu", null);

        assertThat(tasks).hasSize(1);
        assertThat(tasks.get(0).getTitle()).isEqualTo("Test Task");
        verify(taskRepository, times(1)).findByUserIdWithFilter(1L, null);
    }

    @Test
    @DisplayName("Should update task successfully")
    void updateTask_Success() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Updated Title");
        request.setDescription("Updated Description");
        request.setStatus(TaskStatus.IN_PROGRESS);
        request.setPriority(Priority.HIGH);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(mockTask));
        when(taskRepository.save(any(Task.class))).thenReturn(mockTask);

        TaskResponse response = taskService.updateTask(1L, request, "divyanshu");

        assertThat(response).isNotNull();
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    @DisplayName("Should delete task successfully")
    void deleteTask_Success() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(mockTask));
        doNothing().when(taskRepository).delete(mockTask);

        assertThatNoException().isThrownBy(() -> taskService.deleteTask(1L, "divyanshu"));
        verify(taskRepository, times(1)).delete(mockTask);
    }

    @Test
    @DisplayName("Should throw AccessDeniedException when user does not own the task")
    void getTaskById_UnauthorizedUser_ThrowsException() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(mockTask));

        assertThatThrownBy(() -> taskService.getTaskById(1L, "anotherUser"))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("permission");
    }

    @Test
    @DisplayName("Should throw RuntimeException when task not found")
    void getTaskById_NotFound_ThrowsException() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getTaskById(99L, "divyanshu"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Task not found");
    }
}
