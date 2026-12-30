# Nexora --- Backend Implementation Specification

> **Purpose:** This document is the implementation contract for the
> Nexora backend. Use it as the source of truth when implementing the
> backend. Build a secure, maintainable modular monolith with clear
> separation between HTTP controllers, application services,
> repositories, domain models, validation/DTOs, and infrastructure.
>
> **Required stack:** Java 25+, Spring Boot, PostgreSQL, Spring Data JPA/Hibernate,
> Flyway database migrations, Spring Security, JWT access tokens with rotating
> refresh tokens, Jakarta Bean Validation for request/response DTOs,
> Spring WebSocket with STOMP for real-time communication, JUnit 5 and Testcontainers.
>
> **Important structure decision:** application modules live directly
> under `backend/`. Do not create a nested application package directory such as `backend/orbit/`; keep the Java source tree directly under `backend/src/main/java/`.

------------------------------------------------------------------------

## 1. Product and backend goals

Nexora is a team and project management application combining:

1.  Project and issue management (Jira-like).
2.  Team collaboration and messaging (Slack-like).
3.  Real-time notifications and activity.
4.  Workspaces, projects, memberships, and scoped permissions.
5.  File attachments on tickets and comments.

The backend must provide a stable API for a React + TypeScript +
Tailwind CSS frontend. It must support multiple workspaces and projects,
enforce authorization on every protected operation, and keep data
isolated between workspaces.

### 1.1 Core quality requirements

-   Secure by default: deny access unless an explicit permission grants
    it.
-   Workspace isolation: a user must never access another workspace's
    data by guessing IDs.
-   Transactional business operations: related database changes succeed
    or fail together.
-   Predictable API errors and validation messages.
-   Pagination for all potentially large collections.
-   Consistent timestamps stored in UTC.
-   UUID identifiers for externally exposed entities.
-   Database constraints in addition to application validation.
-   Real-time events must follow the same authorization rules as REST
    endpoints.
-   File metadata belongs in PostgreSQL; file bytes belong in a storage
    service.
-   Avoid putting business rules in Spring MVC controller methods or JPA
    entity lifecycle callbacks.
-   Prefer explicit service methods and small, testable classes over a
    large generic framework.

------------------------------------------------------------------------

## 2. Technology and dependencies

### 2.1 Runtime and platform

- Java 25 or newer LTS.
- Spring Boot 3.x (use the latest compatible stable patch release when implementation begins).
- Spring MVC for REST APIs and Spring WebSocket with STOMP for real-time communication.
- PostgreSQL 15+ (or a currently supported PostgreSQL release).
- Spring Data JPA with Hibernate for persistence; use explicit JPQL/Criteria/native SQL only where justified.
- Flyway for versioned database migrations. Do not mix Flyway and Hibernate schema-generation in production.
- Maven Wrapper (`mvnw`) for reproducible builds; Gradle is acceptable only if the repository already standardizes on it.
- Spring Security for authentication, authorization, security headers, and request protection.
- Redis is optional for distributed rate limiting, presence coordination, WebSocket broker scaling, and background coordination.
- S3-compatible object storage or private local storage for attachment bytes.

### 2.2 Recommended Java dependencies

Use compatible versions managed by the Spring Boot dependency BOM and commit the Maven/Gradle lock-equivalent build configuration.

- `spring-boot-starter-web`
- `spring-boot-starter-validation`
- `spring-boot-starter-data-jpa`
- `spring-boot-starter-security`
- `spring-boot-starter-websocket`
- `spring-boot-starter-actuator` (expose only safe health/metrics endpoints)
- PostgreSQL JDBC driver (`org.postgresql:postgresql`)
- Flyway core and the PostgreSQL Flyway database module required by the chosen Flyway version
- A maintained JWT library such as Spring Security OAuth2 Resource Server with a supported JWT implementation; avoid custom cryptography
- `spring-boot-starter-test`, JUnit 5, Mockito, and Testcontainers PostgreSQL
- `spring-security-test`
- `springdoc-openapi` if interactive API documentation is desired
- AWS SDK v2 S3 module only when using S3-compatible storage
- Redis starter only when Redis-backed features are enabled
- Apache Tika (or equivalent) for server-side content-type detection where appropriate

Use Jakarta Bean Validation for DTO validation. Use records for immutable request/response DTOs where practical. Prefer Java records/value objects and constructor injection. Do not add Lombok unless the team explicitly prefers it; the code must remain easy to understand without generated boilerplate.

Do not add dependencies without a concrete use case. Keep secrets in environment variables or a secret manager.

------------------------------------------------------------------------

## 3. Architecture

Use a **modular monolith**: one deployable Spring Boot application, organized by feature and technical responsibility. Avoid microservices at this stage.

### 3.1 Required directory structure

```text
backend/
├── pom.xml
├── mvnw
├── mvnw.cmd
├── .mvn/
├── src/
│   ├── main/
│   │   ├── java/com/yourcompany/nexora/
│   │   │   ├── NexoraApplication.java
│   │   │   ├── config/                 # Spring configuration and bean wiring
│   │   │   ├── controllers/            # REST controllers; HTTP boundary only
│   │   │   ├── services/               # use cases, business rules, transactions
│   │   │   ├── repositories/           # Spring Data JPA repositories and query adapters
│   │   │   ├── models/                 # JPA entities and enums
│   │   │   ├── dto/                    # request/response records and validation
│   │   │   ├── security/               # authentication, authorization, token support
│   │   │   ├── websocket/              # STOMP endpoints, event handlers, publishers
│   │   │   ├── storage/                # local/S3 storage adapters
│   │   │   ├── exceptions/             # domain exceptions and API error mapping
│   │   │   └── utils/
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       ├── application-test.yml
│   │       └── db/migration/           # Flyway SQL migrations
│   └── test/
│       ├── java/com/yourcompany/nexora/
│       │   ├── unit/
│       │   ├── integration/
│       │   ├── api/
│       │   └── websocket/
│       └── resources/application-test.yml
├── scripts/
├── .env.example
├── Dockerfile
└── README.md
```

