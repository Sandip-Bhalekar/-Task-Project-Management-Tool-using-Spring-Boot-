package com.taskmanager;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TaskManagerApplicationTests {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    // ─────────────────────────────────────────────────────────────────────
    // MEMBER TESTS
    // ─────────────────────────────────────────────────────────────────────

    @Test @Order(1)
    void createMember_success() throws Exception {
        mvc.perform(post("/api/members")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of(
                        "name", "Alice", "email", "alice@test.com", "role", "Developer"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(jsonPath("$.email").value("alice@test.com"));
    }

    @Test @Order(2)
    void createMember_duplicateEmail_returns400() throws Exception {
        String body = mapper.writeValueAsString(
                Map.of("name", "Alice", "email", "dup@test.com", "role", "Dev"));

        mvc.perform(post("/api/members").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/members").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(3)
    void createMember_missingName_returns400() throws Exception {
        mvc.perform(post("/api/members")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of("email", "x@test.com"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.name").exists());
    }

    @Test @Order(4)
    void getMember_notFound_returns404() throws Exception {
        mvc.perform(get("/api/members/9999"))
                .andExpect(status().isNotFound());
    }

    @Test @Order(5)
    void updateAndDeleteMember() throws Exception {
        // create
        String resp = mvc.perform(post("/api/members")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of("name", "Bob", "email", "bob@test.com"))))
                .andReturn().getResponse().getContentAsString();
        Long id = mapper.readTree(resp).get("id").asLong();

        // update
        mvc.perform(put("/api/members/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of("name", "Bobby", "email", "bob@test.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Bobby"));

        // delete
        mvc.perform(delete("/api/members/" + id))
                .andExpect(status().isNoContent());

        // verify gone
        mvc.perform(get("/api/members/" + id))
                .andExpect(status().isNotFound());
    }

    // ─────────────────────────────────────────────────────────────────────
    // PROJECT TESTS
    // ─────────────────────────────────────────────────────────────────────

    @Test @Order(6)
    void createProject_success() throws Exception {
        mvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of(
                        "name", "Website Redesign",
                        "description", "Q2 project",
                        "deadline", "2025-12-31"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.completionPercentage").value(0));
    }

    @Test @Order(7)
    void createProject_missingName_returns400() throws Exception {
        mvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(8)
    void filterProjectsByStatus() throws Exception {
        mvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of("name", "P1", "status", "ACTIVE"))));
        mvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of("name", "P2", "status", "ON_HOLD"))));

        mvc.perform(get("/api/projects?status=ON_HOLD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].status").value("ON_HOLD"));
    }

    // ─────────────────────────────────────────────────────────────────────
    // TASK TESTS
    // ─────────────────────────────────────────────────────────────────────

    private Long createMemberAndProject() throws Exception {
        mvc.perform(post("/api/members")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of("name", "Alice", "email", "alice@test.com"))))
                .andReturn();

        String proj = mvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of("name", "Test Project"))))
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(proj).get("id").asLong();
    }

    @Test @Order(9)
    void createTask_success() throws Exception {
        Long projectId = createMemberAndProject();

        mvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of(
                        "title", "Fix login bug",
                        "priority", "HIGH",
                        "projectId", projectId,
                        "assigneeId", 1,
                        "deadline", "2025-12-01"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Fix login bug"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.status").value("TODO"))
                .andExpect(jsonPath("$.project.id").value(projectId))
                .andExpect(jsonPath("$.assignee.name").value("Alice"));
    }

    @Test @Order(10)
    void filterTasksByStatus() throws Exception {
        Long projectId = createMemberAndProject();
        String taskBody = mapper.writeValueAsString(Map.of(
                "title", "Task A", "projectId", projectId, "status", "IN_PROGRESS"));

        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content(taskBody));

        mvc.perform(get("/api/tasks?status=IN_PROGRESS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("IN_PROGRESS"));
    }

    @Test @Order(11)
    void filterTasksByPriority() throws Exception {
        Long projectId = createMemberAndProject();
        mvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of(
                        "title", "Critical Task", "projectId", projectId, "priority", "CRITICAL"))));

        mvc.perform(get("/api/tasks?priority=CRITICAL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].priority").value("CRITICAL"));
    }

    @Test @Order(12)
    void filterTasksByProject() throws Exception {
        Long projectId = createMemberAndProject();
        mvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of("title", "Task for project", "projectId", projectId))));

        mvc.perform(get("/api/tasks?projectId=" + projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test @Order(13)
    void updateTask_changeStatus() throws Exception {
        Long projectId = createMemberAndProject();
        String taskResp = mvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of("title", "My Task", "projectId", projectId))))
                .andReturn().getResponse().getContentAsString();
        Long taskId = mapper.readTree(taskResp).get("id").asLong();

        mvc.perform(put("/api/tasks/" + taskId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of(
                        "title", "My Task", "projectId", projectId, "status", "DONE"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"));
    }

    @Test @Order(14)
    void deleteTask_success() throws Exception {
        Long projectId = createMemberAndProject();
        String taskResp = mvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of("title", "Delete Me", "projectId", projectId))))
                .andReturn().getResponse().getContentAsString();
        Long taskId = mapper.readTree(taskResp).get("id").asLong();

        mvc.perform(delete("/api/tasks/" + taskId)).andExpect(status().isNoContent());
        mvc.perform(get("/api/tasks/" + taskId)).andExpect(status().isNotFound());
    }

    @Test @Order(15)
    void projectCompletionPercentage_updatesWithTasks() throws Exception {
        Long projectId = createMemberAndProject();

        // Add 2 tasks — mark one DONE
        for (int i = 1; i <= 2; i++) {
            mvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of(
                        "title", "Task " + i,
                        "projectId", projectId,
                        "status", i == 1 ? "DONE" : "TODO"))));
        }

        mvc.perform(get("/api/projects/" + projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalTasks").value(2))
                .andExpect(jsonPath("$.completedTasks").value(1))
                .andExpect(jsonPath("$.completionPercentage").value(50));
    }
}
