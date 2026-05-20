# AI Usage Documentation

## Model Used
Gemini (Advanced / Gemini 2.5 Pro)
*Note: The model was also utilized to help structure, refine, and clearly rephrase the prompts and responses recorded in this documentation for better readability and presentation.*

## Key Interactions

### 1. Understanding the Project Requirements

**Prompt:** "I've been given a homework assignment to build a RESTful backend API for a ticket management system called IssueFlow. The system needs to manage users, projects, tickets, comments, and several extended features like audit logs, dependencies, attachments, mentions, auto-escalation, and auto-assignment. Can you help me understand the full scope of what needs to be built and suggest an approach for tackling it?"

**Result:** Got a clear breakdown of all 16 features needed, understood the difference between core CRUD operations and extended features, and decided on an implementation order starting with the simplest entities first.

---

### 2. Project Architecture & Package Structure

**Prompt:** "I'm using Spring Boot 3 with Java 21 for this project. I want to follow clean architecture principles with proper separation of concerns. What package structure should I use? I'm thinking about having controllers handle HTTP, services handle business logic, and repositories handle data access. Should I also have a separate DTO layer for request validation?"

**Result:** Decided on the following package structure:
- `model/` — JPA entities (database tables) and enums
- `repository/` — Spring Data JPA interfaces for DB access
- `dto/` — Request DTOs with Jakarta validation annotations
- `service/` — Business logic layer
- `controller/` — REST endpoints

This gives clear separation where each layer has a single responsibility.

---

### 3. Database Schema Design

**Prompt:** "I need to design the database schema for the ticket management system. The main entities are: Users (with roles), Projects (with soft-delete), Tickets (with status lifecycle, priority, type, soft-delete, optimistic locking, and due dates), Comments (with optimistic locking), TicketDependencies, Attachments, AuditLogs, and Mentions. How should I define the JPA entities and what annotations do I need for relationships and constraints?"

**Result:** Created 8 entity classes with proper JPA annotations. Used `@Enumerated(EnumType.STRING)` for enums, `@Version` for optimistic locking, `@Column(unique = true)` for username/email uniqueness, and boolean flags for soft-delete. Decided against `@ManyToOne` relationships to keep entities simple and use ID references instead.

---

### 4. Ticket Status Lifecycle Enforcement

**Prompt:** "The requirements state that ticket status can only move forward: TODO → IN_PROGRESS → IN_REVIEW → DONE. Backward transitions must be rejected, and DONE tickets cannot be updated at all. What's the cleanest way to implement this validation in the service layer without making it overly complex?"

**Result:** Used an ordered list of statuses and compared indices. If the new status index is less than or equal to the current index, the transition is rejected. Added a separate check at the top of the update method that immediately rejects any update to a DONE ticket. This keeps the logic simple and readable.

---

### 5. Soft Delete Pattern

**Prompt:** "Projects and tickets need soft-delete — they should be hidden from normal queries but recoverable by admins. I'm debating between using a Hibernate `@Where` filter globally vs. handling it explicitly in repository queries. What are the tradeoffs and which approach is better for this project?"

**Result:** Chose explicit repository methods (`findByIsDeletedFalse`, `findByProjectIdAndIsDeletedFalse`) over global filters. This is more verbose but gives full control — we can easily query deleted records for the admin restore endpoints without fighting against a global filter. Added `isDeleted` boolean field to both Project and Ticket entities.

---

### 6. JWT Authentication Without Spring Security

**Prompt:** "I need JWT-based authentication with login, logout, and a /me endpoint. The requirements mention either a server-side deny-list or stateless expiry for logout. I don't want to add the full Spring Security dependency and deal with its complexity. Is there a simpler approach that still meets the requirements?"

**Result:** Implemented a lightweight auth system using Base64-encoded JSON payloads with expiration timestamps. Used an in-memory `HashSet` as a token deny-list for logout. The token contains userId, username, role, and expiration. Validation checks both expiry and deny-list membership. This is simple, functional, and meets all three endpoint requirements.

---

### 7. Audit Log Integration

**Prompt:** "The audit log needs to record all state-changing actions — both user-initiated and system-initiated (like auto-escalation and auto-assignment). How should I integrate the AuditLogService into the other services without creating tight coupling? Should I use events/listeners or direct calls?"

**Result:** Went with direct service calls for simplicity — each service method calls `auditLogService.log()` after performing its operation. The log method takes action, entityType, entityId, performedBy, and actor (USER or SYSTEM). For system actions like escalation, performedBy is null and actor is "SYSTEM". This is straightforward and easy to trace.

---

### 8. Auto-Escalation Scheduler

**Prompt:** "Tickets with a dueDate should be automatically escalated in priority when overdue. The escalation goes LOW → MEDIUM → HIGH → CRITICAL, and once CRITICAL it sets an isOverdue flag. This needs to run periodically. How do I implement a scheduled task in Spring Boot, and how do I ensure escalation is idempotent and doesn't conflict with manual priority changes?"