Keep the root Java package consistent with the Maven group and component scan. The application must live directly in the backend project; do not introduce a second nested application repository/package directory. Feature packages may be introduced beneath the root package as the codebase grows, while preserving the controller/service/repository boundaries.

Suggested class naming: `TicketController`, `TicketService`, `TicketRepository`, `TicketEntity`, `CreateTicketRequest`, and `TicketResponse`. Use interfaces for repositories and external adapters; do not create interfaces for every service automatically.

### 3.2 Dependency direction

```text
Spring MVC Controller -> Application Service -> Repository -> JPA/Hibernate -> PostgreSQL
                                      |-> Storage adapter
                                      |-> Notification/Activity service
                                      |-> WebSocket event publisher

DTOs: validate incoming data and define outgoing API contracts.
Security: Spring Security filters, method security, and policy services protect controllers/services.
Entities: persistence mapping only; no HTTP behavior or event broadcasting.
```

Rules:
- Controllers must not contain persistence queries or business workflows.
- Repositories must not decide business permissions.
- Services must not depend on servlet request/response objects.
- DTOs must not execute database writes.
- JPA entities must not publish WebSocket events or call services.
- Use constructor injection; avoid field injection and service-locator patterns.
- Put transaction boundaries on service use cases with `@Transactional`; use `@Transactional(readOnly = true)` for read-only operations where useful.
- Publish real-time events only after a successful transaction commit, using transaction synchronization or a transactional outbox for reliable delivery.

------------------------------------------------------------------------

## 4. Application lifecycle and configuration

### 4.1 Spring Boot application entry point

`NexoraApplication.java` must contain the `@SpringBootApplication` entry point. Use Spring Boot auto-configuration and explicit `@Configuration` classes for security, WebSocket, storage, and other infrastructure.

Responsibilities:
1. Load configuration from `application.yml`, environment-specific profiles, and environment variables.
2. Configure the PostgreSQL `DataSource`, JPA/Hibernate, and Flyway.
3. Configure Spring Security, authentication, CORS, and request limits.
4. Register controllers, services, repositories, and WebSocket/STOMP configuration through component scanning and explicit bean configuration.
5. Register centralized exception handling with `@RestControllerAdvice`.
6. Configure structured logging and safe Actuator health endpoints.

Do not perform database writes, create network connections, or start custom background workers in static initializers or constructors.

### 4.2 Environments

Support Spring profiles: `dev`, `test`, and `prod`.

Important environment variables (map these through `application.yml`):

```dotenv
SPRING_PROFILES_ACTIVE=dev
APP_SECRET=replace-me
JWT_SECRET=replace-me-with-a-strong-secret
SPRING_DATASOURCE_URL=jdbc:postgresql://db:5432/nexora
SPRING_DATASOURCE_USERNAME=nexora
SPRING_DATASOURCE_PASSWORD=replace-me
FRONTEND_ORIGIN=http://localhost:5173
ACCESS_TOKEN_MINUTES=15
REFRESH_TOKEN_DAYS=30
UPLOAD_MAX_BYTES=10485760
UPLOAD_STORAGE=local
LOCAL_UPLOAD_ROOT=./var/uploads
S3_BUCKET=
S3_REGION=
REDIS_URL=
LOG_LEVEL=INFO
```

Production must fail fast if secrets are missing or weak. Never commit `.env` or production credentials. Configure `spring.servlet.multipart.max-file-size` and `spring.servlet.multipart.max-request-size` consistently with the per-file and request-level attachment policy; service validation remains mandatory.

### 4.3 Health checks

- `GET /api/health/live`: process is alive (or map an appropriately secured Actuator liveness endpoint).
- `GET /api/health/ready`: database and required dependencies are reachable.
- Do not expose secrets, SQL details, stack traces, or infrastructure credentials in health responses.

------------------------------------------------------------------------

## 5. Domain model and relationships

Use UUID primary keys for entities. Use `created_at` and `updated_at`
consistently where applicable. Store timestamps as timezone-aware UTC
values. Use explicit foreign keys and indexes.

### 5.1 User

Fields: - `id: UUID` - `email: String(320)`, normalized lowercase,
unique - `password_hash: String` - `display_name: String(120)` -
`avatar_key: String | null` - `bio: String | null` -
`timezone: String` - `is_active: Boolean` -
`email_verified_at: DateTime | null` - `last_seen_at: DateTime | null` -
`created_at`, `updated_at`

Do not put workspace or project role directly on User. A user can have
different roles in different workspaces and projects.

### 5.2 Workspace

Fields: - `id` - `name` - `slug` (unique) - `description` -
`avatar_key` - `created_by_id` - `created_at`, `updated_at`

A workspace is the primary tenant boundary.

### 5.3 WorkspaceMember

Fields: - `id` - `workspace_id` - `user_id` - `role` - `status` (ACTIVE,
INVITED, SUSPENDED) - `joined_at` - `created_at`, `updated_at`

Unique constraint: `(workspace_id, user_id)`.

Workspace roles: - `OWNER` - `ADMIN` - `MEMBER` - `GUEST`

Exactly one active owner should exist per workspace unless an
ownership-transfer transaction is in progress. Ownership transfer must
be atomic.

