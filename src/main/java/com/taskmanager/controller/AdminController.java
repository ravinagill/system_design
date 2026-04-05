package com.taskmanager.controller;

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

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private TaskService taskService;

    @GetMapping
    public String adminDashboard(Authentication authentication, Model model) {
        User currentUser = userService.findByUsername(authentication.getName()).orElseThrow();
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("allUsers", userService.findAllUsers());
        model.addAttribute("totalUsers", userService.countAllUsers());
        model.addAttribute("totalProjects", projectService.countAll());
        model.addAttribute("totalTasks", taskService.countAll());
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String manageUsers(Authentication authentication, Model model) {
        User currentUser = userService.findByUsername(authentication.getName()).orElseThrow();
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("users", userService.findAllUsers());
        model.addAttribute("roles", User.Role.values());
        return "admin/users";
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.toggleUserStatus(id);
            redirectAttributes.addFlashAttribute("success", "User status updated.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update user.");
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String updateRole(@PathVariable Long id, @RequestParam String role, RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findById(id).orElseThrow();
            userService.updateUser(id, user.getFullName(), user.getEmail(), User.Role.valueOf(role));
            redirectAttributes.addFlashAttribute("success", "Role updated.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update role.");
        }
        return "redirect:/admin/users";
    }
}
