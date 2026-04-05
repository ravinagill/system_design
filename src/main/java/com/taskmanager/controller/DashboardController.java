package com.taskmanager.controller;

import com.taskmanager.model.Project;
import com.taskmanager.model.Task;
import com.taskmanager.model.User;
import com.taskmanager.service.ProjectService;
import com.taskmanager.service.TaskService;
import com.taskmanager.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired
    private UserService userService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private TaskService taskService;

    @GetMapping
    public String dashboard(Authentication authentication, Model model) {
        User currentUser = userService.findByUsername(authentication.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));

        List<Project> myProjects = projectService.findProjectsByUser(currentUser);
        List<Task> myTasks = taskService.findTasksByUser(currentUser);
        List<Task> overdueTasks = taskService.findOverdueTasks();

        long totalTasks = taskService.countAll();
        long doneTasks = taskService.countByStatus(Task.Status.DONE);
        long inProgressTasks = taskService.countByStatus(Task.Status.IN_PROGRESS);
        long todoTasks = taskService.countByStatus(Task.Status.TODO);
        long totalProjects = projectService.countAll();
        long activeProjects = projectService.countByStatus(Project.Status.ACTIVE);

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("myProjects", myProjects);
        model.addAttribute("myTasks", myTasks);
        model.addAttribute("overdueTasks", overdueTasks);
        model.addAttribute("totalTasks", totalTasks);
        model.addAttribute("doneTasks", doneTasks);
        model.addAttribute("inProgressTasks", inProgressTasks);
        model.addAttribute("todoTasks", todoTasks);
        model.addAttribute("totalProjects", totalProjects);
        model.addAttribute("activeProjects", activeProjects);
        model.addAttribute("overdueCount", overdueTasks.size());

        return "dashboard";
    }
}