### 5.4 Project

Fields: - `id` - `workspace_id` - `name` - `key` (e.g. `ORB`; unique
within workspace) - `description` - `icon` - `color` - `visibility`
(WORKSPACE, PRIVATE) - `status` (ACTIVE, ARCHIVED) - `created_by_id` -
`created_at`, `updated_at`

Unique constraint: `(workspace_id, key)`.

Project key is used to generate human-readable ticket keys.

### 5.5 ProjectMember

Fields: - `id` - `project_id` - `user_id` - `role` - `joined_at` -
`created_at`, `updated_at`

Unique constraint: `(project_id, user_id)`.

Project roles: - `PROJECT_ADMIN` - `PROJECT_MANAGER` - `DEVELOPER` -
`VIEWER`

A project membership must not point to a user who is not an active
member of the owning workspace, except through a controlled invitation
flow.

### 5.6 Ticket

Fields: - `id: UUID` - `project_id` - `ticket_number: Integer` -
`key: String` (e.g. `ORB-101`, immutable after creation unless
project-key migration is explicitly implemented) -
`title: String(200)` - `description: Text` (Markdown source; sanitize
rendered output on the client/server boundary) - `type: Enum` (TASK,
BUG, STORY, EPIC) - `priority: Enum` (LOW, MEDIUM, HIGH, URGENT) -
`status: Enum` (BACKLOG, TODO, IN_PROGRESS, IN_REVIEW, DONE) -
`assignee_id: UUID | null` - `reporter_id: UUID` -
`parent_ticket_id: UUID | null` - `story_points: Integer | null` -
`start_date: Date | null` - `due_date: Date | null` -
`position: Decimal/Integer` for ordering within a board column -
`is_archived: Boolean` - `created_at`, `updated_at`, `completed_at`

Constraints: - Unique `(project_id, ticket_number)`. - Unique `key`. -
Story points must be null or a non-negative allowed value. - Due date
cannot precede start date when both are set. - Parent ticket must belong
to the same project and must not create a hierarchy cycle. - Reporter
must be an eligible project member or an authorized workspace
administrator. - Assignee must be a project member with a role that can
be assigned work; Viewer cannot be assigned by default.

Ticket number generation must be concurrency-safe. Use a project counter
row with `SELECT ... FOR UPDATE`, or a dedicated sequence/counter
mechanism inside a transaction. Never calculate `MAX(ticket_number) + 1`
without locking.

### 5.7 Ticket comments

`TicketComment`: - `id` - `ticket_id` - `author_id` - `body`
(Markdown) - `parent_comment_id` (nullable, if threaded replies are
supported) - `edited_at` - `deleted_at` (soft delete where needed) -
`created_at`, `updated_at`

Comments must be visible only to users with access to the parent ticket.
Mentions should create notifications after validating mentioned users'
access.

### 5.8 Ticket attachments

Attachments are first-class entities and must support images, documents,
and videos.

`TicketAttachment` fields: - `id: UUID` - `ticket_id: UUID` -
`uploaded_by_id: UUID` - `original_filename: String(255)` -
`storage_key: String(512)` (opaque internal key; never expose local
filesystem paths) - `content_type: String(150)` (detected/verified MIME
type) - `file_extension: String(20)` - `file_size: BigInteger` -
`checksum_sha256: String(64)`, optional but recommended - `created_at` -
`deleted_at`, nullable (soft-delete or deletion audit policy)

**Hard upload limit: 10 MiB (10,485,760 bytes) per file.** Enforce the
limit in Spring multipart configuration and again in `AttachmentService`.
The frontend limit is only a usability aid.

Recommended allowed formats (configure through a central allowlist): -
Images: `.png`, `.jpg`, `.jpeg`, `.gif`, `.webp` - Documents: `.pdf`,
`.doc`, `.docx`, `.xls`, `.xlsx`, `.ppt`, `.pptx`, `.txt`, `.csv` -
Videos: `.mp4`, `.webm`, `.mov`

Do not trust the extension or browser-provided `Content-Type`. Detect
file content where possible, validate extension/MIME pairing, reject
mismatches, and reject executable or active content. SVG should be
excluded by default because it can contain active content; if later
supported, sanitize it and serve it with strict headers.

Multiple attachments per ticket are allowed. Apply a configurable count
limit (recommended initial limit: 20 files per ticket) and optional
aggregate ticket storage quota. The only hard user-facing file-size
requirement is 10 MB per file.

For comments, support attachments through a separate `CommentAttachment`
table or a generalized attachment relation with exactly one parent
(`ticket_id` XOR `comment_id`). Do not use ambiguous nullable foreign
keys without a database check constraint. If the first release only
attaches files to tickets, keep the schema ticket-specific and add
comment attachments in a later migration.

### 5.9 Board and columns

`Board`: - `id` - `project_id` - `name` - `is_default` - `created_at`,
`updated_at`

`BoardColumn`: - `id` - `board_id` - `name` - `status` (maps to ticket
status; if custom statuses are planned, create a dedicated workflow
status table instead) - `position` - `wip_limit`, nullable -
`created_at`, `updated_at`

For the first version, one default board per project is sufficient. Keep
status mapping explicit. Do not silently allow arbitrary client-provided
status strings.

### 5.10 Messaging

`Channel`: - `id` - `workspace_id` - `project_id` nullable - `name` -
`description` - `visibility` (PUBLIC, PRIVATE) - `created_by_id` -
`created_at`, `updated_at`

`ChannelMember`: - `id` - `channel_id` - `user_id` - `role` (MEMBER,
MODERATOR) - `joined_at` - Unique `(channel_id, user_id)`.

