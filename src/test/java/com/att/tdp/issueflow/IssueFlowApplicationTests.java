package com.att.tdp.issueflow;

import com.att.tdp.issueflow.model.*;
import com.att.tdp.issueflow.repository.*;
import com.att.tdp.issueflow.service.*;
import com.att.tdp.issueflow.dto.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class IssueFlowApplicationTests {

    @Autowired private UserService userService;
    @Autowired private ProjectService projectService;
    @Autowired private TicketService ticketService;
    @Autowired private CommentService commentService;
    @Autowired private AuthService authService;
    @Autowired private UserRepository userRepo;
    @Autowired private ProjectRepository projectRepo;
    @Autowired private TicketRepository ticketRepo;
    @Autowired private CommentRepository commentRepo;

    @BeforeEach
    void cleanup() {
        commentRepo.deleteAll();
        ticketRepo.deleteAll();
        projectRepo.deleteAll();
        userRepo.deleteAll();
    }

    // === USER TESTS ===

    @Test
    void createUser_success() {
        CreateUserRequest req = new CreateUserRequest();
        req.setUsername("testuser");
        req.setEmail("test@example.com");
        req.setFullName("Test User");
        req.setPassword("password");
        req.setRole(UserRole.DEVELOPER);

        User user = userService.create(req);

        assertNotNull(user.getId());
        assertEquals("testuser", user.getUsername());
        assertEquals("test@example.com", user.getEmail());
        assertEquals(UserRole.DEVELOPER, user.getRole());
    }

    @Test
    void getUser_notFound_throwsException() {
        assertThrows(RuntimeException.class, () -> userService.findById(999L));
    }

    @Test
    void updateUser_success() {
        User user = createTestUser("alice", "alice@test.com", UserRole.DEVELOPER);

        UpdateUserRequest req = new UpdateUserRequest();
        req.setFullName("Alice Updated");
        req.setRole(UserRole.ADMIN);

        User updated = userService.update(user.getId(), req);
        assertEquals("Alice Updated", updated.getFullName());
        assertEquals(UserRole.ADMIN, updated.getRole());
    }

    // === PROJECT TESTS ===

    @Test
    void createProject_success() {
        User owner = createTestUser("owner", "owner@test.com", UserRole.ADMIN);

        CreateProjectRequest req = new CreateProjectRequest();
        req.setName("Test Project");
        req.setDescription("A test project");
        req.setOwnerId(owner.getId());

        Project project = projectService.create(req);
        assertNotNull(project.getId());
        assertEquals("Test Project", project.getName());
    }

    @Test
    void softDeleteProject_hidesFromList() {
        User owner = createTestUser("owner2", "owner2@test.com", UserRole.ADMIN);
        CreateProjectRequest req = new CreateProjectRequest();
        req.setName("To Delete");
        req.setOwnerId(owner.getId());
        Project project = projectService.create(req);

        projectService.delete(project.getId());

        List<Project> active = projectService.findAll();
        assertTrue(active.stream().noneMatch(p -> p.getId().equals(project.getId())));

        List<Project> deleted = projectService.findDeleted();
        assertTrue(deleted.stream().anyMatch(p -> p.getId().equals(project.getId())));
    }

    // === TICKET TESTS ===

    @Test
    void createTicket_success() {
        User user = createTestUser("dev1", "dev1@test.com", UserRole.DEVELOPER);
        Project project = createTestProject("Proj1", user.getId());

        CreateTicketRequest req = new CreateTicketRequest();
        req.setTitle("Bug fix");
        req.setDescription("Fix the bug");
        req.setPriority(TicketPriority.HIGH);
        req.setType(TicketType.BUG);
        req.setProjectId(project.getId());
        req.setAssigneeId(user.getId());

        Ticket ticket = ticketService.create(req);
        assertNotNull(ticket.getId());
        assertEquals(TicketStatus.TODO, ticket.getStatus());
    }

    @Test
    void updateTicketStatus_forwardOnly() {
        Ticket ticket = createTestTicket();

        // TODO -> IN_PROGRESS: OK
        UpdateTicketRequest req = new UpdateTicketRequest();
        req.setStatus(TicketStatus.IN_PROGRESS);
        Ticket updated = ticketService.update(ticket.getId(), req);
        assertEquals(TicketStatus.IN_PROGRESS, updated.getStatus());

        // IN_PROGRESS -> TODO: FAIL (backward)
        UpdateTicketRequest backReq = new UpdateTicketRequest();
        backReq.setStatus(TicketStatus.TODO);
        assertThrows(RuntimeException.class, () -> ticketService.update(ticket.getId(), backReq));
    }

    @Test
    void updateTicket_doneCannotBeUpdated() {
        Ticket ticket = createTestTicket();

        // Move to DONE
        UpdateTicketRequest req1 = new UpdateTicketRequest();
        req1.setStatus(TicketStatus.IN_PROGRESS);
        ticketService.update(ticket.getId(), req1);

        UpdateTicketRequest req2 = new UpdateTicketRequest();
        req2.setStatus(TicketStatus.IN_REVIEW);
        ticketService.update(ticket.getId(), req2);

        UpdateTicketRequest req3 = new UpdateTicketRequest();
        req3.setStatus(TicketStatus.DONE);
        ticketService.update(ticket.getId(), req3);

        // Try to update DONE ticket
        UpdateTicketRequest req4 = new UpdateTicketRequest();
        req4.setTitle("New title");
        assertThrows(RuntimeException.class, () -> ticketService.update(ticket.getId(), req4));
    }

    // === COMMENT TESTS ===

    @Test
    void createComment_success() {
        Ticket ticket = createTestTicket();

        CreateCommentRequest req = new CreateCommentRequest();
        req.setAuthorId(1L);
        req.setContent("This is a comment");

        Comment comment = commentService.create(ticket.getId(), req);
        assertNotNull(comment.getId());
        assertEquals("This is a comment", comment.getContent());
    }

    // === AUTH TESTS ===

    @Test
    void login_success() {
        createTestUser("authuser", "auth@test.com", UserRole.DEVELOPER);

        var result = authService.login("authuser", "password");
        assertNotNull(result.get("accessToken"));
        assertEquals("Bearer", result.get("tokenType"));
    }

    @Test
    void login_wrongPassword_throws() {
        createTestUser("authuser2", "auth2@test.com", UserRole.DEVELOPER);
        assertThrows(RuntimeException.class, () -> authService.login("authuser2", "wrong"));
    }

    // === HELPER METHODS ===

    private User createTestUser(String username, String email, UserRole role) {
        CreateUserRequest req = new CreateUserRequest();
        req.setUsername(username);
        req.setEmail(email);
        req.setFullName("Test " + username);
        req.setPassword("password");
        req.setRole(role);
        return userService.create(req);
    }

    private Project createTestProject(String name, Long ownerId) {
        CreateProjectRequest req = new CreateProjectRequest();
        req.setName(name);
        req.setDescription("Test project");
        req.setOwnerId(ownerId);
        return projectService.create(req);
    }

    private Ticket createTestTicket() {
        User user = createTestUser("ticketuser" + System.nanoTime(), "ticket" + System.nanoTime() + "@test.com", UserRole.DEVELOPER);
        Project project = createTestProject("TicketProj" + System.nanoTime(), user.getId());

        CreateTicketRequest req = new CreateTicketRequest();
        req.setTitle("Test ticket");
        req.setPriority(TicketPriority.MEDIUM);
        req.setType(TicketType.FEATURE);
        req.setProjectId(project.getId());
        req.setAssigneeId(user.getId());
        return ticketService.create(req);
    }
}
