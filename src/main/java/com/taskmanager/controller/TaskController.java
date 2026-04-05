package com.taskmanager.controller;

import com.taskmanager.model.Task;
import com.taskmanager.model.User;
import com.taskmanager.service.ProjectService;
import com.taskmanager.service.TaskService;
import com.taskmanager.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/tasks")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private UserService userService;

    @GetMapping
    public String listTasks(
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String priority,
        @RequestParam(required = false) String q,
        Authentication authentication,
        Model model
    ) {
        User currentUser = userService.findByUsername(authentication.getName()).orElseThrow();
        List<Task> tasks;

        if (q != null && !q.isEmpty()) {
            tasks = taskService.searchTasks(q);
        } else if (currentUser.getRole() == User.Role.ADMIN || currentUser.getRole() == User.Role.MANAGER) {
            tasks = taskService.findAllTasks();
        } else {
            tasks = taskService.findAllTasksInvolvedByUser(currentUser);
        }

        // Filter by status
        if (status != null && !status.isEmpty()) {
            final Task.Status statusEnum = Task.Status.valueOf(status);
            tasks = tasks.stream().filter(t -> t.getStatus() == statusEnum).toList();
        }

        // Filter by priority
        if (priority != null && !priority.isEmpty()) {
            final Task.Priority priorityEnum = Task.Priority.valueOf(priority);
            tasks = tasks.stream().filter(t -> t.getPriority() == priorityEnum).toList();
        }

        model.addAttribute("tasks", tasks);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("statuses", Task.Status.values());
        model.addAttribute("priorities", Task.Priority.values());
        model.addAttribute("allProjects", projectService.findAllProjects());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedPriority", priority);
        model.addAttribute("searchQuery", q);
        return "tasks/list";
    }

    @GetMapping("/new")
    public String newTaskForm(
        @RequestParam(required = false) Long projectId,
        Authentication authentication,
        Model model
    ) {
        User currentUser = userService.findByUsername(authentication.getName()).orElseThrow();
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("allProjects", projectService.findAllProjects());
        model.addAttribute("allUsers", userService.findAllUsers());
        model.addAttribute("priorities", Task.Priority.values());
        model.addAttribute("statuses", Task.Status.values());
        model.addAttribute("defaultProjectId", projectId);
        return "tasks/form";
    }

    @PostMapping("/new")
    public String createTask(
        @RequestParam String title,
        @RequestParam(required = false) String description,
        @RequestParam(required = false) Long projectId,
        @RequestParam(required = false) Long assignedToId,
        @RequestParam(defaultValue = "MEDIUM") String priority,
        @RequestParam(defaultValue = "TODO") String status,
        @RequestParam(required = false) String dueDate,
        @RequestParam(required = false) String startDate,
        @RequestParam(required = false) String tags,
        @RequestParam(required = false) Integer estimatedHours,
        Authentication authentication,
        RedirectAttributes redirectAttributes
    ) {
        User currentUser = userService.findByUsername(authentication.getName()).orElseThrow();
        try {
            Task task = taskService.createTask(
                title, description, projectId, assignedToId, currentUser,
                Task.Priority.valueOf(priority),
                Task.Status.valueOf(status),
                dueDate != null && !dueDate.isEmpty() ? LocalDate.parse(dueDate) : null,
                startDate != null && !startDate.isEmpty() ? LocalDate.parse(startDate) : null,
                tags, estimatedHours
            );
            redirectAttributes.addFlashAttribute("success", "Task created successfully.");
            return projectId != null ? "redirect:/projects/" + projectId : "redirect:/tasks/" + task.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to create task: " + e.getMessage());
            return "redirect:/tasks/new";
        }
    }

    @GetMapping("/{id}")
    public String viewTask(@PathVariable Long id, Authentication authentication, Model model) {
        Task task = taskService.findById(id)
            .orElseThrow(() -> new RuntimeException("Task not found"));
        User currentUser = userService.findByUsername(authentication.getName()).orElseThrow();

        model.addAttribute("task", task);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("comments", taskService.getComments(id));
        model.addAttribute("statuses", Task.Status.values());
        model.addAttribute("priorities", Task.Priority.values());
        model.addAttribute("allUsers", userService.findAllUsers());
        model.addAttribute("allProjects", projectService.findAllProjects());
        return "tasks/view";
    }

    @GetMapping("/{id}/edit")
    public String editTaskForm(@PathVariable Long id, Authentication authentication, Model model) {
        Task task = taskService.findById(id).orElseThrow();
        User currentUser = userService.findByUsername(authentication.getName()).orElseThrow();
        model.addAttribute("task", task);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("allProjects", projectService.findAllProjects());
        model.addAttribute("allUsers", userService.findAllUsers());
        model.addAttribute("priorities", Task.Priority.values());
        model.addAttribute("statuses", Task.Status.values());
        return "tasks/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateTask(
        @PathVariable Long id,
        @RequestParam String title,
        @RequestParam(required = false) String description,
        @RequestParam(required = false) Long projectId,
        @RequestParam(required = false) Long assignedToId,
        @RequestParam String priority,
        @RequestParam String status,
        @RequestParam(required = false) String dueDate,
        @RequestParam(required = false) String startDate,
        @RequestParam(required = false) String tags,
        @RequestParam(required = false) Integer estimatedHours,
        @RequestParam(required = false) Integer actualHours,
        RedirectAttributes redirectAttributes
    ) {
        try {
            taskService.updateTask(
                id, title, description, projectId, assignedToId,
                Task.Priority.valueOf(priority),
                Task.Status.valueOf(status),
                dueDate != null && !dueDate.isEmpty() ? LocalDate.parse(dueDate) : null,
                startDate != null && !startDate.isEmpty() ? LocalDate.parse(startDate) : null,
                tags, estimatedHours, actualHours
            );
            redirectAttributes.addFlashAttribute("success", "Task updated successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update task.");
        }
        return "redirect:/tasks/" + id;
    }

    @PostMapping("/{id}/status")
    @ResponseBody
    public String updateStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            taskService.updateTaskStatus(id, Task.Status.valueOf(status));
            return "ok";
        } catch (Exception e) {
            return "error";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteTask(@PathVariable Long id, @RequestParam(required = false) Long projectId,
                              RedirectAttributes redirectAttributes) {
        try {
            taskService.deleteTask(id);
            redirectAttributes.addFlashAttribute("success", "Task deleted.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete task.");
        }
        return projectId != null ? "redirect:/projects/" + projectId : "redirect:/tasks";
    }

    @PostMapping("/{id}/comment")
    public String addComment(
        @PathVariable Long id,
        @RequestParam String content,
        Authentication authentication,
        RedirectAttributes redirectAttributes
    ) {
        User currentUser = userService.findByUsername(authentication.getName()).orElseThrow();
        try {
            taskService.addComment(id, content, currentUser);
            redirectAttributes.addFlashAttribute("success", "Comment added.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to add comment.");
        }
        return "redirect:/tasks/" + id;
    }
}
