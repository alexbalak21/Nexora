# Nexora

> **A unified workspace for project delivery and team collaboration.**

Nexora brings project and issue management together with team communication in one modern workspace. Teams can plan work, track progress, collaborate around tickets, share files, communicate in channels and direct messages, and stay informed through real-time updates.

This repository contains the full-stack Nexora application:

- **Backend:** java 25+, Spring Boot 3, Spring Security, Spring Data JPA, PostgreSQL and Flyway.
- **Frontend:** React, TypeScript, Vite and Tailwind CSS.
- **Real-time communication:** Spring WebSocket with STOMP.
- **File storage:** private local storage for development, with an S3-compatible storage adapter supported for production deployments.

This README describes the product, repository conventions, local development setup, architecture, configuration, and quality expectations. The detailed implementation contracts remain in [`backend.md`](./backend.md) and [`frontend.md`](./frontend.md).

---

## Contents

- [1. Product overview](#1-product-overview)
- [2. Main capabilities](#2-main-capabilities)
- [3. Technology stack](#3-technology-stack)
- [4. System architecture](#4-system-architecture)
- [5. Repository structure](#5-repository-structure)
- [6. Prerequisites](#6-prerequisites)
- [7. Getting started](#7-getting-started)
- [8. Environment configuration](#8-environment-configuration)
- [9. Running the application](#9-running-the-application)
- [10. Database and migrations](#10-database-and-migrations)
- [11. Authentication and authorization](#11-authentication-and-authorization)
- [12. Core domain concepts](#12-core-domain-concepts)
- [13. Attachments and file storage](#13-attachments-and-file-storage)
- [14. Real-time communication](#14-real-time-communication)
- [15. API conventions](#15-api-conventions)
- [16. Frontend conventions](#16-frontend-conventions)
- [17. Testing and quality](#17-testing-and-quality)
- [18. Build and deployment](#18-build-and-deployment)
- [19. Security guidelines](#19-security-guidelines)
- [20. Development workflow](#20-development-workflow)
- [21. Troubleshooting](#21-troubleshooting)
- [22. Roadmap and implementation order](#22-roadmap-and-implementation-order)
- [23. Documentation](#23-documentation)
- [24. Contributing](#24-contributing)
- [25. License](#25-license)

---

## 1. Product overview

Nexora is designed for teams that want a single place to organize projects and communicate about the work being done.

The product combines two closely related experiences:

1. **Project management:** projects, tickets, assignments, priorities, statuses, boards, calendars, comments, attachments and activity history.
2. **Team collaboration:** workspaces, people, teams, channels, direct messages, group conversations, presence and notifications.

The application should feel like one coherent product rather than two separate tools joined together. A user should be able to move from a message to a related ticket, open a ticket from a notification, or understand project activity without losing their current context.

### Product principles

- **Clarity over clutter:** show the most important information first and progressively reveal secondary details.
- **One coherent workspace:** project work and communication share consistent navigation, identity and permissions.
- **Secure by default:** the backend is the authority for authentication, access control and validation.
- **Responsive by design:** core workflows remain usable on desktop, tablet and mobile layouts.
- **Real-time where useful:** new messages, notifications, presence and project activity should appear without manual refresh.
- **Maintainable foundations:** begin with a modular monolith, explicit domain boundaries and testable application services.

---

## 2. Main capabilities

### 2.1 Accounts and workspaces

- User registration, login and logout.
- Secure token-based authentication and refresh-token rotation.
- User profile, avatar, timezone and account settings.
- Create and manage workspaces.
- Invite users to a workspace.
- Manage workspace members, roles and membership status.
- Switch between workspaces available to the current user.

A workspace is the primary tenant boundary. Data belonging to one workspace must not be accessible to a user who is not authorized in that workspace.

### 2.2 Projects and project membership

- Create, update, archive and view projects.
- Assign project owners and managers.
- Add or remove project members.
- Assign project-level roles.
- View project overview, progress and recent activity.
- Filter and search projects.

Project membership and workspace membership are distinct. A user can have a workspace role and a different role within a particular project.

### 2.3 Tickets and issue tracking

- Create, view, edit and delete tickets according to permissions.
- Assign tickets to users.
- Set title, description, status, priority, type, due date and other supported fields.
- Link tickets to projects.
- Filter, sort and search ticket lists.
- Add comments and review ticket activity.
- Attach images, documents and videos.
- Track changes through an activity history.

Ticket status and priority values should be centrally defined and validated by the backend. The frontend must render the values returned by the API rather than assuming that a locally hard-coded option is authoritative.

### 2.4 Boards

- Display project tickets in workflow columns.
- Drag and drop tickets between columns.
- Reorder tickets where supported.
- Optimistically update the interface while a mutation is pending.
- Reconcile the board with the server response.
- Enforce workflow and permission rules on the backend.

The board is a visual representation of ticket data. It must not become a separate source of truth.

### 2.5 Calendar

- Display relevant project deadlines and calendar events.
- Navigate between calendar periods.
- Open the associated project or ticket from a calendar item.
- Filter calendar content by project or other supported criteria.

### 2.6 People and teams

- Browse workspace members.
- View profile summaries, roles and presence.
- Create and manage teams where enabled.
- View team membership.
- Navigate from a person to relevant projects or conversations, subject to permissions.

### 2.7 Messaging

- Project or workspace channels.
- Direct messages.
- Group conversations.
- Message history and pagination.
- Message creation, editing and deletion according to policy.
- Read state and unread indicators.
- Typing indicators and presence where enabled.
- Real-time message delivery through STOMP/WebSockets.

### 2.8 Notifications and activity

- In-app notifications for relevant project and collaboration events.
- Unread notification count.
- Mark notifications as read.
- Navigate from a notification to its related resource.
- Activity history for relevant entities.
- Real-time notification updates.

### 2.9 Search

Provide a consistent search experience across the resources the current user is allowed to discover, such as projects, tickets, people and conversations. Search results must never bypass workspace or project visibility rules.

### 2.10 Theme and responsive experience

- Light theme.
- Dark theme.
- System theme preference where supported.
- Persistent user preference.
- Responsive navigation and layouts.
- Accessible keyboard and focus behavior.

---

## 3. Technology stack

### 3.1 Backend

| Technology | Purpose |
|---|---|
| java 25+ | Backend language and runtime |
| Spring Boot 3.x | Application framework |
| Spring MVC | REST API |
| Spring Security | Authentication and authorization |
| Spring Data JPA / Hibernate | Persistence |
| PostgreSQL | Relational database |
| Flyway | Versioned database migrations |
| Jakarta Bean Validation | Request validation |
| Spring WebSocket + STOMP | Real-time communication |
| Maven Wrapper | Reproducible builds |
| JUnit 5 and Mockito | Unit and integration testing |
| Testcontainers | PostgreSQL-backed integration tests |
| Redis (optional) | Distributed coordination, rate limiting or WebSocket scaling |
| S3-compatible storage (optional) | Production file storage |

Use dependency versions compatible with the selected Spring Boot release and its dependency management. Avoid pinning incompatible versions independently.

### 3.2 Frontend

| Technology | Purpose |
|---|---|
| React | UI library |
| TypeScript | Typed application code |
| Vite | Development server and build tool |
| Tailwind CSS | Styling and design system |
| React Router | Client-side routing |
| TanStack Query | Server state, caching and mutations |
| Zustand | Small shared client/UI state |
| Lucide React | Icons |
| `@stomp/stompjs` | STOMP client |
| `@dnd-kit` | Accessible drag and drop |
| React Hook Form | Form state |
| Zod | Client-side schema validation |
| date-fns (or equivalent) | Date formatting and utilities |

Use TanStack Query for API/server state. Use Zustand for UI state such as active workspace, theme, sidebar state and connection status. Avoid keeping a second copy of API collections in Zustand.

### 3.3 Infrastructure

- PostgreSQL for persistent application data.
- Private local filesystem storage for local development.
- S3-compatible object storage for production or horizontally scaled deployments.
- Redis only when a concrete deployment or coordination requirement calls for it.
- Docker and Docker Compose for repeatable local and deployment environments.

---

## 4. System architecture

Nexora starts as a **modular monolith**: one backend application, one frontend application and one PostgreSQL database. Do not split the product into microservices without a demonstrated operational or domain need.

### 4.1 High-level architecture

```text
                    Browser
                       |
                       | HTTPS / REST
                       | WebSocket + STOMP
                       v
              React + TypeScript
              Vite + Tailwind CSS
                       |
                       v
              Spring Boot Backend
      +--------------------------------+
      | Controllers                    |
      | DTOs and validation            |
      | Application services           |
      | Authorization policies         |
      | Repositories                   |
      | WebSocket / STOMP              |
      | Storage adapters               |
      +--------------------------------+
             |                 |
             v                 v
        PostgreSQL       Private file storage
             |
             v
       Flyway migrations

Optional infrastructure:
- Redis for distributed coordination and scaling.
- S3-compatible object storage for uploaded file bytes.
```

### 4.2 Backend request flow

```text
HTTP request
    |
Spring Security filters
    |
Controller
    |
Request DTO validation
    |
Application service
    |
Authorization and business rules
    |
Repository
    |
JPA / Hibernate
    |
PostgreSQL
```

Controllers should remain thin. Application services own business workflows and transaction boundaries. Repositories handle persistence access. Authorization must be enforced on the server for every protected operation.

### 4.3 Real-time event flow

```text
Client action
    |
REST command or authorized WebSocket message
    |
Spring application service
    |
Database transaction commits
    |
Event publisher
    |
STOMP broker
    |
Authorized subscribers
    |
TanStack Query cache update / invalidation
```

Publish events only after the associated database transaction has committed. For operations where event delivery must be reliable across failures, use a transactional outbox or another explicitly designed delivery mechanism.

### 4.4 Architecture rules

- Do not put business logic in controllers.
- Do not make repositories responsible for authorization decisions.
- Do not expose JPA entities as public API response objects.
- Use explicit request and response DTOs.
- Use constructor injection.
- Keep transaction boundaries in service use cases.
- Store timestamps consistently in UTC.
- Use UUIDs for externally exposed entity identifiers.
- Enforce tenant and project access in backend queries and policies.
- Treat WebSocket authorization as seriously as REST authorization.
- Do not trust client-provided role names, workspace IDs or ownership claims without verifying them.

---

## 5. Repository structure

The repository is organized as a root project containing separate backend and frontend applications.

```text
nexora/
├── backend/
│   ├── pom.xml
│   ├── mvnw
│   ├── mvnw.cmd
│   ├── .mvn/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/yourcompany/nexora/
│   │   │   │   ├── NexoraApplication.java
│   │   │   │   ├── config/
│   │   │   │   ├── controllers/
│   │   │   │   ├── services/
│   │   │   │   ├── repositories/
│   │   │   │   ├── models/
│   │   │   │   ├── dto/
│   │   │   │   ├── security/
│   │   │   │   ├── websocket/
│   │   │   │   ├── storage/
│   │   │   │   ├── exceptions/
│   │   │   │   └── utils/
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       ├── application-dev.yml
│   │   │       ├── application-test.yml
│   │   │       └── db/migration/
│   │   └── test/
│   │       ├── java/com/yourcompany/nexora/
│   │       │   ├── unit/
│   │       │   ├── integration/
│   │       │   ├── api/
│   │       │   └── websocket/
│   │       └── resources/
│   ├── scripts/
│   ├── .env.example
│   └── Dockerfile
│
├── frontend/
│   ├── package.json
│   ├── package-lock.json
│   ├── index.html
│   ├── vite.config.ts
│   ├── tsconfig.json
│   ├── public/
│   └── src/
│       ├── main.tsx
│       ├── App.tsx
│       ├── assets/
│       ├── router/
│       ├── api/
│       ├── components/
│       ├── layouts/
│       ├── features/
│       ├── hooks/
│       ├── stores/
│       ├── types/
│       └── utils/
│
├── infra/
│   ├── docker/
│   └── scripts/
├── docs/
├── .gitignore
├── .editorconfig
├── docker-compose.yml
├── .env.example
├── backend.md
├── frontend.md
└── README.md
```

The tree is a recommended starting point. Add feature-specific folders as the implementation grows, but keep the responsibilities clear.

### 5.1 Backend package responsibilities

| Package | Responsibility |
|---|---|
| `config/` | Spring configuration and bean wiring |
| `controllers/` | HTTP boundary and request/response mapping |
| `services/` | Use cases, business rules and transactions |
| `repositories/` | Spring Data JPA repositories and query adapters |
| `models/` | JPA entities and domain enums |
| `dto/` | Request and response records, validation |
| `security/` | Authentication, authorization and token support |
| `websocket/` | STOMP configuration, event publishing and handlers |
| `storage/` | Local and S3-compatible storage adapters |
| `exceptions/` | Domain exceptions and API error mapping |
| `utils/` | Small, genuinely reusable utilities |

### 5.2 Frontend organization

Organize the frontend around product features. A feature should keep its related components, hooks, schemas, API functions and types close together. Shared components belong in a common component area only when they are genuinely reused.

Suggested feature areas:

- `auth`
- `dashboard`
- `workspaces`
- `projects`
- `tickets`
- `boards`
- `calendar`
- `people`
- `teams`
- `messages`
- `notifications`
- `search`
- `settings`

---

## 6. Prerequisites

Install the following tools before starting local development:

- java 25 or newer.
- Maven (the committed Maven Wrapper should be used for project commands).
- Node.js LTS compatible with the selected Vite version.
- npm, or the package manager selected by the frontend project.
- PostgreSQL 15+ or Docker.
- Git.
- An IDE with Java and TypeScript support (IntelliJ IDEA and VS Code are common choices).

Optional:

- Docker Desktop or Docker Engine with Compose.
- Redis, if Redis-backed features are enabled.
- An S3-compatible storage service, if testing that adapter locally.

Check installations:

```bash
java -version
./backend/mvnw -version
node --version
npm --version
docker --version
docker compose version
```

On Windows PowerShell, use `backend\mvnw.cmd` instead of `./backend/mvnw`.

---

## 7. Getting started

### 7.1 Clone the repository

```bash
git clone <repository-url>
cd nexora
```

### 7.2 Configure environment variables

Create local environment files from the examples:

```bash
cp .env.example .env
cp backend/.env.example backend/.env
```

The exact loading mechanism depends on the local run scripts and Docker Compose configuration. Spring Boot does not automatically load every arbitrary `.env` file in all execution modes. Ensure the selected mechanism exports variables to the backend process, or use Spring Boot configuration imports deliberately.

Never commit real credentials.

### 7.3 Start PostgreSQL

If using Docker Compose:

```bash
docker compose up -d db
```

If running PostgreSQL directly, create a database and user matching the values in your environment configuration.

Example SQL (adjust credentials for your local environment):

```sql
CREATE USER nexora WITH PASSWORD 'change-this-local-password';
CREATE DATABASE nexora OWNER nexora;
```

### 7.4 Start the backend

```bash
cd backend
./mvnw spring-boot:run
```

Windows:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

The backend should start using the development profile and connect to the configured PostgreSQL database. Flyway should apply pending migrations automatically when configured to do so.

### 7.5 Start the frontend

Open another terminal:

```bash
cd frontend
npm install
npm run dev
```

Vite prints the local development URL, typically:

```text
http://localhost:5173
```

The frontend API base URL should point to the running backend.

### 7.6 Verify the application

- Open the frontend development URL.
- Confirm that the backend health endpoint responds.
- Confirm that the backend can connect to PostgreSQL.
- Register or sign in using the authentication flow implemented by the project.
- Verify that protected routes require authentication.
- Verify that a user cannot access another workspace's resources without membership and permission.

The exact endpoint paths and initial account/bootstrap behavior must be defined by the implementation and kept consistent with `backend.md`.

---

## 8. Environment configuration

Keep configuration outside source code. The following variables describe the expected configuration surface; the actual names should remain synchronized with `application.yml`, frontend environment access and Docker Compose.

### 8.1 Backend variables

| Variable | Description | Example for local development |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | Spring profile | `dev` |
| `SPRING_DATASOURCE_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/nexora` |
| `SPRING_DATASOURCE_USERNAME` | Database username | `nexora` |
| `SPRING_DATASOURCE_PASSWORD` | Database password | local-only secret |
| `APP_SECRET` | Application-level secret, if required | strong random value |
| `JWT_SECRET` | JWT signing/verification secret, if symmetric signing is used | strong random value |
| `FRONTEND_ORIGIN` | Allowed frontend origin for CORS | `http://localhost:5173` |
| `ACCESS_TOKEN_MINUTES` | Access-token lifetime | `15` |
| `REFRESH_TOKEN_DAYS` | Refresh-token lifetime | `30` |
| `UPLOAD_MAX_BYTES` | Maximum size of one attachment | `10485760` |
| `UPLOAD_STORAGE` | Storage adapter | `local` |
| `LOCAL_UPLOAD_ROOT` | Private local upload directory | `./var/uploads` |
| `S3_BUCKET` | S3-compatible bucket, when enabled | empty locally |
| `S3_REGION` | S3 region, when enabled | deployment-specific |
| `REDIS_URL` | Redis connection, when enabled | empty if unused |
| `LOG_LEVEL` | Application log level | `INFO` |

Example backend `.env.example`:

```dotenv
SPRING_PROFILES_ACTIVE=dev
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/nexora
SPRING_DATASOURCE_USERNAME=nexora
SPRING_DATASOURCE_PASSWORD=change-me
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

Use a cryptographically secure secret of appropriate length for the chosen JWT algorithm. Do not use the example values in production. Production startup should fail when required secrets are missing or weak.

### 8.2 Frontend variables

Vite exposes variables prefixed with `VITE_` to browser code. Never put secrets in these variables.

```dotenv
VITE_API_BASE_URL=http://localhost:8080/api
VITE_WS_URL=http://localhost:8080/ws
VITE_APP_NAME=Nexora
```

The WebSocket URL and endpoint path must match the Spring STOMP configuration. If the application uses a different path or a SockJS transport, document and configure it consistently on both sides.

### 8.3 CORS and cookies

- Allow only known frontend origins.
- Do not use wildcard origins with credentialed requests.
- If refresh tokens use Secure, HttpOnly cookies, configure credentials and CSRF protection correctly.
- Use HTTPS in production.
- Configure cookie `SameSite`, `Secure`, path and domain deliberately for the deployment topology.

---

## 9. Running the application

### 9.1 Backend commands

Run from the `backend/` directory:

```bash
# Start the application
./mvnw spring-boot:run

# Compile and package
./mvnw clean package

# Run all tests
./mvnw test

# Run verification, including integration checks configured in Maven
./mvnw verify

# Skip tests only for a deliberate local packaging task
./mvnw package -DskipTests
```

Do not use `-DskipTests` as the normal development or CI workflow.

### 9.2 Frontend commands

Run from the `frontend/` directory:

```bash
# Install dependencies
npm install

# Start Vite
npm run dev

# Type-check, if a type-check script is configured
npm run typecheck

# Run linting, if configured
npm run lint

# Run tests, if configured
npm run test

# Create production build
npm run build

# Preview production build locally
npm run preview
```

The scripts available in `package.json` are authoritative. Keep this section updated when scripts change.

### 9.3 Docker Compose

A root Compose file should provide a convenient development environment for PostgreSQL and, when needed, Redis and object storage. The backend and frontend may be run directly on the host for faster hot reload.

Typical commands:

```bash
# Start infrastructure
docker compose up -d db

# Inspect services
docker compose ps

# Follow database logs
docker compose logs -f db

# Stop infrastructure
docker compose down
```

Use a named volume for PostgreSQL data. Do not delete volumes casually: `docker compose down -v` removes persisted local database data.

---

## 10. Database and migrations

PostgreSQL is the source of truth for application data. Flyway manages schema evolution.

### 10.1 Migration rules

- Store migrations under `backend/src/main/resources/db/migration/`.
- Use sequential, immutable migration names, for example `V1__create_users.sql`.
- Do not edit a migration that has already been applied in a shared environment.
- Add a new migration to change an existing schema.
- Review indexes, foreign keys, uniqueness constraints and delete behavior.
- Keep Hibernate schema generation disabled or validation-only in production; Flyway owns schema changes.
- Test migrations against PostgreSQL, preferably with Testcontainers.

Example:

```text
backend/src/main/resources/db/migration/
├── V1__create_users.sql
├── V2__create_workspaces.sql
├── V3__create_workspace_members.sql
└── V4__create_projects_and_memberships.sql
```

### 10.2 Data conventions

- Use UUID identifiers for externally exposed entities.
- Store timestamps in UTC using timezone-aware database types where appropriate.
- Normalize email addresses before enforcing uniqueness.
- Add database constraints in addition to DTO validation.
- Add indexes for common filters, foreign keys and pagination order.
- Use explicit relationship mappings and avoid accidental eager loading.
- Consider optimistic locking for frequently updated records.

### 10.3 Tenant isolation

Workspace and project access must be checked in backend query and service paths. Never assume that knowing a UUID grants access. Tests should include attempts to read, update, delete and download resources across workspace boundaries.

---

## 11. Authentication and authorization

### 11.1 Authentication model

The backend is responsible for authenticating users and issuing/validating tokens.

The intended model includes:

- Short-lived access tokens.
- Refresh tokens with rotation.
- Server-side refresh-token tracking and revocation.
- Secure password hashing using a supported password encoder.
- Logout and token invalidation behavior.
- Optional email verification and account recovery flows as specified in the backend implementation contract.

Avoid custom cryptographic implementations. Use supported Spring Security mechanisms and a maintained JWT implementation.

### 11.2 Workspace roles

| Role | General responsibility |
|---|---|
| `OWNER` | Full workspace ownership and administration |
| `ADMIN` | Workspace administration within the defined policy |
| `MEMBER` | Standard workspace participation |
| `GUEST` | Restricted access to explicitly permitted resources |

### 11.3 Project roles

| Role | General responsibility |
|---|---|
| `PROJECT_ADMIN` | Project-level administration |
| `PROJECT_MANAGER` | Project planning and management |
| `DEVELOPER` | Work on project tickets and collaboration |
| `VIEWER` | Read-only project access |

### 11.4 Ticket creation policy

The current product policy specifies:

- Project Admins can create tickets.
- Project Managers can create tickets.
- Developers can create tickets.
- Viewers cannot create tickets.
- Workspace Owners and Administrators have the documented workspace-level administrative override, subject to resource visibility and workspace policy.
- Guests cannot create tickets by default.

The backend must enforce the policy. Hiding a button in React is only a usability measure and never an authorization boundary.

### 11.5 Permission checks

For every protected operation, validate:

1. The user is authenticated and active.
2. The target workspace exists and the user has an eligible membership.
3. The target project belongs to that workspace.
4. The user has access to that project or resource.
5. The user's role permits the requested action.
6. The resource is in a state that permits the operation.

Return consistent `401 Unauthorized`, `403 Forbidden` and `404 Not Found` responses according to the API's information-disclosure policy.

---

## 12. Core domain concepts

The following is a conceptual overview, not a substitute for the complete entity definitions and constraints in `backend.md`.

| Entity | Purpose |
|---|---|
| User | Global user account and profile |
| Workspace | Tenant and collaboration boundary |
| WorkspaceMember | User membership and workspace role |
| WorkspaceInvitation | Invitation and acceptance lifecycle |
| Project | A body of work within a workspace |
| ProjectMember | Project-specific membership and role |
| Team | Group of workspace members |
| TeamMember | Team membership |
| Ticket | Unit of tracked project work |
| TicketComment | Discussion associated with a ticket |
| TicketAttachment | Metadata for a file attached to a ticket or comment |
| Board / workflow configuration | Presentation and workflow organization for tickets |
| Channel | Shared conversation space |
| Conversation | Direct or group messaging context |
| Message | Message content and metadata |
| Notification | User-facing notification |
| Activity | Audit-style record of relevant entity activity |
| RefreshToken | Refresh-token session and revocation metadata |

### Relationship overview

```text
User
 ├── WorkspaceMember ── Workspace
 │                       ├── Project
 │                       │    ├── ProjectMember ── User
 │                       │    └── Ticket
 │                       │         ├── TicketComment
 │                       │         └── TicketAttachment
 │                       ├── Team ── TeamMember ── User
 │                       └── Channel / Conversation
 │                            └── Message
 ├── Notification
 └── RefreshToken
```

The exact relationship cardinalities, nullable fields, delete policies and indexes must follow the backend data model specification.

---

## 13. Attachments and file storage

Nexora supports attachments on tickets and, where specified, ticket comments.

### 13.1 Size limit

The maximum size is **10 MiB per file**, equivalent to **10,485,760 bytes**. The backend must enforce this limit even if the frontend performs early validation.

A separate request-level limit may be needed when multiple files are uploaded in one request. Document that limit explicitly and configure Spring multipart settings consistently.

### 13.2 Supported formats

The intended initial allowlist is:

**Images**
- PNG
- JPG / JPEG
- GIF
- WEBP

**Documents**
- PDF
- DOC / DOCX
- XLS / XLSX
- PPT / PPTX
- TXT
- CSV

**Videos**
- MP4
- WEBM
- MOV

The server must validate the actual content type and, where appropriate, file signatures. Do not rely only on the filename extension or the browser-provided MIME type.

### 13.3 Storage model

- Store attachment metadata in PostgreSQL.
- Store file bytes in private local storage or an S3-compatible object store.
- Do not store large file bytes directly in ordinary relational columns.
- Do not expose private storage paths as public URLs.
- Authorize every file download and deletion.
- Generate safe storage keys rather than trusting user-supplied filenames.
- Apply retention and cleanup rules for orphaned files.

### 13.4 Frontend behavior

The interface should support:

- Drag-and-drop and file-picker upload.
- Per-file validation and clear error messages.
- Upload progress where supported by the HTTP client.
- Retry after recoverable failure.
- Image thumbnails and an image lightbox.
- Document name, type and download action.
- Native playback for supported video types.
- Deletion only when the current user has permission.

---

## 14. Real-time communication

Nexora uses **Spring WebSocket with STOMP**. The React application should use a compatible STOMP client such as `@stomp/stompjs`.

Do not use `socket.io-client` unless the backend is deliberately changed to provide a Socket.IO server. Socket.IO and STOMP are different protocols.

### 14.1 Real-time event categories

The system may publish events for:

- Ticket created, updated or deleted.
- Ticket comment created.
- Attachment created.
- Notification created or read.
- Message created, updated or deleted.
- Presence changes.
- Channel or conversation updates.

The exact destinations, payloads and authorization requirements must be defined by the backend contract and mirrored by the frontend.

### 14.2 Client behavior

- Connect after successful authentication.
- Authenticate the WebSocket session according to the backend security configuration.
- Subscribe only to destinations authorized for the current user.
- Unsubscribe and disconnect on logout.
- Reconcile subscriptions when the active workspace changes.
- Deduplicate events by event or entity identifier.
- Update or invalidate TanStack Query caches.
- Reconcile active data after reconnecting.
- Display a subtle connection state when useful.

### 14.3 REST remains authoritative

Use REST for normal application commands and data retrieval unless the backend explicitly defines a STOMP command. WebSocket events are for timely delivery and cache reconciliation; they must not be treated as proof that a database mutation succeeded.

---

## 15. API conventions

The backend exposes a versioned, documented REST API. The exact routes and DTO schemas are defined in `backend.md` and the generated OpenAPI specification.

### 15.1 General conventions

- Use JSON for standard request and response bodies.
- Use `multipart/form-data` for file uploads.
- Use UUIDs for resource identifiers.
- Use consistent pagination, filtering and sorting conventions.
- Validate all input on the backend.
- Return a consistent error envelope.
- Use appropriate HTTP status codes.
- Never expose persistence entities directly.
- Keep API naming and response fields consistent between backend and frontend.

### 15.2 Example resource groups

The API is expected to cover resource groups such as:

```text
/api/auth
/api/users
/api/workspaces
/api/workspaces/{workspaceId}/members
/api/workspaces/{workspaceId}/projects
/api/projects/{projectId}
/api/projects/{projectId}/members
/api/projects/{projectId}/tickets
/api/tickets/{ticketId}
/api/tickets/{ticketId}/comments
/api/tickets/{ticketId}/attachments
/api/workspaces/{workspaceId}/teams
/api/workspaces/{workspaceId}/channels
/api/conversations
/api/notifications
/api/search
```

These are illustrative resource groupings. Do not implement them as final endpoint contracts without checking `backend.md`.

### 15.3 Error handling

The API should use stable machine-readable error codes and safe human-readable messages. The frontend should map expected errors to helpful UI states.

Examples of error categories:

- `VALIDATION_ERROR`
- `UNAUTHENTICATED`
- `FORBIDDEN`
- `NOT_FOUND`
- `CONFLICT`
- `FILE_TOO_LARGE`
- `UNSUPPORTED_FILE_TYPE`
- `RATE_LIMITED`
- `INTERNAL_ERROR`

Never return stack traces, SQL statements, secrets or internal infrastructure details to the browser.

---

## 16. Frontend conventions

### 16.1 Visual direction

The interface should follow the established Nexora prototype direction:

- Modern, polished SaaS appearance.
- Clean slate/zinc surface hierarchy.
- Subtle one-pixel borders.
- Inter typography.
- Rounded-xl corners.
- Soft, restrained shadows.
- Indigo/violet primary accents.
- Carefully designed light and dark themes.
- Lucide icons with consistent sizing.
- Responsive layouts and intentional empty/loading/error states.

The design should be visually coherent across dashboard, projects, tickets, boards, calendar, people, teams, messaging and settings.

### 16.2 Application shell

The main authenticated application should provide:

- Workspace switcher.
- Primary navigation.
- Sidebar that can collapse or adapt on smaller screens.
- Global search entry point.
- Notifications access.
- User profile and settings menu.
- Theme control.
- Main content area with consistent page headers and spacing.

### 16.3 Routing

Use React Router for application navigation. Separate public routes (such as login and registration) from authenticated application routes. Route guards improve navigation behavior but do not replace backend authorization.

### 16.4 Data fetching

- Use a centralized HTTP client.
- Use TanStack Query for API state, caching, pagination and mutation lifecycle.
- Invalidate or update query caches after successful mutations.
- Avoid blind retries for non-idempotent operations.
- Coordinate refresh-token handling to avoid multiple simultaneous refresh requests.
- Handle `401` and `403` differently.
- Cancel obsolete requests when navigating or changing context.

### 16.5 Forms

- Use React Hook Form for complex forms.
- Use Zod for client-side schema validation.
- Keep server validation authoritative.
- Show field-level messages where possible.
- Preserve user input when a recoverable submission error occurs.

### 16.6 Accessibility

- Use semantic HTML.
- Ensure all actions can be reached by keyboard.
- Provide visible focus states.
- Label form controls.
- Give icon-only buttons accessible names.
- Maintain sufficient color contrast.
- Respect reduced-motion preferences.
- Do not rely on color alone to communicate status.

---

## 17. Testing and quality

Testing is required for security, business rules, API contracts and core user workflows.

### 17.1 Backend testing

Use:

- JUnit 5 for unit tests.
- Mockito for isolated collaboration tests.
- Spring Boot Test for application and integration tests.
- Spring Security Test for authorization behavior.
- Testcontainers PostgreSQL for database integration tests.

Prioritize tests for:

- Authentication and refresh-token rotation.
- Workspace and project membership.
- Role-based permissions.
- Cross-workspace isolation.
- Ticket creation, update, assignment and status changes.
- Comment and attachment authorization.
- Upload size and file-type validation.
- Message and notification access.
- WebSocket authentication and destination authorization.
- Database constraints and migration behavior.

### 17.2 Frontend testing

Use a compatible test stack such as Vitest and React Testing Library. Add browser-level end-to-end tests with a tool such as Playwright when the main flows are stable.

Prioritize:

- Login and logout.
- Protected routes.
- Workspace switching.
- Project and ticket workflows.
- Board drag and drop.
- Form validation and API error display.
- Attachment upload and preview.
- Messaging and unread state.
- Notification navigation.
- Theme and responsive navigation.

### 17.3 Quality gates

Before merging a change:

1. Backend compiles.
2. Backend tests pass.
3. Frontend type-check passes.
4. Frontend lint passes.
5. Frontend tests pass.
6. Production frontend build succeeds.
7. Relevant migrations and API contracts are reviewed.
8. Authorization and tenant-isolation cases are tested.

Do not silence compiler warnings, TypeScript errors or failing tests just to make a build green. Fix the underlying issue or document a deliberate exception.

---

## 18. Build and deployment

### 18.1 Production principles

- Use a supported Java runtime.
- Build the backend as a reproducible artifact.
- Build the frontend as static assets.
- Serve the frontend through a suitable web server or hosting platform.
- Run the backend behind HTTPS through a reverse proxy or managed ingress.
- Use managed PostgreSQL where practical.
- Use private object storage for uploaded files.
- Keep secrets in a deployment secret manager.
- Configure backups and test restore procedures.
- Configure structured logs, metrics and health checks.
- Restrict Actuator endpoints to safe, authorized exposure.
- Apply database migrations as a controlled deployment step.

### 18.2 Deployment topology

A typical deployment may look like:

```text
Internet
   |
HTTPS reverse proxy / ingress
   |-------------------------------|
   |                               |
Frontend static assets        Spring Boot API
                                   |
                         |---------|----------|
                         |         |          |
                     PostgreSQL  Object     Redis
                                 Storage   (optional)
```

### 18.3 Operational checklist

- [ ] HTTPS enabled.
- [ ] Production secrets configured outside source control.
- [ ] CORS restricted to expected origins.
- [ ] Cookie and CSRF configuration reviewed.
- [ ] Database backups enabled and restore tested.
- [ ] Attachment storage private and access-controlled.
- [ ] Upload limits configured at proxy and application layers.
- [ ] Health checks configured.
- [ ] Logs do not contain passwords, tokens or sensitive file contents.
- [ ] Rate limiting configured for sensitive endpoints.
- [ ] Monitoring and alerting configured.
- [ ] Database migration procedure documented.
- [ ] Rollback procedure documented.

---

## 19. Security guidelines

Security is a cross-cutting requirement, not a final implementation phase.

### 19.1 Secrets and credentials

- Never commit `.env` files containing real secrets.
- Never place backend secrets in `VITE_*` variables.
- Never log passwords, access tokens, refresh tokens or authorization headers.
- Use a supported password encoder.
- Rotate secrets according to the deployment policy.
- Use separate credentials for development, testing and production.

### 19.2 Authorization

- Enforce access on the backend for every protected operation.
- Verify workspace and project membership.
- Check ownership and resource relationships.
- Apply the same rules to REST, WebSocket, downloads and background operations.
- Do not trust IDs supplied by the browser.
- Add tests for IDOR and cross-tenant access attempts.

### 19.3 File security

- Enforce size limits server-side.
- Allow only explicitly supported file types.
- Inspect actual content, not only extensions.
- Generate server-controlled storage keys.
- Keep files private by default.
- Authorize downloads and deletions.
- Consider malware scanning for production uploads.
- Prevent path traversal and unsafe content rendering.
- Avoid serving untrusted HTML or active content inline.

### 19.4 Web security

- Configure CORS narrowly.
- Use CSRF protection appropriate to the cookie/token model.
- Use secure cookie attributes.
- Apply request validation and rate limits.
- Return safe error messages.
- Keep dependency versions maintained.
- Use Content Security Policy and other security headers where compatible with the frontend deployment.

---

## 20. Development workflow

### 20.1 Recommended feature workflow

For each feature:

1. Review the relevant requirements in `backend.md` and `frontend.md`.
2. Confirm domain entities, relationships and permission rules.
3. Define or update the API contract.
4. Add Flyway migrations where schema changes are required.
5. Implement repository queries.
6. Implement application services and transaction boundaries.
7. Add authorization checks.
8. Implement controllers and DTOs.
9. Add backend tests, including negative permission tests.
10. Implement frontend API functions and types.
11. Implement the UI and interaction states.
12. Add frontend tests.
13. Integrate real-time events if the feature needs them.
14. Run all quality checks.
15. Update documentation.

### 20.2 Git practices

Use descriptive branch names, for example:

```text
feature/workspace-management
feature/ticket-attachments
feature/project-board
fix/refresh-token-race
docs/local-development
```

Use clear commit messages:

```text
feat: add workspace member management
fix: enforce project ticket permissions
test: cover cross-workspace ticket access
docs: document local database setup
```

Keep changes focused. Avoid mixing broad formatting changes with feature logic unless necessary.

### 20.3 API contract discipline

The backend and frontend must evolve together:

- The backend contract is authoritative for endpoint paths and payloads.
- Update frontend types when API DTOs change.
- Do not silently rename response fields.
- Document breaking changes.
- Prefer generated OpenAPI clients or schema validation if the project adopts them.
- Keep examples in this README illustrative unless explicitly marked as final.

---

## 21. Troubleshooting

### Backend cannot connect to PostgreSQL

Check:

- PostgreSQL is running.
- The database exists.
- JDBC URL, username and password are correct.
- The host and port are reachable from the backend process.
- Docker service names are used only from containers on the relevant Compose network; `localhost` means the current container when running inside Docker.

### Flyway migration fails

Check:

- The migration filename follows Flyway naming rules.
- SQL syntax is compatible with the PostgreSQL version.
- The database user has the required permissions.
- An already-applied migration was not edited.
- The Flyway PostgreSQL database module is present when required by the chosen version.

Do not manually modify Flyway history to bypass a failed migration without understanding and documenting the recovery.

### Frontend requests fail with CORS errors

Check:

- `FRONTEND_ORIGIN` matches the browser origin exactly.
- The backend CORS configuration allows the required methods and headers.
- Credentialed requests are not combined with wildcard origins.
- The frontend API base URL is correct.
- Reverse proxy behavior is not rewriting headers unexpectedly.

### Authentication repeatedly returns 401

Check:

- Access-token expiration and refresh flow.
- Refresh-token cookie attributes and browser cookie policy.
- Whether credentials are included when required.
- CSRF token/header behavior.
- Backend signing/verification configuration.
- Clock synchronization between services.

Do not respond to a `403 Forbidden` by blindly refreshing the token. A 403 normally means the user is authenticated but lacks permission.

### WebSocket does not connect

Check:

- The backend STOMP endpoint path.
- The frontend `VITE_WS_URL`.
- WebSocket upgrade support in the reverse proxy.
- Authentication handshake configuration.
- Allowed origins.
- STOMP destination names and subscription permissions.
- Whether the browser is using the correct transport (native WebSocket or SockJS, as configured).

### Attachment upload is rejected

Check:

- File size is no greater than 10 MiB per file.
- The format is on the supported allowlist.
- The backend multipart limits are consistent.
- The file's actual content type is accepted.
- The user has permission to attach files to the target ticket or comment.
- Storage is writable and has sufficient space.

### Frontend shows stale information

Check:

- Mutation success handling.
- TanStack Query invalidation keys.
- Whether the active workspace/project is included in query keys.
- WebSocket event deduplication.
- Reconnect reconciliation and refetch behavior.

---

## 22. Roadmap and implementation order

The following order reduces dependencies and makes each phase testable.

### Phase 1 — Foundation

- [ ] Repository and build setup.
- [ ] Spring Boot application and configuration profiles.
- [ ] PostgreSQL and Flyway integration.
- [ ] React, TypeScript, Vite and Tailwind setup.
- [ ] Shared visual tokens and application shell.
- [ ] Centralized error handling and logging.
- [ ] Health endpoints.

### Phase 2 — Authentication and workspaces

- [ ] User model and authentication.
- [ ] Password hashing and token lifecycle.
- [ ] Workspace creation and switching.
- [ ] Workspace membership and invitations.
- [ ] Workspace roles and authorization tests.
- [ ] Frontend auth state and protected routes.

### Phase 3 — Projects and people

- [ ] Project CRUD and project membership.
- [ ] Project roles and permission policies.
- [ ] People and Teams screens.
- [ ] Project overview and navigation.
- [ ] Search foundations.

### Phase 4 — Tickets and boards

- [ ] Ticket model and API.
- [ ] Ticket list and detail screens.
- [ ] Comments and activity history.
- [ ] Workflow/status configuration.
- [ ] Kanban board and drag-and-drop.
- [ ] Calendar integration.

### Phase 5 — Attachments

- [ ] Storage abstraction.
- [ ] Secure upload and download.
- [ ] Server-side type and size validation.
- [ ] Image, document and video presentation.
- [ ] Attachment permission and cleanup tests.

### Phase 6 — Messaging and real-time

- [ ] Channels and conversations.
- [ ] Message history and pagination.
- [ ] STOMP authentication and authorization.
- [ ] Message delivery and unread state.
- [ ] Presence and typing indicators where supported.
- [ ] Reconnect and cache reconciliation.

### Phase 7 — Notifications and polish

- [ ] Notification persistence and delivery.
- [ ] Notification center and unread count.
- [ ] Global search improvements.
- [ ] Responsive and accessibility review.
- [ ] Performance and error-state review.

### Phase 8 — Production readiness

- [ ] Security review.
- [ ] Integration and end-to-end test coverage.
- [ ] Docker production images.
- [ ] Deployment configuration.
- [ ] Monitoring, backups and restore test.
- [ ] Operational and user documentation.

---

## 23. Documentation

The repository should keep these documents aligned:

| Document | Purpose |
|---|---|
| `README.md` | Product overview, setup, architecture and developer entry point |
| `backend.md` | Detailed backend implementation contract |
| `frontend.md` | Detailed frontend implementation and UI specification |
| OpenAPI documentation | Actual REST endpoint and schema reference |
| `docs/` | Additional architecture decisions, operational procedures and feature-specific notes |

When implementation decisions change, update the relevant specification and README in the same change. Do not allow documentation to describe an obsolete stack or API.

---

## 24. Contributing

Contributions should preserve Nexora's architecture and product principles.

Before submitting a change:

- Read the relevant backend and frontend specifications.
- Keep business logic in the appropriate service layer.
- Add or update tests.
- Verify authorization and tenant isolation.
- Follow the established design system.
- Keep the frontend accessible and responsive.
- Update documentation for changed behavior or configuration.
- Do not commit credentials, generated build output or uploaded user files.

For substantial architectural changes, record the decision and its trade-offs in `docs/` before implementation.

---

## 25. License

No license has been specified yet. Until a license is added to the repository, do not assume that the code is available for redistribution or reuse. Add a `LICENSE` file before publishing the project under an open-source license.

---

**Nexora — Plan together. Build together.**