`Conversation`: - `id` - `workspace_id` - `type` (DIRECT, GROUP) -
`created_by_id` - `created_at`, `updated_at`

`ConversationMember`: - `conversation_id` - `user_id` -
`last_read_message_id` - `joined_at`

`Message`: - `id` - `channel_id` nullable - `conversation_id` nullable -
`sender_id` - `body` - `edited_at` - `deleted_at` - `created_at`,
`updated_at`

Database check constraint: exactly one of `channel_id` and
`conversation_id` is non-null.

Message attachments may reuse storage infrastructure but must have their
own ownership relation and permission checks. Do not assume ticket
attachment access rules apply to message files.

### 5.11 Notifications and activity

`Notification`: - `id` - `recipient_id` - `actor_id` nullable - `type` -
`entity_type` - `entity_id` - `title` - `body` - `read_at` -
`created_at`

Notifications are user-facing, persistent, and individually readable.

`ActivityLog`: - `id` - `workspace_id` - `project_id` nullable -
`actor_id` - `entity_type` - `entity_id` - `action` - `metadata` JSONB
(avoid secrets and sensitive content) - `created_at`

Activity logs are audit/history records, not a substitute for
notifications. Never allow users to modify audit records through normal
APIs.

### 5.12 Invitations

`Invitation`: - `id` - `workspace_id` - `email` - `token_hash` -
`workspace_role` - `project_id` nullable - `project_role` nullable -
`invited_by_id` - `expires_at` - `accepted_at` - `revoked_at` -
`created_at`

Store only a hash of the invitation token. Enforce expiry, single use,
and email matching.

------------------------------------------------------------------------

## 6. Roles, permissions, and authorization

Authorization is mandatory on every controller and service operation.
Hiding buttons in React is not security.

### 6.1 Workspace role defaults

  Capability                   Owner   Admin                       Member     Guest
  -------------------------- ------- ------- ---------------------------- ---------
  Edit workspace settings        Yes     Yes                           No        No
  Manage workspace members       Yes     Yes                           No        No
  Transfer ownership             Yes      No                           No        No
  Create projects                Yes     Yes   configurable (default yes)        No
  View workspace directory       Yes     Yes                          Yes   limited
  Delete workspace               Yes      No                           No        No

### 6.2 Project role defaults

  Capability                   Project Admin   Project Manager              Developer   Viewer
  -------------------------- --------------- ----------------- ---------------------- --------
  View project and tickets               Yes               Yes                    Yes      Yes
  Create tickets                         Yes               Yes                    Yes       No
  Edit ticket fields                     Yes               Yes   Yes (policy-limited)       No
  Change status                          Yes               Yes                    Yes       No
  Assign tickets                         Yes               Yes           configurable       No
  Delete tickets                         Yes      configurable                     No       No
  Manage project settings                Yes                No                     No       No
  Manage project members                 Yes      configurable                     No       No
  Configure board/workflow               Yes               Yes                     No       No

**Ticket creation rule:** Project Admin, Project Manager, and Developer
can create tickets. Viewer cannot. Workspace Owner and Admin have an
administrative override across workspace projects, subject to project
visibility and explicit access policy. A Guest cannot create tickets by
default. A guest may be granted a specific project role only through an
explicit invitation/membership policy; do not infer permissions from the
word Guest.

### 6.3 Permission service

Implement a centralized `AuthorizationService` or `PermissionService`
with named checks, for example:

-   `can_view_workspace(user, workspace)`
-   `can_manage_workspace_members(user, workspace)`
-   `can_view_project(user, project)`
-   `can_create_ticket(user, project)`
-   `can_edit_ticket(user, ticket, fields=None)`
-   `can_change_ticket_status(user, ticket)`
-   `can_assign_ticket(user, ticket)`
-   `can_delete_ticket(user, ticket)`
-   `can_upload_ticket_attachment(user, ticket)`
-   `can_download_attachment(user, attachment)`
-   `can_delete_attachment(user, attachment)`
-   `can_post_message(user, channel_or_conversation)`

Do not scatter role string comparisons across route functions.
Permission methods should account for workspace role, project
membership, resource visibility, and resource state.

### 6.4 Workspace isolation

Every repository query for workspace-owned data must include
workspace/project scope. Avoid fetching an entity globally by UUID and
checking access later if the query can be scoped at retrieval time.

Return 404 for inaccessible resources when appropriate to avoid leaking
their existence. Use 403 where the user is known to have resource
visibility but lacks a specific action permission.

------------------------------------------------------------------------

## 7. Authentication and account security

### 7.1 Registration and login

-   Normalize email to lowercase and trim whitespace.
-   Validate email.
-   Enforce password policy (minimum 12 characters recommended; allow
    password managers and long passphrases).
-   Hash passwords with Argon2id where available, or Spring Security password encoders (Argon2id or BCrypt).
-   Never log passwords, tokens, or reset links.
-   Return generic login failure messages to reduce account enumeration.

### 7.2 Token model

Recommended: - Short-lived access token (10--15 minutes). - Long-lived
refresh token (e.g. 30 days), stored hashed in `RefreshToken`. - Refresh
token rotation on every refresh. - Detect reuse of a previously rotated
token and revoke the token family. - Revoke on logout and password
change. - Store refresh token in a Secure, HttpOnly cookie where
deployment architecture permits. - If cookie-based refresh is used,
implement CSRF protection and strict SameSite policy. - Access token may
be held in frontend memory; avoid localStorage for long-lived secrets.

`RefreshToken` fields: - `id` - `user_id` - `token_hash` - `family_id` -
`expires_at` - `revoked_at` - `replaced_by_id` - `created_at` -
`last_used_at`

