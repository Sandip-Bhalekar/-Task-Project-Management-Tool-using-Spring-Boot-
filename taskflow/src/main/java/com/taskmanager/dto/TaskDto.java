package com.taskmanager.dto;

import com.taskmanager.enums.Priority;
import com.taskmanager.enums.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class TaskDto {

    @Data
    public static class Request {

        @NotBlank(message = "Task title is required")
        private String title;

        private String description;

        private Priority priority;

        private TaskStatus status;

        private LocalDate deadline;

        @NotNull(message = "Project ID is required")
        private Long projectId;

        private Long assigneeId; // optional
    }

    @Data
    public static class Response {
        private Long id;
        private String title;
        private String description;
        private Priority priority;
        private TaskStatus status;
        private LocalDate deadline;
        private boolean overdue;
        private ProjectDto.Summary project;
        private MemberDto.Summary assignee;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}