**Result:** Used `@EnableScheduling` on the main class and `@Scheduled(fixedRate = 60000)` on the escalation method. The logic: find all non-deleted, non-DONE tickets with a dueDate in the past, promote priority one level. CRITICAL tickets only get the isOverdue flag. Manual priority changes (via PATCH) reset isOverdue to false, so the next cycle re-evaluates from the new priority. Each escalation is logged with actor=SYSTEM.

---

### 9. Auto-Assignment by Workload

**Prompt:** "When a ticket is created without an assigneeId, the system should auto-assign it to the DEVELOPER with the fewest open (non-DONE) tickets in that project. Ties are broken by registration order. How should I calculate workload efficiently and where should I integrate this into the ticket creation flow?"

**Result:** Created `AutoAssignService` that queries all DEVELOPER users, counts their non-DONE tickets per project using streams, and selects the one with the lowest count (ties broken by user ID ascending, which corresponds to registration order). Integrated directly into `TicketService.create()` — if assigneeId is null, it calls the auto-assign logic and logs it as a SYSTEM action in the audit log.

---

### 10. @Mention Processing with Regex

**Prompt:** "When a user writes @username in a comment, I need to detect mentions, validate usernames exist (case-insensitive), persist the associations, and re-evaluate on comment update. What regex pattern should I use, and how should I handle the create/update lifecycle of mentions?"

**Result:** Used regex `@(\w+)` to extract usernames from comment content. On every create/update, the service first deletes all existing mentions for that comment, then re-processes the content to find current mentions. Username lookup is done via the existing `findByUsername` repository method. This "delete-and-recreate" approach is simple and handles both additions and removals correctly.

---

### 11. CSV Export/Import with Apache Commons CSV

**Prompt:** "I need to implement ticket export (GET returns CSV file) and import (POST accepts CSV, creates tickets in bulk with error reporting). The CSV must handle commas and quotes correctly. Apache Commons CSV is already in the pom.xml — how do I use it for both reading and writing?"

**Result:** For export: used `CSVPrinter` with a defined header, iterating over tickets and writing each as a record. Set response content-type to `text/csv`. For import: used `CSVParser` with header auto-detection, wrapped each row in a try-catch to collect errors per row. Returns a summary with created count, failed count, and error messages. Commons CSV handles quoting/escaping automatically.

---

### 12. Global Exception Handler

**Prompt:** "Right now when something goes wrong, the API returns a raw 500 error with a stack trace. The requirements say errors should be informative. How do I create a global exception handler in Spring Boot that catches different types of exceptions and returns proper JSON error responses with appropriate HTTP status codes?"

**Result:** Created a `@RestControllerAdvice` class with three handlers:
- `MethodArgumentNotValidException` → 400 with field-level validation errors
- `DataIntegrityViolationException` → 409 for duplicate key violations
- `RuntimeException` → 400 with the exception message

This covers validation errors, uniqueness violations, and business rule violations with clean JSON responses.

---

### 13. Optimistic Locking for Concurrent Updates

**Prompt:** "The requirements say that a ticket can't be updated simultaneously by two users, and two users can't edit a comment at the same time. How does optimistic locking work in JPA, and is adding @Version to the entity sufficient?"

**Result:** Added `@Version` field to both Ticket and Comment entities. JPA automatically includes `WHERE version = ?` in UPDATE statements. If two users load the same ticket, the first update succeeds and increments the version. The second update fails because the version no longer matches, throwing an `OptimisticLockException`. This is handled by the global exception handler and returns a conflict error.

---

### 14. Testing Strategy

**Prompt:** "I need to write tests that cover the key behaviors. Should I write unit tests with mocks, or integration tests that hit the actual database? The project has H2 configured for tests already?"

**Result:** Wrote integration tests using `@SpringBootTest` with H2 in-memory database. Tests cover: user CRUD, project soft-delete, ticket status lifecycle (forward-only, DONE immutability), comment creation, and auth login/failure. Used `@BeforeEach` to clean the database between tests. This approach tests the full stack (controller → service → repository → DB) without needing Docker.

---

### 15. Debugging: Port Already in Use

**Prompt:** "When I try to run the application I get 'Port 8080 was already in use'. How do I fix this?"

**Result:** The previous run was still occupying the port. Used `netstat -ano | findstr :8080` to find the PID, then killed it. As a temporary workaround during development, changed the port to 8081 in application.yaml, then reverted to 8080 before submission.

---

### 16. Debugging: Schema.sql Execution Error

**Prompt:** "The application fails to start with 'Failed to execute database script from resource schema.sql'. The file just has a comment in it. Why is Spring trying to run it?"

**Result:** Spring Boot's `sql.init.mode: always` was causing it to try executing the schema.sql file on every startup. Since we're using Hibernate's `ddl-auto: update` to manage tables automatically, changed `sql.init.mode` to `never` to disable script execution entirely.