### 7.3 Auth endpoints

``` http
POST /api/auth/register
POST /api/auth/login
POST /api/auth/refresh
POST /api/auth/logout
POST /api/auth/logout-all
POST /api/auth/forgot-password
POST /api/auth/reset-password
POST /api/auth/verify-email
GET  /api/auth/me
```

Password reset tokens must be random, short-lived, single-use, and
stored hashed. Email delivery can be stubbed in local development but
the service boundary must exist.

------------------------------------------------------------------------

## 8. REST API conventions

Base prefix: `/api`.

### 8.1 Response shape

Use consistent success and error formats. Example success:

``` json
{
  "data": {
    "id": "uuid",
    "title": "Fix login redirect"
  }
}
```

Paginated response:

``` json
{
  "data": [],
  "meta": {
    "page": 1,
    "per_page": 20,
    "total": 125,
    "total_pages": 7
  }
}
```

Error response:

``` json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "One or more fields are invalid.",
    "details": {
      "title": ["Title is required."]
    },
    "request_id": "..."
  }
}
```

Do not expose stack traces or raw database exceptions.

### 8.2 HTTP semantics

-   `201` for created resources.
-   `200` for successful reads/updates.
-   `204` for successful deletion without body.
-   `400` malformed request.
-   `401` unauthenticated.
-   `403` authenticated but forbidden.
-   `404` not found or intentionally hidden.
-   `409` duplicate/conflicting state.
-   `413` file/request too large.
-   `422` semantic validation error if using this convention
    consistently.
-   `429` rate limit exceeded.

Use ISO-8601 timestamps with timezone offsets (prefer UTC `Z`) in API
responses.

### 8.3 Pagination, sorting, filtering

For collections: - `page` (1-based) and `per_page` (default 20, max
100), or cursor pagination for high-volume messages. - Whitelist
sortable fields. - Whitelist filter fields and operators. - Never
interpolate arbitrary client strings into SQL ordering or filtering. -
Return stable ordering with a tie-breaker such as `id`.

------------------------------------------------------------------------

## 9. Feature API contracts

The endpoint list below is a target contract. Implement in coherent
increments, but keep naming consistent.

### 9.1 Users and profile

``` http
GET    /api/users/me
PATCH  /api/users/me
POST   /api/users/me/avatar
GET    /api/users/{userId}
GET    /api/workspaces/{workspaceId}/members
```

Only expose fields appropriate for the viewer. Do not expose email
addresses to every workspace member unless product policy allows it.

### 9.2 Workspaces

``` http
GET    /api/workspaces
POST   /api/workspaces
GET    /api/workspaces/{workspaceId}
PATCH  /api/workspaces/{workspaceId}
DELETE /api/workspaces/{workspaceId}
POST   /api/workspaces/{workspaceId}/invitations
GET    /api/workspaces/{workspaceId}/invitations
DELETE /api/workspaces/{workspaceId}/invitations/{invitationId}
POST   /api/invitations/{token}/accept
PATCH  /api/workspaces/{workspaceId}/members/{userId}
DELETE /api/workspaces/{workspaceId}/members/{userId}
POST   /api/workspaces/{workspaceId}/transfer-ownership
```

### 9.3 Projects

``` http
GET    /api/workspaces/{workspaceId}/projects
POST   /api/workspaces/{workspaceId}/projects
GET    /api/projects/{projectId}
PATCH  /api/projects/{projectId}
DELETE /api/projects/{projectId}          # archive by default; hard delete restricted
GET    /api/projects/{projectId}/members
POST   /api/projects/{projectId}/members
PATCH  /api/projects/{projectId}/members/{userId}
DELETE /api/projects/{projectId}/members/{userId}
```

### 9.4 Tickets

``` http
GET    /api/projects/{projectId}/tickets
POST   /api/projects/{projectId}/tickets
GET    /api/tickets/{ticketId}
PATCH  /api/tickets/{ticketId}
DELETE /api/tickets/{ticketId}            # soft-delete/archive policy
POST   /api/tickets/{ticketId}/restore
GET    /api/tickets/{ticketId}/activity
GET    /api/tickets/{ticketId}/subtasks
POST   /api/tickets/{ticketId}/subtasks
```

Ticket list filters: - `status` - `priority` - `type` - `assigneeId` -
`reporterId` - `label` - `dueBefore`, `dueAfter` - `search` -
`parentTicketId` - `isOverdue` - `sortBy`, `sortDirection`

Ticket creation: - Validate project access and create permission. -
Validate assignee is eligible. - Generate ticket number/key
transactionally. - Create initial activity event. - Notify assignee if
different from reporter. - Commit database transaction before emitting
real-time events.

Ticket update: - Validate only submitted fields. - Validate field-level
permission. - Record meaningful changes in activity log. - Notify
affected users for assignment, mention, status, and priority events. -
Prevent accidental mass assignment. Explicitly map writable fields.

### 9.5 Ticket comments

``` http
GET    /api/tickets/{ticketId}/comments
POST   /api/tickets/{ticketId}/comments
PATCH  /api/comments/{commentId}
DELETE /api/comments/{commentId}
```

Validate body length and sanitize rendered Markdown. Only author or
authorized project moderator can edit/delete. Keep deleted-comment
behavior consistent with activity/audit policy.

### 9.6 Ticket attachment endpoints

``` http
POST   /api/tickets/{ticketId}/attachments
GET    /api/tickets/{ticketId}/attachments
GET    /api/attachments/{attachmentId}/download
DELETE /api/attachments/{attachmentId}
```

