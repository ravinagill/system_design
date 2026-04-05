package com.taskmanager.service;

import com.taskmanager.model.Task;
import com.taskmanager.model.User;
import com.taskmanager.repository.CommentRepository;
import com.taskmanager.repository.ProjectRepository;
import com.taskmanager.repository.TaskRepository;
import com.taskmanager.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TaskServiceTest {

    @Mock private TaskRepository taskRepository;
    @Mock private ProjectRepository projectRepository;
    @Mock private UserRepository userRepository;
    @Mock private CommentRepository commentRepository;

    @InjectMocks private TaskService taskService;

    private User testUser;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        testUser = new User("Test User", "testuser", "test@test.com", "password", User.Role.MEMBER);
        testUser.setId(1L);
    }

    @Test
    void createTask_ShouldReturnSavedTask() {
        Task mockTask = new Task("Test Task", "Description", testUser);
        mockTask.setId(1L);
        when(taskRepository.save(any(Task.class))).thenReturn(mockTask);

        Task result = taskService.createTask(
            "Test Task", "Description", null, null,
            testUser, Task.Priority.MEDIUM, Task.Status.TODO,
            null, null, null, null
        );

        assertNotNull(result);
        assertEquals("Test Task", result.getTitle());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void findById_WhenExists_ShouldReturnTask() {
        Task mockTask = new Task("Test", "Desc", testUser);
        mockTask.setId(1L);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(mockTask));

        Optional<Task> result = taskService.findById(1L);

        assertTrue(result.isPresent());
        assertEquals("Test", result.get().getTitle());
    }

    @Test
    void findById_WhenNotExists_ShouldReturnEmpty() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Task> result = taskService.findById(99L);

        assertFalse(result.isPresent());
    }

    @Test
    void updateTaskStatus_ShouldChangeStatus() {
        Task mockTask = new Task("Test", "Desc", testUser);
        mockTask.setId(1L);
        mockTask.setStatus(Task.Status.TODO);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(mockTask));
        when(taskRepository.save(any(Task.class))).thenAnswer(i -> i.getArgument(0));

        Task updated = taskService.updateTaskStatus(1L, Task.Status.IN_PROGRESS);

        assertEquals(Task.Status.IN_PROGRESS, updated.getStatus());
    }

    @Test
    void deleteTask_ShouldCallRepository() {
        doNothing().when(taskRepository).deleteById(1L);

        taskService.deleteTask(1L);

        verify(taskRepository, times(1)).deleteById(1L);
    }

    @Test
    void taskIsOverdue_WhenPastDue_ShouldReturnTrue() {
        Task task = new Task("Overdue Task", "Desc", testUser);
        task.setDueDate(LocalDate.now().minusDays(3));
        task.setStatus(Task.Status.TODO);

        assertTrue(task.isOverdue());
    }

    @Test
    void taskIsOverdue_WhenDone_ShouldReturnFalse() {
        Task task = new Task("Done Task", "Desc", testUser);
        task.setDueDate(LocalDate.now().minusDays(3));
        task.setStatus(Task.Status.DONE);

        assertFalse(task.isOverdue());
    }
}
