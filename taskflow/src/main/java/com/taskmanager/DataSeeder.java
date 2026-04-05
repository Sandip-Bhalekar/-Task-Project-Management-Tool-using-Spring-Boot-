package com.taskmanager;

import com.taskmanager.enums.Priority;
import com.taskmanager.enums.ProjectStatus;
import com.taskmanager.enums.TaskStatus;
import com.taskmanager.model.Member;
import com.taskmanager.model.Project;
import com.taskmanager.model.Task;
import com.taskmanager.repository.MemberRepository;
import com.taskmanager.repository.ProjectRepository;
import com.taskmanager.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final MemberRepository memberRepository;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;

    @Override
    public void run(String... args) {
        log.info("🌱 Seeding demo data...");

        // --- Members ---
        Member alice = memberRepository.save(Member.builder()
                .name("Alice Johnson").email("alice@example.com").role("Developer").build());
        Member bob = memberRepository.save(Member.builder()
                .name("Bob Smith").email("bob@example.com").role("Designer").build());
        Member carol = memberRepository.save(Member.builder()
                .name("Carol White").email("carol@example.com").role("Project Manager").build());

        // --- Projects ---
        Project websiteProject = projectRepository.save(Project.builder()
                .name("Website Redesign")
                .description("Complete overhaul of company website for Q2 launch")
                .status(ProjectStatus.ACTIVE)
                .deadline(LocalDate.now().plusMonths(2))
                .build());

        Project mobileApp = projectRepository.save(Project.builder()
                .name("Mobile App v2")
                .description("New features and performance improvements")
                .status(ProjectStatus.ACTIVE)
                .deadline(LocalDate.now().plusMonths(4))
                .build());

        // --- Tasks for Website Redesign ---
        taskRepository.save(Task.builder()
                .title("Design homepage mockup")
                .description("Create Figma mockup for the new homepage")
                .priority(Priority.HIGH)
                .status(TaskStatus.DONE)
                .deadline(LocalDate.now().minusDays(5))
                .project(websiteProject)
                .assignee(bob)
                .build());

        taskRepository.save(Task.builder()
                .title("Implement navbar component")
                .description("Build responsive navbar in React")
                .priority(Priority.HIGH)
                .status(TaskStatus.IN_PROGRESS)
                .deadline(LocalDate.now().plusDays(3))
                .project(websiteProject)
                .assignee(alice)
                .build());

        taskRepository.save(Task.builder()
                .title("Write unit tests for API")
                .description("Cover all service layer methods")
                .priority(Priority.MEDIUM)
                .status(TaskStatus.TODO)
                .deadline(LocalDate.now().plusDays(10))
                .project(websiteProject)
                .assignee(alice)
                .build());

        taskRepository.save(Task.builder()
                .title("Set up CI/CD pipeline")
                .description("GitHub Actions workflow for staging and production")
                .priority(Priority.CRITICAL)
                .status(TaskStatus.TODO)
                .deadline(LocalDate.now().plusDays(7))
                .project(websiteProject)
                .assignee(carol)
                .build());

        // --- Tasks for Mobile App ---
        taskRepository.save(Task.builder()
                .title("Implement push notifications")
                .description("Firebase Cloud Messaging integration")
                .priority(Priority.HIGH)
                .status(TaskStatus.IN_PROGRESS)
                .deadline(LocalDate.now().plusDays(14))
                .project(mobileApp)
                .assignee(alice)
                .build());

        taskRepository.save(Task.builder()
                .title("Redesign onboarding screens")
                .description("Improve first-time user experience")
                .priority(Priority.MEDIUM)
                .status(TaskStatus.TODO)
                .deadline(LocalDate.now().plusDays(20))
                .project(mobileApp)
                .assignee(bob)
                .build());

        taskRepository.save(Task.builder()
                .title("Fix login crash on Android 12")
                .description("Reproduce and fix the reported crash on startup")
                .priority(Priority.CRITICAL)
                .status(TaskStatus.IN_REVIEW)
                .deadline(LocalDate.now().plusDays(2))
                .project(mobileApp)
                .assignee(alice)
                .build());

        log.info("✅ Demo data seeded: 3 members, 2 projects, 7 tasks");
        log.info("🔗 API Base URL  : http://localhost:8080/api");
        log.info("🗄️  H2 Console   : http://localhost:8080/h2-console  (JDBC URL: jdbc:h2:mem:taskdb)");
    }
}