Upload request: `multipart/form-data`, field name `file`.

Upload flow: 1. Authenticate request. 2. Load ticket scoped to
accessible project/workspace. 3. Check `can_upload_ticket_attachment`.
4. Check file exists and is not empty. 5. Enforce exact byte limit:
`file_size <= 10 * 1024 * 1024`. 6. Validate extension against
allowlist. 7. Detect actual MIME/content signature and validate
extension/MIME pair. 8. Reject executable, script, archive, or
unsupported formats. 9. Stream to temporary storage; do not load
arbitrarily large content fully into memory. 10. Calculate checksum and
actual byte count while streaming. 11. Store under a generated opaque
key, never the user-supplied filename. 12. Persist metadata in a
transaction. 13. If database persistence fails, delete the just-uploaded
blob. 14. Emit attachment-created activity/event after commit. 15.
Return metadata and a safe download URL or endpoint reference.

Download flow: 1. Authenticate. 2. Fetch attachment and parent ticket
using scoped access. 3. Check current access to the
ticket/project/workspace. 4. Stream from private storage or issue a
short-lived signed URL. 5. Use safe `Content-Disposition`; sanitize
original filename. 6. Set `X-Content-Type-Options: nosniff`. 7. Set
correct `Content-Type`. 8. Prefer `Content-Disposition: attachment` for
documents and untrusted types. Inline preview only for explicitly
allowed safe image/video types. 9. Never expose a permanent public
bucket URL for private files.

Delete flow: - Check uploader or project admin/manager permission
according to policy. - Soft-delete metadata or delete blob plus record
according to retention policy. - Ensure storage cleanup is retryable if
blob deletion fails. - Log the deletion.

**10 MB means per file, not per ticket.** A request containing multiple
files must validate every file independently. Configure
`MAX_CONTENT_LENGTH` slightly above the per-file limit to account for
multipart overhead, then enforce the actual uploaded file bytes
individually. If multiple files are uploaded in one request, apply a
total request cap too.

### 9.7 Boards and workflow

``` http
GET   /api/projects/{projectId}/board
PATCH /api/boards/{boardId}/columns
PATCH /api/boards/{boardId}/tickets/reorder
```

Drag/drop update payload should include ticket ID, target status/column,
and intended ordering. Validate that ticket and board belong to the same
project. Use a transaction to update status and position. Prevent
cross-project moves. Emit a ticket-updated event after commit.

### 9.8 Channels and messaging

``` http
GET    /api/workspaces/{workspaceId}/channels
POST   /api/workspaces/{workspaceId}/channels
GET    /api/channels/{channelId}
PATCH  /api/channels/{channelId}
POST   /api/channels/{channelId}/members
DELETE /api/channels/{channelId}/members/{userId}
GET    /api/channels/{channelId}/messages
POST   /api/channels/{channelId}/messages
PATCH  /api/messages/{messageId}
DELETE /api/messages/{messageId}
GET    /api/conversations
POST   /api/conversations
GET    /api/conversations/{conversationId}/messages
POST   /api/conversations/{conversationId}/messages
POST   /api/conversations/{conversationId}/read
POST   /api/channels/{channelId}/read
```

Use cursor pagination for messages. Enforce channel membership/private
channel access. Project channels inherit project access and should not
be visible to non-members unless an explicit workspace admin override is
defined. Validate all recipients when creating group conversations.

### 9.9 Notifications

``` http
GET   /api/notifications
GET   /api/notifications/unread-count
PATCH /api/notifications/{notificationId}/read
POST  /api/notifications/read-all
PATCH /api/users/me/notification-preferences
```

Notification types include: - TICKET_ASSIGNED - TICKET_MENTIONED -
TICKET_STATUS_CHANGED - TICKET_PRIORITY_CHANGED - COMMENT_ADDED -
COMMENT_MENTIONED - MESSAGE_RECEIVED - MESSAGE_MENTIONED -
PROJECT_INVITATION - WORKSPACE_INVITATION - TICKET_DUE_SOON -
TICKET_OVERDUE

Only notify users who can access the referenced entity. Avoid
notification fan-out to unauthorized users.

### 9.10 Search and dashboard

``` http
GET /api/search?q=...
GET /api/dashboard/summary
GET /api/dashboard/my-tickets
GET /api/dashboard/upcoming
GET /api/projects/{projectId}/summary
```

Search across accessible tickets, projects, users, messages, and
comments. Every search query must apply authorization scope before
returning results. Use PostgreSQL full-text search initially; add
dedicated search infrastructure only when justified.

------------------------------------------------------------------------

## 10. WebSocket / real-time contract

Use Spring WebSocket with STOMP over WebSocket. REST remains the source of truth;
WebSockets deliver live updates and presence.

### 10.1 Authentication

-   Authenticate the WebSocket/STOMP connection using the same access-token
    validation and principal model as REST.
-   Reject invalid/expired tokens.
-   Re-check authorization before joining each room.
-   Do not trust client-supplied workspace, project, or channel IDs
    without access checks.
-   Do not put sensitive data into room names.

### 10.2 Rooms

Possible room naming: - `user:{user_id}` --- private user
notifications. - `workspace:{workspace_id}` --- workspace-level events
only if membership is valid. - `project:{project_id}` --- project events
only for project members. - `channel:{channel_id}` --- channel members
only. - `conversation:{conversation_id}` --- conversation members only.

### 10.3 Events

Server → client: - `ticket.created` - `ticket.updated` -
`ticket.deleted` - `ticket.comment.created` -
`ticket.attachment.created` - `notification.created` -
`notification.read` - `message.created` - `message.updated` -
`message.deleted` - `message.read` - `user.presence.updated` -
`channel.updated`

