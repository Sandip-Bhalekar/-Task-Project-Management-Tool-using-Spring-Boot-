package com.taskmanager.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

public class MemberDto {

    @Data
    public static class Request {

        @NotBlank(message = "Name is required")
        private String name;

        @NotBlank(message = "Email is required")
        @Email(message = "Must be a valid email address")
        private String email;

        private String role;
    }

    @Data
    public static class Response {
        private Long id;
        private String name;
        private String email;
        private String role;
        private int assignedTasks;
        private LocalDateTime createdAt;
    }

    @Data
    public static class Summary {
        private Long id;
        private String name;
        private String email;
        private String role;
    }
}
