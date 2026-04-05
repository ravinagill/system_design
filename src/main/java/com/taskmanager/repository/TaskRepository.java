package com.taskmanager.repository;

import com.taskmanager.model.Project;
import com.taskmanager.model.Task;
import com.taskmanager.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByProject(Project project);

    List<Task> findByAssignedTo(User user);

    List<Task> findByCreatedBy(User user);

    List<Task> findByStatus(Task.Status status);

    List<Task> findByPriority(Task.Priority priority);

    List<Task> findByProjectOrderByCreatedAtDesc(Project project);

    @Query("SELECT t FROM Task t WHERE t.assignedTo = :user AND t.status != 'DONE' ORDER BY t.dueDate ASC")
    List<Task> findActiveTasksByUser(User user);

    @Query("SELECT t FROM Task t WHERE t.dueDate < :date AND t.status != 'DONE'")
    List<Task> findOverdueTasks(LocalDate date);

    @Query("SELECT t FROM Task t WHERE t.assignedTo = :user AND t.dueDate < :date AND t.status != 'DONE'")
    List<Task> findOverdueTasksByUser(User user, LocalDate date);

    @Query("SELECT t FROM Task t WHERE LOWER(t.title) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Task> searchByTitle(String query);

    long countByStatus(Task.Status status);

    long countByAssignedTo(User user);

    long countByAssignedToAndStatus(User user, Task.Status status);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.project = :project AND t.status = :status")
    long countByProjectAndStatus(Project project, Task.Status status);

    List<Task> findByProjectAndStatus(Project project, Task.Status status);

    @Query("SELECT t FROM Task t WHERE t.assignedTo = :user OR t.createdBy = :user ORDER BY t.createdAt DESC")
    List<Task> findAllTasksInvolvedByUser(User user);
}