Client → server: - `presence.update` - `typing.start` - `typing.stop` -
`message.read` - `channel.join` - `channel.leave`

Use acknowledgements for user-triggered operations where a server
confirmation is required. Never use a WebSocket event as the only
persistence mechanism for a ticket or message; the server must persist
first.

### 10.4 Event reliability

-   Emit after database commit.
-   Include event ID, event type, entity ID, timestamp, and minimal
    payload.
-   Client should refetch authoritative entity state if it receives an
    incomplete event.
-   Do not broadcast private message contents to workspace-wide rooms.
-   Use a broker relay (for example, RabbitMQ) or a Redis-backed message-broker strategy when scaling beyond a single application instance. Ensure subscriptions remain authorization-scoped.

------------------------------------------------------------------------

## 11. Validation and business rules

Centralize reusable validation: - Trim strings and reject empty required
fields. - Enforce maximum lengths at DTO and database levels. - Validate
UUID format. - Validate enum values strictly. - Validate dates and date
ranges. - Validate ticket parent belongs to same project. - Validate
assignee and reporter membership. - Validate project/workspace
consistency. - Validate attachment size, extension, MIME, and file
signature. - Validate message/comment length. - Prevent self-referential
or cyclic ticket hierarchies. - Prevent deleting the last workspace
owner. - Prevent invitation reuse or acceptance after expiry.

Do not silently coerce invalid values. Return field-level validation
errors.

------------------------------------------------------------------------

## 12. Transactions, consistency, and concurrency

Use service-layer transaction boundaries.

Examples: - Create ticket: allocate number + insert ticket + initial
activity + notification records in one transaction where possible. -
Change assignee: update ticket + activity + notification in one
transaction. - Reorder board: update status/position atomically. -
Transfer ownership: update both membership roles atomically. - Accept
invitation: create/update memberships and mark invitation accepted
atomically. - Upload file: storage and DB cannot share a transaction;
use compensating cleanup on failure.

For real-time delivery, use an outbox table if reliable event delivery
becomes necessary. Initial version may emit after commit, but document
that process crashes can lose an event; REST refetch and periodic
notification refresh should provide recovery.

------------------------------------------------------------------------

## 13. File storage design

Define a `StorageBackend` interface: -
`save(stream, key, content_type) -> StorageResult` -
`open(key) -> BinaryIO` - `delete(key)` - `exists(key)` - optionally
`create_signed_download_url(key, expires_in)`

Implement: - `LocalStorageBackend` for development and tests. -
`S3StorageBackend` for production.

Storage keys should be generated, e.g.:

``` text
workspaces/{workspace_uuid}/tickets/{ticket_uuid}/{random_uuid}
```

Do not include the original filename in the storage key. Ensure local
storage resolves paths safely and cannot be traversed with `../`. Store
uploads outside the public static directory. Use private buckets in
production.

------------------------------------------------------------------------

## 14. Logging, monitoring, and audit

-   Use structured logs with request ID, user ID (when safe), endpoint,
    status, and duration.
-   Never log passwords, JWTs, refresh tokens, invitation tokens, reset
    tokens, or file contents.
-   Log authorization failures without disclosing sensitive entity
    details.
-   Log attachment upload failures and storage cleanup failures.
-   Provide basic metrics: request count/latency, error rate, DB pool
    status, WebSocket connections, upload failures.
-   Keep activity history for user-visible changes; keep security logs
    separate if needed.
-   Define retention and deletion policy for activity and uploaded
    files.

------------------------------------------------------------------------

## 15. Testing strategy

### 15.1 Unit tests

Test services and policy logic: - role permissions for every action; -
ticket key generation and concurrency behavior; - ticket field
validation; - parent/child hierarchy rules; - notification recipient
scoping; - attachment validation and storage key generation; -
refresh-token rotation and reuse detection.

### 15.2 API/integration tests

Test: - registration/login/refresh/logout; - workspace creation and
isolation; - invitation acceptance/expiry/reuse; - project membership
and role changes; - ticket CRUD, filters, pagination; - ticket creation
by Admin/Manager/Developer and denial for Viewer; - unauthorized
cross-workspace access; - attachment upload at 10 MB and rejection above
10 MB; - invalid extension, spoofed MIME, empty file, zero-byte file; -
download authorization after membership is revoked; - attachment
deletion permissions; - message and channel access; - notification
read/unread behavior.

### 15.3 Attachment boundary tests

At minimum: - 10 MiB exactly: accepted if valid. - 10 MiB + 1 byte:
rejected with `413 FILE_TOO_LARGE`. - Allowed image with valid
signature: accepted. - `.jpg` containing an executable or unrelated
content: rejected. - Unsupported extension: rejected. - Unauthorized
project member: denied. - User loses project access after upload:
subsequent download denied. - Database failure after blob upload: blob
cleanup attempted. - Storage failure: no attachment metadata row
persisted.

### 15.4 WebSocket tests

-   invalid token cannot connect;
-   non-member cannot join private channel;
-   project events only reach project members;
-   DM events only reach conversation members;
-   notification reaches only its recipient;
-   ticket update event is emitted after persistence.

### 15.5 Test quality

-   Use a separate PostgreSQL test database.
-   Do not rely on SQLite for tests of PostgreSQL-specific constraints
    or behavior.
-   Use factories and deterministic fixtures.
-   Test permission matrix with parametrized tests.
-   Aim for strong coverage of services/security, not a vanity global
    coverage percentage.

------------------------------------------------------------------------

## 16. Docker and local development

