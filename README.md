# TaskFlow — Task Management System
### Project 29 | Domain: Productivity | System Design

---

## Overview

**TaskFlow** is a full-stack Task Management System built with **Spring Boot**, **Spring Security**, **JPA/Hibernate**, and **Thymeleaf**. It enables teams to manage projects, assign tasks, track progress, and collaborate through a professional dark-themed web UI.

---

## Features

### Core Functionality
- **User Authentication** — Secure login/registration with BCrypt hashing and Remember-Me
- **Role-Based Access Control** — Admin, Manager, Member roles with method-level security
- **Project Management** — Create, update, delete projects with status/priority tracking
- **Task Management** — Full CRUD, status transitions (TODO → In Progress → Review → Done)
- **Kanban Board** — Visual task board per project with 4-column layout
- **Comments System** — Per-task discussion threads
- **Team Management** — Add/remove members from projects
- **Search & Filter** — Search tasks by title, filter by status/priority
- **Overdue Detection** — Automatic highlighting of past-due tasks
- **Admin Panel** — User management, role assignment, account toggles

### Technical
- **Spring Boot 3.2** with Java 17
- **Spring Security 6** with CSRF protection and form login
- **Spring Data JPA** with Hibernate
- **H2 in-memory DB** (dev) / **MySQL** (production)
- **Thymeleaf** server-side templates with security dialects
- **Responsive dark UI** — professional, works on all screen sizes

---

## Project Structure

```
TaskManagementSystem/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/taskmanager/
    │   │   ├── TaskManagementApplication.java
    │   │   ├── config/
    │   │   │   ├── SecurityConfig.java
    │   │   │   └── DataInitializer.java
    │   │   ├── controller/
    │   │   │   ├── AuthController.java
    │   │   │   ├── DashboardController.java
    │   │   │   ├── ProjectController.java
    │   │   │   ├── TaskController.java
    │   │   │   └── AdminController.java
    │   │   ├── model/
    │   │   │   ├── User.java
    │   │   │   ├── Project.java
    │   │   │   ├── Task.java
    │   │   │   └── Comment.java
    │   │   ├── repository/
    │   │   │   ├── UserRepository.java
    │   │   │   ├── ProjectRepository.java
    │   │   │   ├── TaskRepository.java
    │   │   │   └── CommentRepository.java
    │   │   └── service/
    │   │       ├── CustomUserDetailsService.java
    │   │       ├── UserService.java
    │   │       ├── ProjectService.java
    │   │       └── TaskService.java
    │   └── resources/
    │       ├── application.properties
    │       ├── static/
    │       │   ├── css/
    │       │   │   ├── main.css
    │       │   │   └── auth.css
    │       │   └── js/
    │       │       └── main.js
    │       └── templates/
    │           ├── fragments/
    │           │   ├── head.html
    │           │   ├── sidebar.html
    │           │   └── topbar.html
    │           ├── auth/
    │           │   ├── login.html
    │           │   └── register.html
    │           ├── dashboard.html
    │           ├── projects/
    │           │   ├── list.html
    │           │   ├── view.html
    │           │   ├── form.html
    │           │   └── edit.html
    │           ├── tasks/
    │           │   ├── list.html
    │           │   ├── view.html
    │           │   ├── form.html
    │           │   └── edit.html
    │           └── admin/
    │               ├── dashboard.html
    │               └── users.html
    └── test/java/com/taskmanager/
        ├── TaskManagementApplicationTests.java
        ├── TaskServiceTest.java
        └── UserServiceTest.java
```

---

## Setup & Run

### Prerequisites
- Java 17+
- Maven 3.8+

### Steps

```bash
# 1. Navigate to project root
cd TaskManagementSystem

# 2. Build the project
mvn clean install

# 3. Run the application
mvn spring-boot:run
```

### Access
- **Application:** http://localhost:8080
- **H2 Console:** http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:taskdb`
  - Username: `sa` | Password: `password`

---

## Default Login Credentials

| Role    | Username  | Password     |
|---------|-----------|-------------|
| Admin   | admin     | admin123    |
| Manager | manager   | manager123  |
| Member  | alice     | alice123    |
| Member  | bob       | bob123      |

---

## Database Schema

### Entity Relationships

```
User ──< Task (assigned_to)
User ──< Task (created_by)
User ──< Project (owner)
User >──< Project (members - M2M)
Project ──< Task
Task ──< Comment
User ──< Comment (author)
```

### Entities

| Entity  | Key Fields |
|---------|-----------|
| User    | id, fullName, username, email, password, role, enabled |
| Project | id, name, description, status, priority, startDate, deadline, owner |
| Task    | id, title, description, status, priority, dueDate, project, assignedTo, createdBy |
| Comment | id, content, task, author, createdAt |

---

## Role Permissions

| Feature              | Admin | Manager | Member |
|----------------------|-------|---------|--------|
| View Dashboard       | ✓     | ✓       | ✓      |
| Create/Edit Tasks    | ✓     | ✓       | ✓      |
| Delete Tasks         | ✓     | ✓       | Own    |
| Create Projects      | ✓     | ✓       | ✗      |
| Edit Projects        | ✓     | ✓       | ✗      |
| Delete Projects      | ✓     | ✗       | ✗      |
| Manage Members       | ✓     | ✓       | ✗      |
| Admin Panel          | ✓     | ✗       | ✗      |
| Manage Users         | ✓     | ✗       | ✗      |

---

## Switching to MySQL (Production)

1. Create database: `CREATE DATABASE taskmanager_db;`
2. In `application.properties`, comment out H2 section and uncomment MySQL section
3. Set your MySQL credentials
4. Run the application — tables auto-created on first start

---

## Technologies Used

| Layer        | Technology                     |
|--------------|-------------------------------|
| Backend      | Java 17, Spring Boot 3.2      |
| Security     | Spring Security 6, BCrypt     |
| Persistence  | Spring Data JPA, Hibernate    |
| Database     | H2 (dev), MySQL (production)  |
| Templates    | Thymeleaf + Security Extras   |
| Frontend     | HTML5, CSS3, JavaScript (ES6) |
| Build        | Maven                          |
| Testing      | JUnit 5, Mockito               |

---

## UI Pages

| URL                  | Description               |
|----------------------|--------------------------|
| `/auth/login`        | Login page               |
| `/auth/register`     | Registration page        |
| `/dashboard`         | Main dashboard           |
| `/tasks`             | Task list with filters   |
| `/tasks/new`         | Create task              |
| `/tasks/{id}`        | Task detail & comments   |
| `/tasks/{id}/edit`   | Edit task                |
| `/projects`          | Project grid view        |
| `/projects/new`      | Create project           |
| `/projects/{id}`     | Project detail + Kanban  |
| `/admin`             | Admin overview           |
| `/admin/users`       | User management          |

---

*Developed for CS/IT System Design — Project 29: Task Management System*
