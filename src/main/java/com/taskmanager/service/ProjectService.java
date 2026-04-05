package com.taskmanager.service;

import com.taskmanager.model.Project;
import com.taskmanager.model.Task;
import com.taskmanager.model.User;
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
public class ProjectService {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    public Project createProject(String name, String description, User owner,
                                  LocalDate startDate, LocalDate deadline,
                                  Project.Priority priority) {
        Project project = new Project();
        project.setName(name);
        project.setDescription(description);
        project.setOwner(owner);
        project.setStartDate(startDate);
        project.setDeadline(deadline);
        project.setPriority(priority);
        project.setStatus(Project.Status.ACTIVE);
        return projectRepository.save(project);
    }

    @Transactional(readOnly = true)
    public List<Project> findAllProjects() {
        return projectRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Project> findProjectsByUser(User user) {
        return projectRepository.findProjectsByUserInvolved(user);
    }

    @Transactional(readOnly = true)
    public Optional<Project> findById(Long id) {
        return projectRepository.findById(id);
    }

    public Project updateProject(Long id, String name, String description,
                                  Project.Status status, Project.Priority priority,
                                  LocalDate startDate, LocalDate deadline) {
        Project project = projectRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Project not found: " + id));
        project.setName(name);
        project.setDescription(description);
        project.setStatus(status);
        project.setPriority(priority);
        project.setStartDate(startDate);
        project.setDeadline(deadline);
        return projectRepository.save(project);
    }

    public void deleteProject(Long id) {
        projectRepository.deleteById(id);
    }

    public Project addMember(Long projectId, Long userId) {
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new RuntimeException("Project not found: " + projectId));
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        if (!project.getMembers().contains(user)) {
            project.getMembers().add(user);
        }
        return projectRepository.save(project);
    }

    public Project removeMember(Long projectId, Long userId) {
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new RuntimeException("Project not found: " + projectId));
        project.getMembers().removeIf(u -> u.getId().equals(userId));
        return projectRepository.save(project);
    }

    @Transactional(readOnly = true)
    public long countByStatus(Project.Status status) {
        return projectRepository.countByStatus(status);
    }

    @Transactional(readOnly = true)
    public long countAll() {
        return projectRepository.count();
    }

    @Transactional(readOnly = true)
    public List<Project> searchProjects(String query) {
        return projectRepository.searchByName(query);
    }
}