Provide `docker-compose.yml` at repository root or document the expected
root layout. Services: - `backend` - `db` (PostgreSQL) - optionally
`redis` - optionally `frontend` in the root compose file

Backend container: - non-root user; - health check; - environment-based
config; - persistent volume only for local uploads if local storage is
used; - wait for database readiness before migrations/startup.

Do not automatically run destructive migrations. Use a clear migration
command.

Useful commands documented in README:

``` bash
docker compose up --build
docker compose exec backend ./mvnw flyway:migrate
docker compose exec backend ./mvnw test
```

------------------------------------------------------------------------

## 17. Implementation phases and acceptance criteria

### Phase 1 --- Foundation

-   Spring Boot entry point, profiles/configuration, security, and centralized error handling.
-   PostgreSQL connection and migration baseline.
-   User model, registration/login, token rotation.
-   Tests and Docker setup.

Acceptance: a user can register, log in, refresh, log out, and retrieve
`/api/auth/me`; tokens are not logged or stored in plaintext.

### Phase 2 --- Workspace and RBAC

-   Workspace, workspace memberships, invitations.
-   Workspace roles and permission service.
-   Project and project memberships.
-   Cross-tenant isolation tests.

Acceptance: workspace data cannot be accessed by non-members;
owner/admin/member/guest and project-role permissions are enforced
server-side.

### Phase 3 --- Projects and tickets

-   Project CRUD and project key.
-   Ticket model, transactional key generator, ticket CRUD.
-   Filters, pagination, comments, activity.
-   Board and status/order changes.

Acceptance: project members can work with tickets according to role;
ticket keys are unique and stable; all important changes are recorded.

### Phase 4 --- Attachments

-   Storage abstraction, local adapter, production adapter.
-   Ticket attachment metadata and endpoints.
-   10 MiB validation, allowlist, MIME/signature checks.
-   Authorized downloads and deletion.
-   Upload tests.

Acceptance: valid images/documents/videos up to 10 MB per file can be
attached; larger or unsafe files are rejected; private files are never
publicly accessible.

### Phase 5 --- Messaging and real-time

-   Channels, DMs, messages.
-   STOMP authentication, destinations, typing, presence, and read state.
-   Real-time ticket and notification events.

Acceptance: only authorized members receive channel, project,
conversation, and user events.

### Phase 6 --- Notifications, search, dashboard

-   Notification persistence and preferences.
-   Search scoped by permissions.
-   Dashboard summaries and overdue/due-soon logic.

Acceptance: notifications are accurate and private; search does not leak
inaccessible records.

### Phase 7 --- Hardening and production readiness

-   Rate limits, security headers, CORS/CSRF review.
-   Observability and backup/restore documentation.
-   Performance indexes and query review.
-   Deployment configuration and operational runbook.

Acceptance: production secrets are externalized, backups can be
restored, endpoints are monitored, and security tests pass.

------------------------------------------------------------------------

## 18. Definition of done

A backend feature is complete only when: 1. Its model and migration
exist where needed. 2. DTO validation is implemented. 3. Repository
methods are scoped and tested. 4. Service contains business rules and
transaction handling. 5. Controller exposes the documented API. 6.
Authorization is enforced server-side. 7. Errors follow the common
format. 8. Unit and integration tests cover success and failure paths.
9. Activity/notification events are generated when appropriate. 10. API
behavior is documented. 11. No secrets or sensitive file paths are
exposed. 12. Frontend contract is consistent with `frontend.md`.

------------------------------------------------------------------------

## 19. Claude implementation instructions

Implement incrementally in the phases above. Before writing code: -
inspect the existing repository and preserve working conventions; -
identify existing models/routes and avoid duplicating them; - keep the
application modules directly under `backend/`; - do not create
a nested `backend/orbit/` application folder; - create Flyway migrations rather than relying on
`create_all()` in production; - keep controllers thin and services
testable; - do not invent frontend endpoints that differ from this
contract; - when a decision is not specified, choose the simplest secure
option and document it; - do not mark a feature complete unless its
tests pass.

The final result should be a working, tested backend, not only
placeholder files or pseudocode.


## 22. Java and Spring implementation conventions

- Use java 25+ language features conservatively; keep the code approachable and consistent.
- Use constructor injection and immutable DTOs (Java records are preferred for request/response DTOs where validation and serialization work cleanly).
- Use `@RestController`, `@RequestMapping`, `@Valid`, and Jakarta Bean Validation for HTTP contracts.
- Use `@RestControllerAdvice` for a stable error envelope. Never return raw exception messages or stack traces.
- Use `@PreAuthorize` only as a coarse-grained guard; resource-specific workspace/project checks must be implemented in an authorization policy/service that verifies membership and resource scope.
- Use `@Transactional` at application-service boundaries. Do not rely on controller-level transactions.
- Use Spring Data JPA repositories for standard queries; use explicit projections, pagination, and carefully reviewed custom queries for complex reads.
- Use Flyway SQL migrations as the schema source of truth. Set Hibernate DDL mode to `validate` (or `none`) outside disposable local experiments.
- Use Testcontainers with PostgreSQL for integration tests involving constraints, transactions, locking, JSONB, and query semantics.
- Use Spring Security's supported password encoder and JWT resource-server facilities or another maintained library. Never implement JWT signing/verification or password hashing primitives yourself.
- For WebSockets, configure STOMP endpoint authentication, inbound channel authorization, user destinations, and message size/rate limits. Do not trust client-supplied destination identifiers without checking membership.
- Prefer a transactional outbox for notifications and WebSocket events that must not be lost between database commit and message publication.
- Keep all API paths and JSON field names documented in this file stable so the React frontend can implement against the same contract.
