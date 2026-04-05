package com.taskmanager.config;

import com.taskmanager.model.Project;
import com.taskmanager.model.Task;
import com.taskmanager.model.User;
import com.taskmanager.service.ProjectService;
import com.taskmanager.service.TaskService;
import com.taskmanager.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserService userService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private TaskService taskService;

    @Override
    public void run(String... args) {
        // Create default users
        User admin = userService.registerUser("Admin User", "admin", "admin@taskmanager.com", "admin123", User.Role.ADMIN);
        User manager = userService.registerUser("Project Manager", "manager", "manager@taskmanager.com", "manager123", User.Role.MANAGER);
        User dev1 = userService.registerUser("Alice Johnson", "alice", "alice@taskmanager.com", "alice123", User.Role.MEMBER);
        User dev2 = userService.registerUser("Bob Smith", "bob", "bob@taskmanager.com", "bob123", User.Role.MEMBER);
        User dev3 = userService.registerUser("Carol White", "carol", "carol@taskmanager.com", "carol123", User.Role.MEMBER);

        // Create sample projects
        Project proj1 = projectService.createProject(
            "E-Commerce Platform",
            "Full-stack e-commerce solution with cart, order management, and payment integration.",
            manager,
            LocalDate.now().minusDays(30),
            LocalDate.now().plusDays(60),
            Project.Priority.HIGH
        );

        Project proj2 = projectService.createProject(
            "Mobile Banking App",
            "Secure mobile banking application with account management, transfers, and statement generation.",
            admin,
            LocalDate.now().minusDays(15),
            LocalDate.now().plusDays(90),
            Project.Priority.CRITICAL
        );

        Project proj3 = projectService.createProject(
            "HR Management System",
            "Employee management, payroll automation, and attendance tracking system.",
            manager,
            LocalDate.now().minusDays(5),
            LocalDate.now().plusDays(45),
            Project.Priority.MEDIUM
        );

        // Add members to projects
        projectService.addMember(proj1.getId(), dev1.getId());
        projectService.addMember(proj1.getId(), dev2.getId());
        projectService.addMember(proj2.getId(), dev2.getId());
        projectService.addMember(proj2.getId(), dev3.getId());
        projectService.addMember(proj3.getId(), dev1.getId());
        projectService.addMember(proj3.getId(), dev3.getId());

        // Create sample tasks for Project 1
        taskService.createTask("Design Database Schema", "Create ER diagram and normalize the database.", proj1.getId(),
            dev1.getId(), manager, Task.Priority.HIGH, Task.Status.DONE,
            LocalDate.now().minusDays(20), LocalDate.now().minusDays(25), "database,design", 8);

        taskService.createTask("Implement User Authentication", "JWT-based auth with Spring Security.", proj1.getId(),
            dev1.getId(), manager, Task.Priority.HIGH, Task.Status.DONE,
            LocalDate.now().minusDays(10), LocalDate.now().minusDays(15), "security,backend", 12);

        taskService.createTask("Build Product Catalog API", "REST endpoints for product CRUD operations.", proj1.getId(),
            dev2.getId(), manager, Task.Priority.HIGH, Task.Status.IN_PROGRESS,
            LocalDate.now().plusDays(5), LocalDate.now(), "api,backend", 16);

        taskService.createTask("Shopping Cart Implementation", "Add/remove items, persist to session/DB.", proj1.getId(),
            dev2.getId(), manager, Task.Priority.MEDIUM, Task.Status.TODO,
            LocalDate.now().plusDays(15), null, "frontend,backend", 10);

        taskService.createTask("Payment Gateway Integration", "Integrate Stripe or Razorpay for payments.", proj1.getId(),
            dev1.getId(), manager, Task.Priority.CRITICAL, Task.Status.TODO,
            LocalDate.now().plusDays(25), null, "payment,integration", 20);

        taskService.createTask("Frontend Dashboard UI", "React-based admin dashboard with charts.", proj1.getId(),
            dev2.getId(), manager, Task.Priority.MEDIUM, Task.Status.IN_REVIEW,
            LocalDate.now().plusDays(10), LocalDate.now().minusDays(2), "frontend,ui", 14);

        // Create tasks for Project 2
        taskService.createTask("Security Audit & Threat Modeling", "Identify vulnerabilities and define security measures.", proj2.getId(),
            dev3.getId(), admin, Task.Priority.CRITICAL, Task.Status.DONE,
            LocalDate.now().minusDays(8), LocalDate.now().minusDays(12), "security,audit", 6);

        taskService.createTask("Account Management Module", "CRUD for bank accounts, balance tracking.", proj2.getId(),
            dev2.getId(), admin, Task.Priority.HIGH, Task.Status.IN_PROGRESS,
            LocalDate.now().plusDays(20), LocalDate.now(), "banking,backend", 18);

        taskService.createTask("Fund Transfer System", "Real-time fund transfer with OTP verification.", proj2.getId(),
            dev3.getId(), admin, Task.Priority.HIGH, Task.Status.TODO,
            LocalDate.now().plusDays(35), null, "transfer,banking", 15);

        taskService.createTask("Statement Generation", "PDF generation of bank statements.", proj2.getId(),
            dev2.getId(), admin, Task.Priority.MEDIUM, Task.Status.TODO,
            LocalDate.now().plusDays(50), null, "reports,pdf", 8);

        // Create tasks for Project 3
        taskService.createTask("Employee Onboarding Module", "New employee registration and document submission.", proj3.getId(),
            dev1.getId(), manager, Task.Priority.MEDIUM, Task.Status.IN_PROGRESS,
            LocalDate.now().plusDays(12), LocalDate.now().minusDays(1), "hr,onboarding", 10);

        taskService.createTask("Payroll Calculation Engine", "Automated salary computation with tax deductions.", proj3.getId(),
            dev3.getId(), manager, Task.Priority.HIGH, Task.Status.TODO,
            LocalDate.now().plusDays(30), null, "payroll,finance", 24);

        taskService.createTask("Attendance Tracker", "QR/RFID based attendance system integration.", proj3.getId(),
            dev1.getId(), manager, Task.Priority.MEDIUM, Task.Status.TODO,
            LocalDate.now().plusDays(20), null, "attendance,iot", 12);

        // Overdue task for demo
        taskService.createTask("API Documentation", "Write Swagger/OpenAPI docs for all endpoints.", proj1.getId(),
            dev2.getId(), manager, Task.Priority.LOW, Task.Status.TODO,
            LocalDate.now().minusDays(5), null, "documentation", 4);

        System.out.println("========================================");
        System.out.println("  Task Management System - Initialized");
        System.out.println("========================================");
        System.out.println("  Default Credentials:");
        System.out.println("  admin / admin123   (Admin)");
        System.out.println("  manager / manager123 (Manager)");
        System.out.println("  alice / alice123   (Member)");
        System.out.println("  bob / bob123       (Member)");
        System.out.println("========================================");
    }
}
