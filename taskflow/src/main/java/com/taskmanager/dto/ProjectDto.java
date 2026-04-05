package com.taskmanager.dto;

import com.taskmanager.enums.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class ProjectDto {

    // ── Request DTO (for create/update) ──────────────────────────────────
    @Data
    public static class Request {

        @NotBlank(message = "Project name is required")
        private String name;

        private String description;

        private ProjectStatus status;

        private LocalDate deadline;
    }

    // ── Response DTO ──────────────────────────────────────────────────────
    @Data
    public static class Response {
        private Long id;
        private String name;
        private String description;
        private ProjectStatus status;
        private LocalDate deadline;
        private int totalTasks;
        private int completedTasks;
        private int completionPercentage;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    // ── Summary DTO (used inside task responses) ──────────────────────────
    @Data
    public static class Summary {
        private Long id;
        private String name;
        private ProjectStatus status;
    }
}
