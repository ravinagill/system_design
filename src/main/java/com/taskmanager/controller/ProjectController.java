package com.taskmanager.controller;

import com.taskmanager.model.Project;
import com.taskmanager.model.Task;
import com.taskmanager.model.User;
import com.taskmanager.service.ProjectService;
import com.taskmanager.service.TaskService;
import com.taskmanager.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/projects")
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private UserService userService;

    @GetMapping
    public String listProjects(Authentication authentication, Model model) {
        User currentUser = userService.findByUsername(authentication.getName()).orElseThrow();
        List<Project> projects;

        if (currentUser.getRole() == User.Role.ADMIN) {
            projects = projectService.findAllProjects();
        } else {
            projects = projectService.findProjectsByUser(currentUser);
        }

        model.addAttribute("projects", projects);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("statuses", Project.Status.values());
        model.addAttribute("priorities", Project.Priority.values());
        return "projects/list";
    }

    @GetMapping("/new")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String newProjectForm(Authentication authentication, Model model) {
        User currentUser = userService.findByUsername(authentication.getName()).orElseThrow();
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("priorities", Project.Priority.values());
        model.addAttribute("allUsers", userService.findAllUsers());
        return "projects/form";
    }

    @PostMapping("/new")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String createProject(
        @RequestParam String name,
        @RequestParam(required = false) String description,
        @RequestParam(required = false) String startDate,
        @RequestParam(required = false) String deadline,
        @RequestParam(defaultValue = "MEDIUM") String priority,
        Authentication authentication,
        RedirectAttributes redirectAttributes
    ) {
        User currentUser = userService.findByUsername(authentication.getName()).orElseThrow();
        try {
            Project project = projectService.createProject(
                name, description, currentUser,
                startDate != null && !startDate.isEmpty() ? LocalDate.parse(startDate) : null,
                deadline != null && !deadline.isEmpty() ? LocalDate.parse(deadline) : null,
                Project.Priority.valueOf(priority)
            );
            redirectAttributes.addFlashAttribute("success", "Project created successfully.");
            return "redirect:/projects/" + project.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to create project: " + e.getMessage());
            return "redirect:/projects/new";
        }
    }

    @GetMapping("/{id}")
    public String viewProject(@PathVariable Long id, Authentication authentication, Model model) {
        Project project = projectService.findById(id)
            .orElseThrow(() -> new RuntimeException("Project not found"));
        User currentUser = userService.findByUsername(authentication.getName()).orElseThrow();

        List<Task> tasks = taskService.findTasksByProject(project);
        List<User> allUsers = userService.findAllUsers();

        long todoCount = tasks.stream().filter(t -> t.getStatus() == Task.Status.TODO).count();
        long inProgressCount = tasks.stream().filter(t -> t.getStatus() == Task.Status.IN_PROGRESS).count();
        long inReviewCount = tasks.stream().filter(t -> t.getStatus() == Task.Status.IN_REVIEW).count();
        long doneCount = tasks.stream().filter(t -> t.getStatus() == Task.Status.DONE).count();

        model.addAttribute("project", project);
        model.addAttribute("tasks", tasks);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("allUsers", allUsers);
        model.addAttribute("todoCount", todoCount);
        model.addAttribute("inProgressCount", inProgressCount);
        model.addAttribute("inReviewCount", inReviewCount);
        model.addAttribute("doneCount", doneCount);
        model.addAttribute("priorities", Task.Priority.values());
        model.addAttribute("statuses", Task.Status.values());
        return "projects/view";
    }

    @GetMapping("/{id}/edit")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String editProjectForm(@PathVariable Long id, Authentication authentication, Model model) {
        Project project = projectService.findById(id).orElseThrow();
        User currentUser = userService.findByUsername(authentication.getName()).orElseThrow();
        model.addAttribute("project", project);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("priorities", Project.Priority.values());
        model.addAttribute("statuses", Project.Status.values());
        model.addAttribute("allUsers", userService.findAllUsers());
        return "projects/edit";
    }

    @PostMapping("/{id}/edit")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String updateProject(
        @PathVariable Long id,
        @RequestParam String name,
        @RequestParam(required = false) String description,
        @RequestParam String status,
        @RequestParam String priority,
        @RequestParam(required = false) String startDate,
        @RequestParam(required = false) String deadline,
        RedirectAttributes redirectAttributes
    ) {
        try {
            projectService.updateProject(
                id, name, description,
                Project.Status.valueOf(status),
                Project.Priority.valueOf(priority),
                startDate != null && !startDate.isEmpty() ? LocalDate.parse(startDate) : null,
                deadline != null && !deadline.isEmpty() ? LocalDate.parse(deadline) : null
            );
            redirectAttributes.addFlashAttribute("success", "Project updated successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update project.");
        }
        return "redirect:/projects/" + id;
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteProject(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            projectService.deleteProject(id);
            redirectAttributes.addFlashAttribute("success", "Project deleted.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete project.");
        }
        return "redirect:/projects";
    }

    @PostMapping("/{id}/members/add")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String addMember(@PathVariable Long id, @RequestParam Long userId, RedirectAttributes redirectAttributes) {
        try {
            projectService.addMember(id, userId);
            redirectAttributes.addFlashAttribute("success", "Member added.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to add member.");
        }
        return "redirect:/projects/" + id;
    }

    @PostMapping("/{id}/members/remove")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String removeMember(@PathVariable Long id, @RequestParam Long userId, RedirectAttributes redirectAttributes) {
        try {
            projectService.removeMember(id, userId);
            redirectAttributes.addFlashAttribute("success", "Member removed.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to remove member.");
        }
        return "redirect:/projects/" + id;
    }
}
