package com.taskmanager.service;

import com.taskmanager.dto.ProjectDto;
import com.taskmanager.enums.ProjectStatus;
import com.taskmanager.enums.TaskStatus;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.model.Project;
import com.taskmanager.repository.ProjectRepository;
import com.taskmanager.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;

    // ── CREATE ────────────────────────────────────────────────────────────
    public ProjectDto.Response createProject(ProjectDto.Request request) {
        Project project = Project.builder()
                .name(request.getName())
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : ProjectStatus.ACTIVE)
                .deadline(request.getDeadline())
                .build();
        return toResponse(projectRepository.save(project));
    }

    // ── READ ALL ──────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<ProjectDto.Response> getAllProjects(ProjectStatus status) {
        List<Project> projects = (status != null)
                ? projectRepository.findByStatus(status)
                : projectRepository.findAll();
        return projects.stream().map(this::toResponse).toList();
    }

    // ── READ ONE ──────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public ProjectDto.Response getProjectById(Long id) {
        Project project = projectRepository.findByIdWithTasks(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", id));
        return toResponse(project);
    }

    // ── UPDATE ────────────────────────────────────────────────────────────
    public ProjectDto.Response updateProject(Long id, ProjectDto.Request request) {
        Project project = findProject(id);
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        if (request.getStatus() != null) project.setStatus(request.getStatus());
        project.setDeadline(request.getDeadline());
        return toResponse(projectRepository.save(project));
    }

    // ── DELETE ────────────────────────────────────────────────────────────
    public void deleteProject(Long id) {
        if (!projectRepository.existsById(id)) {
            throw new ResourceNotFoundException("Project", id);
        }
        projectRepository.deleteById(id); // cascades to tasks
    }

    // ── Helpers ───────────────────────────────────────────────────────────
    public Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", id));
    }

    public ProjectDto.Summary toSummary(Project p) {
        if (p == null) return null;
        ProjectDto.Summary s = new ProjectDto.Summary();
        s.setId(p.getId());
        s.setName(p.getName());
        s.setStatus(p.getStatus());
        return s;
    }

    private ProjectDto.Response toResponse(Project p) {
        ProjectDto.Response r = new ProjectDto.Response();
        r.setId(p.getId());
        r.setName(p.getName());
        r.setDescription(p.getDescription());
        r.setStatus(p.getStatus());
        r.setDeadline(p.getDeadline());
        r.setCreatedAt(p.getCreatedAt());
        r.setUpdatedAt(p.getUpdatedAt());

        long total = taskRepository.countByProjectIdAndStatus(p.getId(), null) >= 0
                ? taskRepository.findByProjectId(p.getId()).size()
                : 0;
        long completed = taskRepository.countByProjectIdAndStatus(p.getId(), TaskStatus.DONE);

        r.setTotalTasks((int) total);
        r.setCompletedTasks((int) completed);
        r.setCompletionPercentage(total == 0 ? 0 : (int) ((completed * 100) / total));
        return r;
    }
}
