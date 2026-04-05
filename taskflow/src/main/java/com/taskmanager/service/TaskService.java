package com.taskmanager.service;

import com.taskmanager.dto.TaskDto;
import com.taskmanager.enums.Priority;
import com.taskmanager.enums.TaskStatus;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.model.Member;
import com.taskmanager.model.Project;
import com.taskmanager.model.Task;
import com.taskmanager.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectService projectService;
    private final MemberService memberService;

    // ── CREATE ────────────────────────────────────────────────────────────
    public TaskDto.Response createTask(TaskDto.Request request) {
        Project project = projectService.findProject(request.getProjectId());

        Member assignee = null;
        if (request.getAssigneeId() != null) {
            assignee = memberService.findMember(request.getAssigneeId());
        }

        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority() != null ? request.getPriority() : Priority.MEDIUM)
                .status(request.getStatus() != null ? request.getStatus() : TaskStatus.TODO)
                .deadline(request.getDeadline())
                .project(project)
                .assignee(assignee)
                .build();

        return toResponse(taskRepository.save(task));
    }

    // ── READ ALL (with optional filters) ─────────────────────────────────
    @Transactional(readOnly = true)
    public List<TaskDto.Response> getTasks(Long projectId, Long assigneeId,
                                           TaskStatus status, Priority priority) {
        List<Task> tasks;

        if (projectId != null && status != null) {
            tasks = taskRepository.findByProjectIdAndStatus(projectId, status);
        } else if (projectId != null && priority != null) {
            tasks = taskRepository.findByProjectIdAndPriority(projectId, priority);
        } else if (projectId != null && assigneeId != null) {
            tasks = taskRepository.findByProjectIdAndAssigneeId(projectId, assigneeId);
        } else if (projectId != null) {
            tasks = taskRepository.findByProjectId(projectId);
        } else if (assigneeId != null) {
            tasks = taskRepository.findByAssigneeId(assigneeId);
        } else if (status != null) {
            tasks = taskRepository.findByStatus(status);
        } else if (priority != null) {
            tasks = taskRepository.findByPriority(priority);
        } else {
            tasks = taskRepository.findAll();
        }

        return tasks.stream().map(this::toResponse).toList();
    }

    // ── READ ONE ──────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public TaskDto.Response getTaskById(Long id) {
        return toResponse(findTask(id));
    }

    // ── UPDATE ────────────────────────────────────────────────────────────
    public TaskDto.Response updateTask(Long id, TaskDto.Request request) {
        Task task = findTask(id);

        // Allow re-assigning to a different project
        if (!task.getProject().getId().equals(request.getProjectId())) {
            Project newProject = projectService.findProject(request.getProjectId());
            task.setProject(newProject);
        }

        // Allow re-assigning or un-assigning member
        if (request.getAssigneeId() != null) {
            task.setAssignee(memberService.findMember(request.getAssigneeId()));
        } else {
            task.setAssignee(null);
        }

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        if (request.getPriority() != null) task.setPriority(request.getPriority());
        if (request.getStatus() != null) task.setStatus(request.getStatus());
        task.setDeadline(request.getDeadline());

        return toResponse(taskRepository.save(task));
    }

    // ── DELETE ────────────────────────────────────────────────────────────
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new ResourceNotFoundException("Task", id);
        }
        taskRepository.deleteById(id);
    }

    // ── Helpers ───────────────────────────────────────────────────────────
    private Task findTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", id));
    }

    private TaskDto.Response toResponse(Task t) {
        TaskDto.Response r = new TaskDto.Response();
        r.setId(t.getId());
        r.setTitle(t.getTitle());
        r.setDescription(t.getDescription());
        r.setPriority(t.getPriority());
        r.setStatus(t.getStatus());
        r.setDeadline(t.getDeadline());
        r.setProject(projectService.toSummary(t.getProject()));
        r.setAssignee(memberService.toSummary(t.getAssignee()));
        r.setCreatedAt(t.getCreatedAt());
        r.setUpdatedAt(t.getUpdatedAt());

        // Business logic: mark overdue
        boolean overdue = t.getDeadline() != null
                && t.getDeadline().isBefore(LocalDate.now())
                && t.getStatus() != TaskStatus.DONE
                && t.getStatus() != TaskStatus.CANCELLED;
        r.setOverdue(overdue);

        return r;
    }
}
