package com.taskmanager.service;

import com.taskmanager.model.Comment;
import com.taskmanager.model.Project;
import com.taskmanager.model.Task;
import com.taskmanager.model.User;
import com.taskmanager.repository.CommentRepository;
import com.taskmanager.repository.ProjectRepository;
import com.taskmanager.repository.TaskRepository;
import com.taskmanager.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CommentRepository commentRepository;

    public Task createTask(String title, String description, Long projectId,
                            Long assignedToId, User createdBy,
                            Task.Priority priority, Task.Status status,
                            LocalDate dueDate, LocalDate startDate,
                            String tags, Integer estimatedHours) {
        Task task = new Task();
        task.setTitle(title);
        task.setDescription(description);
        task.setCreatedBy(createdBy);
        task.setPriority(priority != null ? priority : Task.Priority.MEDIUM);
        task.setStatus(status != null ? status : Task.Status.TODO);
        task.setDueDate(dueDate);
        task.setStartDate(startDate);
        task.setTags(tags);
        task.setEstimatedHours(estimatedHours);

        if (projectId != null) {
            projectRepository.findById(projectId).ifPresent(task::setProject);
        }
        if (assignedToId != null) {
            userRepository.findById(assignedToId).ifPresent(task::setAssignedTo);
        }

        return taskRepository.save(task);
    }

    @Transactional(readOnly = true)
    public List<Task> findAllTasks() {
        return taskRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Task> findById(Long id) {
        return taskRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Task> findTasksByProject(Project project) {
        return taskRepository.findByProjectOrderByCreatedAtDesc(project);
    }

    @Transactional(readOnly = true)
    public List<Task> findTasksByUser(User user) {
        return taskRepository.findActiveTasksByUser(user);
    }

    @Transactional(readOnly = true)
    public List<Task> findAllTasksInvolvedByUser(User user) {
        return taskRepository.findAllTasksInvolvedByUser(user);
    }

    public Task updateTask(Long id, String title, String description,
                            Long projectId, Long assignedToId,
                            Task.Priority priority, Task.Status status,
                            LocalDate dueDate, LocalDate startDate,
                            String tags, Integer estimatedHours, Integer actualHours) {
        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Task not found: " + id));

        task.setTitle(title);
        task.setDescription(description);
        task.setPriority(priority);
        task.setStatus(status);
        task.setDueDate(dueDate);
        task.setStartDate(startDate);
        task.setTags(tags);
        task.setEstimatedHours(estimatedHours);
        task.setActualHours(actualHours);

        if (projectId != null) {
            projectRepository.findById(projectId).ifPresent(task::setProject);
        } else {
            task.setProject(null);
        }

        if (assignedToId != null) {
            userRepository.findById(assignedToId).ifPresent(task::setAssignedTo);
        } else {
            task.setAssignedTo(null);
        }

        return taskRepository.save(task);
    }

    public Task updateTaskStatus(Long id, Task.Status status) {
        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Task not found: " + id));
        task.setStatus(status);
        return taskRepository.save(task);
    }

    public void deleteTask(Long id) {
        taskRepository.deleteById(id);
    }

    public Comment addComment(Long taskId, String content, User author) {
        Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new RuntimeException("Task not found: " + taskId));
        Comment comment = new Comment(content, task, author);
        return commentRepository.save(comment);
    }

    @Transactional(readOnly = true)
    public List<Comment> getComments(Long taskId) {
        Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new RuntimeException("Task not found: " + taskId));
        return commentRepository.findByTaskOrderByCreatedAtDesc(task);
    }

    @Transactional(readOnly = true)
    public List<Task> findOverdueTasks() {
        return taskRepository.findOverdueTasks(LocalDate.now());
    }

    @Transactional(readOnly = true)
    public List<Task> searchTasks(String query) {
        return taskRepository.searchByTitle(query);
    }

    @Transactional(readOnly = true)
    public long countByStatus(Task.Status status) {
        return taskRepository.countByStatus(status);
    }

    @Transactional(readOnly = true)
    public long countAll() {
        return taskRepository.count();
    }
}
