# Nexora --- Frontend Implementation and UI Design Specification

> **Purpose:** This document is the implementation contract for the
> Nexora frontend. It describes both the application behavior and the
> visual design system. The UI should feel like a polished, modern SaaS
> product inspired by the clarity of Linear, the organization of Notion,
> and the collaboration patterns of Slack, while retaining a distinct
> Nexora identity.
>
> **Required stack:** React, TypeScript, Vite, Tailwind CSS, React Router,
> TanStack Query for React, Zustand (or a clearly justified lightweight
> store), Lucide React icons, a STOMP/WebSocket client, and a Markdown
> editor/renderer.
>
> **Visual requirement:** reproduce the visual language of the existing
> Nexora `index.html` prototype: clean slate/zinc surfaces, subtle
> borders, Inter typography, rounded-xl corners, soft shadows,
> indigo/violet accents, polished light and dark themes, and responsive
> layouts.

------------------------------------------------------------------------

## 1. Product experience

Nexora is a unified workspace for project delivery and team
communication. The frontend must make the following feel like one
coherent product:

-   **Projects and tickets:** create, plan, assign, track, filter, and
    discuss work.
-   **Boards:** move tickets through workflow stages using drag and
    drop.
-   **People and teams:** browse workspace members, roles, project
    membership, and presence.
-   **Messages:** use project channels and direct/group conversations.
-   **Notifications:** understand what needs attention and navigate
    directly to the relevant item.
-   **Attachments:** add and view images, documents, and short videos on
    tickets.

The app should be fast to scan. The most important information must be
visible without making every screen dense. Use progressive disclosure:
show essential information first, and reveal secondary details in
panels, menus, tabs, or modals.

------------------------------------------------------------------------

## 2. Frontend technology and project structure

### 2.1 Required technologies

- React with TypeScript in strict mode.
- Vite as the development server and build tool.
- Tailwind CSS for styling and design tokens.
- React Router for client-side routing and protected route layouts.
- TanStack Query for React for server state, caching, retries, invalidation, and pagination.
- Zustand for small shared client/UI state (active workspace, theme, session metadata, sidebar state); React Context is appropriate for narrowly scoped dependency injection.
- Lucide React icons.
- The backend uses Spring WebSocket with STOMP, not Socket.IO. Use a maintained STOMP client such as `@stomp/stompjs` (and SockJS only if the backend explicitly enables it). Do not use `socket.io-client` against a STOMP endpoint.
- `@dnd-kit` for accessible drag-and-drop interactions on boards.
- React Hook Form + Zod for forms and client-side validation.
- A Markdown editor/renderer with safe HTML handling.
- A date utility library such as date-fns.

Avoid duplicating API data in Zustand when TanStack Query can own it. Zustand is for UI/session state; TanStack Query is for remote data.

### 2.2 Suggested structure

```text
frontend/
├── public/
│   ├── favicon.svg
│   └── illustrations/
├── src/
│   ├── main.tsx
│   ├── App.tsx
│   ├── assets/styles/
│   │   ├── main.css
│   │   └── tokens.css
│   ├── router/
│   │   ├── index.tsx
│   │   └── guards.tsx
│   ├── api/
│   │   ├── http.ts
│   │   ├── errors.ts
│   │   ├── query-client.ts
│   │   ├── auth.api.ts
│   │   ├── workspaces.api.ts
│   │   ├── projects.api.ts
│   │   ├── tickets.api.ts
│   │   ├── attachments.api.ts
│   │   ├── comments.api.ts
│   │   ├── messages.api.ts
│   │   ├── notifications.api.ts
│   │   └── search.api.ts
│   ├── stores/
│   │   ├── auth.store.ts
│   │   ├── workspace.store.ts
│   │   ├── ui.store.ts
│   │   └── realtime.store.ts
│   ├── hooks/
│   │   ├── usePermissions.ts
│   │   ├── useTheme.ts
│   │   ├── useRealtime.ts
│   │   ├── useDebounce.ts
│   │   ├── useHotkeys.ts
│   │   └── useFileUpload.ts
│   ├── layouts/
│   │   ├── AuthLayout.tsx
│   │   ├── AppLayout.tsx
│   │   └── SettingsLayout.tsx
│   ├── components/
│   │   ├── ui/
│   │   ├── navigation/
│   │   ├── feedback/
│   │   ├── forms/
│   │   ├── tickets/
│   │   ├── attachments/
│   │   ├── people/
│   │   ├── messaging/
│   │   └── notifications/
│   ├── features/
│   │   ├── auth/
│   │   ├── dashboard/
│   │   ├── workspaces/
│   │   ├── projects/
│   │   ├── tickets/
│   │   ├── boards/
│   │   ├── people/
│   │   ├── messages/
│   │   ├── notifications/
│   │   ├── search/
│   │   └── settings/
│   ├── types/
│   │   ├── api.ts
│   │   ├── user.ts
│   │   ├── workspace.ts
│   │   ├── project.ts
│   │   ├── ticket.ts
│   │   ├── attachment.ts
│   │   ├── message.ts
│   │   └── notification.ts
│   └── utils/
│       ├── dates.ts
│       ├── formatting.ts
│       ├── permissions.ts
│       └── file-types.ts
├── index.html
├── package.json
├── tsconfig.json
├── vite.config.ts
└── .env.example
```

Organize components by responsibility. Avoid a single huge `App.tsx`, giant page components, and repeated one-off styling. Prefer feature-local components and custom hooks, with shared UI primitives in `components/ui`.

### 2.3 React conventions

- Use function components and hooks; do not introduce class components.
- Use TypeScript types for all API payloads, query results, component props, and mutation variables. Avoid `any`.
- Keep components focused; extract reusable stateful behavior into custom hooks.
- Use TanStack Query for API/server state and Zustand only for genuinely shared client state.
- Keep side effects in `useEffect` or dedicated hooks; ensure subscriptions and event listeners are cleaned up.
- Use React Hook Form and Zod consistently for complex forms; do not duplicate backend validation rules as the source of truth.
- Use accessible semantic HTML and ensure dialogs, menus, and drag/drop flows support keyboard interaction.

------------------------------------------------------------------------

## 3. Visual identity and design principles

### 3.1 Overall look

The product should look like a high-quality desktop SaaS workspace:

-   Minimal, calm, structured, and information-rich without visual
    clutter.
-   Persistent left navigation sidebar.
-   Compact top header with page context, search, quick actions,
    notifications, and profile.
-   Main content area with consistent horizontal alignment and generous
    but efficient spacing.
-   Panels and cards with subtle borders rather than heavy shadows.
-   Rounded corners, restrained gradients, and small motion details.
-   Strong typography hierarchy.
-   Indigo/violet as the primary interaction color, not as a background
    for every surface.
-   Clear status and priority colors used consistently.

Do not create a generic admin dashboard with large colorful cards
everywhere. Nexora should feel like a focused workspace used throughout
the day.

### 3.2 Typography

Use **Inter** as the primary font, preferably through a locally bundled
font or a controlled font provider import.

Recommended scale: - Page title: 24--28 px, weight 600--700, tight line
height. - Section title: 16--18 px, weight 600. - Card/title text:
14--16 px, weight 500--600. - Body: 14 px, weight 400--500. - Secondary
text: 12--13 px. - Metadata/labels: 11--12 px, medium weight.

Use `tabular-nums` for dates, counts, ticket numbers, and metrics where
alignment matters. Avoid tiny text below 11 px except for rare
decorative metadata.

### 3.3 Color system

Define tokens as CSS variables and map them into Tailwind. Do not
scatter arbitrary hex values throughout components.

**Light theme** - App background: very light slate/zinc (`#F8FAFC` /
`#FAFAFA` family). - Main surface: white. - Secondary surface: pale
slate (`#F1F5F9` / `#F4F4F5` family). - Elevated surface: white with
subtle shadow. - Border: `#E2E8F0` / `#E4E4E7`. - Main text: `#18181B` /
`#0F172A`. - Secondary text: `#64748B`. - Muted text: `#94A3B8`. -
Primary: indigo/violet (`#6366F1` or a carefully chosen
violet-indigo). - Primary hover: deeper indigo (`#4F46E5`). - Focus
ring: primary with restrained opacity.

**Dark theme** - App background: deep zinc/slate (`#09090B` / `#0F172A`
family). - Main surface: `#18181B` / `#111827`. - Secondary surface:
`#202127` / `#1E293B`. - Elevated surface: `#27272A` with soft shadow. -
Border: `#27272A` / `#334155`. - Main text: `#F4F4F5`. - Secondary text:
`#A1A1AA`. - Muted text: `#71717A`. - Primary: lighter indigo/violet
(`#818CF8` / `#A78BFA`). - Primary hover: `#6366F1`.

Status colors must remain legible in both themes: - Backlog: neutral
slate. - To Do: blue. - In Progress: indigo. - In Review: amber. - Done:
emerald.

Priority: - Low: slate. - Medium: blue. - High: orange. - Urgent: red.

Use colored badges with a pale tinted background and readable text.
Never rely on color alone: include labels or icons.

### 3.4 Borders, radii, and shadows

-   Standard border: 1 px, low-contrast slate/zinc.
-   Standard card radius: 12 px (`rounded-xl`).
-   Larger modal/panel radius: 14--16 px (`rounded-2xl`).
-   Small controls: 8--10 px.
-   Prefer subtle shadows (`shadow-sm`) for popovers, menus, and
    elevated panels.
-   Most cards should rely on border and surface contrast, not large
    shadows.
-   Use consistent separators and avoid double borders where adjacent
    panels meet.

### 3.5 Spacing

Use a consistent 4 px base scale: - 4 px: icon/text micro-gap. - 8 px:
compact control gap. - 12 px: standard component gap. - 16 px: card
padding / standard layout gap. - 20--24 px: section spacing. - 28--32
px: major page section separation.

Keep dense data tables compact but readable. Do not add large empty
padding to screens that contain operational data.

### 3.6 Icons

Use Lucide React icons consistently: - Typical size: 16 px for controls,
18 px for navigation, 20 px for prominent actions. - Use stroke width
around 1.8--2. - Avoid mixing emoji with Lucide icons in the core
product UI. - Icon-only buttons must have accessible labels/tooltips. -
Keep icon style and sizing consistent.

### 3.7 Motion

Motion should make the interface feel responsive, not playful or
distracting: - 120--180 ms for hover/focus transitions. - 160--220 ms
for menus and popovers. - 180--260 ms for modals and side panels. - Use
opacity and small translate/scale changes. - Respect
`prefers-reduced-motion`. - Avoid animating large layout changes
unnecessarily. - Dragging cards should show a clear lifted state and
insertion indicator.

------------------------------------------------------------------------

## 4. Application shell

### 4.1 Desktop layout

The standard authenticated layout has: 1. Left sidebar, approximately
248--272 px wide, collapsible to icon rail. 2. Main content region. 3.
Optional right detail panel or inspector for selected ticket/message
details. 4. Top header, approximately 56--64 px high.

Sidebar and topbar should remain stable while page content changes. Use
nested routes and preserve scroll position where sensible.

### 4.2 Sidebar

Top section: - Nexora logo and workspace name. - Workspace switcher
dropdown. - Collapse/expand control.

Primary navigation: - Overview - My Issues - Projects - Board
(contextual to selected project) - Calendar - Messages - People & Teams

Lower section: - Notifications with unread count. - Settings. -
Help/documentation link if available. - Current user avatar and profile
menu.

Project navigation: - A collapsible "Projects" section. - Each project
row includes a small icon/color marker and project name. - Selected
project has a soft indigo surface and clear active marker. - Project
submenu can expose Overview, Board, List, and Activity.

Sidebar behavior: - On desktop, collapsible. - On tablet, icon rail or
overlay. - On mobile, slide-over drawer. - Persist collapsed state in
local UI preferences. - Tooltips appear on collapsed navigation icons.

### 4.3 Topbar

Include: - Breadcrumb/page title or project context. - Global search
trigger with keyboard shortcut hint (`Ctrl/Cmd + K`). - Optional
quick-create button. - Notifications button with unread badge. - Theme
toggle (or theme option in profile menu). - User avatar/profile menu.

Avoid overcrowding. On narrow screens, collapse secondary actions into
an overflow menu.

### 4.4 Content width

-   Dashboard and board can use full available width.
-   Forms and settings should have a readable maximum width.
-   Ticket details should use a wide two-column layout when space
    allows.
-   On smaller screens, stack columns and convert side panels into
    full-screen or bottom-sheet experiences.

------------------------------------------------------------------------

## 5. Design system components

Build reusable primitives before feature screens.

### 5.1 Buttons

Variants: - Primary: indigo filled. - Secondary: neutral surface with
border. - Ghost: transparent, hover surface. - Destructive: red, used
sparingly. - Link: text treatment.

Sizes: - Small: 32 px. - Default: 36--40 px. - Large: 44 px.

All buttons need: - hover, active, focus-visible, disabled, and loading
states; - accessible text or `aria-label`; - stable width during loading
where possible.

### 5.2 Inputs

-   Height 36--40 px.
-   Subtle border.
-   Clear focus ring.
-   Placeholder in muted color.
-   Error state with inline message and icon.
-   Labels always visible; do not rely on placeholder as label.
-   Support keyboard navigation and autofill.

### 5.3 Cards and panels

-   White/dark surface.
-   1 px border.
-   12 px radius.
-   16 px default padding.
-   Header with title, optional description, and actions.
-   Avoid nesting too many cards inside cards.

### 5.4 Badges and chips

Use for: - ticket status; - priority; - issue type; - project labels; -
roles; - unread indicators.

Badges should be compact, consistent, and not oversized. Use semantic
color tokens.

### 5.5 Avatars

-   24 px in compact lists.
-   32 px in standard rows.
-   40 px in profile/context panels.
-   Support image and initials fallback.
-   Show presence dot only where presence is meaningful.
-   Include accessible user name.

### 5.6 Menus, popovers, and dialogs

-   Menus align to trigger and remain within viewport.
-   Dialogs have clear title, concise description, and footer actions.
-   Destructive actions require confirmation.
-   Close on Escape and appropriate outside click.
-   Trap focus while modal is open and return focus on close.
-   Use consistent overlay opacity in both themes.

### 5.7 Feedback states

Every data-driven page must have: - skeleton/loading state; - empty
state with a useful next action; - error state with retry; - success
feedback for mutations; - disabled state when user lacks permission.

Use toast notifications for brief confirmations, not for important
persistent information.

------------------------------------------------------------------------

## 6. Routing and navigation model

Suggested routes:

``` text
/login
/register
/forgot-password
/reset-password

/app
/app/overview
/app/my-issues
/app/calendar
/app/messages
/app/messages/:conversationId
/app/people

/app/workspaces/:workspaceId
/app/workspaces/:workspaceId/settings
/app/workspaces/:workspaceId/members

/app/projects/:projectId
/app/projects/:projectId/overview
/app/projects/:projectId/board
/app/projects/:projectId/list
/app/projects/:projectId/calendar
/app/projects/:projectId/activity
/app/projects/:projectId/settings
/app/projects/:projectId/members

/app/tickets/:ticketId
/app/settings/profile
/app/settings/preferences
/app/settings/notifications
```

Route guards: - Unauthenticated users go to login. - Authenticated users
visiting login/register are redirected to app. - Workspace/project
routes require accessible membership. - UI guards improve UX, but
backend authorization remains authoritative. - On 401, attempt one
refresh flow, then clear session and redirect. - Preserve intended
destination after login where safe.

------------------------------------------------------------------------

## 7. Authentication screens

### 7.1 Login

Visual: - Minimal centered auth card. - Nexora logo and concise welcome
copy. - Email and password fields. - Show/hide password control. -
Remember-me only if compatible with token strategy. - Forgot password
link. - Primary sign-in button. - Register link. - Clear loading and
error states.

### 7.2 Registration

Fields: - Display name. - Email. - Password. - Confirm password if
desired. - Terms acknowledgement only if actual terms are provided.

Validation: - Inline field errors. - Password strength guidance without
overly complex rules. - Prevent duplicate submission.

### 7.3 Session handling

-   Keep short-lived access token in memory where feasible.
-   Prefer HttpOnly secure refresh cookie managed by backend.
-   Central HTTP client handles 401 refresh and retries a request once.
-   Avoid refresh loops.
-   Logout clears client cache and session state.
-   Never log tokens.

------------------------------------------------------------------------

## 8. Overview dashboard

The dashboard should answer: "What needs my attention today?"

### 8.1 Layout

Header: - "Good morning/afternoon" or neutral welcome. - Date/context. -
Quick create action.

Main content: - Compact metric row: - My open issues - In progress - Due
soon - Overdue - "My work" list with assigned tickets. - "Upcoming
deadlines" panel. - "Recent activity" feed. - "Projects" overview with
progress. - "Unread messages" or recent conversations.

Do not overload the page with too many charts. Prioritize actionable
lists.

### 8.2 Ticket row

Show: - ticket key; - title; - project marker/name; - status; -
priority; - assignee avatar (when useful); - due date; - overdue
indicator.

Clicking opens ticket detail. Row menus provide permitted quick actions.

### 8.3 Empty state

If no assigned issues: - friendly but restrained illustration/icon; -
text explaining no assigned work; - link to projects or ticket search; -
do not show fake data in production.

------------------------------------------------------------------------

## 9. Projects

### 9.1 Project list

Display project cards or compact rows: - project icon/color; - name and
key; - short description; - member avatars; - open/done ticket counts; -
last activity.

Provide search, sort, and create-project action if permitted.

### 9.2 Project overview

Header: - project icon, name, key; - project menu; - members; - primary
"Create ticket" action if allowed.

Content: - project summary; - progress overview; - ticket status
distribution; - recently updated tickets; - upcoming deadlines; -
activity stream.

### 9.3 Project settings

Tabs or sections: - General - Members and roles - Workflow/board -
Notifications (if project-level preferences exist) - Danger zone

Show only actions the current user can perform. Explain disabled
permission states when useful.

------------------------------------------------------------------------

## 10. Tickets: core interaction and visual design

Ticket creation and ticket detail are central workflows. Make them
polished and efficient.

### 10.1 Create ticket dialog

Open from global quick-create or project context.

Fields: - Project (preselected when opened from a project). - Type:
Task, Bug, Story, Epic. - Title (required). - Description (Markdown
editor). - Priority: Low, Medium, High, Urgent. - Status (default
Backlog or To Do according to project workflow). - Assignee. - Labels. -
Start date. - Due date. - Story points. - Parent issue (optional). -
Attachments (optional).

Layout: - Modal width around 680--760 px on desktop. - Title field
prominent. - Type and priority compact selectors. - Description editor
full width. - Assignee and date fields in a responsive grid. -
Attachment dropzone near the bottom. - Footer with Cancel and Create
ticket.

Validation: - Required title. - Title length. - Due date not before
start date. - File validation. - Prevent duplicate submission. -
Preserve entered values if server returns validation error.

### 10.2 Ticket detail

Use a large detail panel or dedicated route. Recommended desktop layout:

**Main column** - Breadcrumb/project context. - Ticket key and type
icon. - Editable title. - Status and priority controls. -
Description/Markdown content. - Attachments gallery/list. - Subtasks. -
Comments and activity timeline.

**Right sidebar** - Assignee. - Reporter. - Priority. - Status. -
Labels. - Story points. - Start/due dates. - Created/updated metadata. -
Project context.

On mobile, show a compact header and put properties in a collapsible
details section.

### 10.3 Ticket title and inline editing

-   Click or keyboard focus to edit.
-   Save on Enter where appropriate, blur, or explicit save.
-   Escape cancels.
-   Show subtle edit affordance on hover/focus.
-   Optimistically update only when rollback is available.
-   Display saving/saved/error status unobtrusively.

### 10.4 Description editor

-   Support Markdown headings, lists, emphasis, links, code blocks, and
    quotes.
-   Toolbar should be compact.
-   Provide preview mode.
-   Sanitize rendered HTML.
-   Autosave only if backend contract supports drafts; otherwise
    explicit Save/Cancel.
-   Avoid losing text on network failure.

### 10.5 Comments and activity

Separate: - Comments: user-authored discussion. - Activity:
system-generated history such as status changes, assignments, priority
changes, attachment additions.

Comment composer: - Avatar; - multiline input; - formatting controls; -
submit button; - optional attachment support if backend enables it.

Show edit/delete actions only for authorized users. Keep deleted content
behavior clear.

------------------------------------------------------------------------

## 11. Ticket attachments --- required behavior

Attachments are a required part of the ticket experience.

### 11.1 Supported formats and size

Maximum file size: **10 MB per file (10 MiB / 10,485,760 bytes)**.

Initial allowlist: - Images: PNG, JPG, JPEG, GIF, WEBP. - Documents:
PDF, DOC, DOCX, XLS, XLSX, PPT, PPTX, TXT, CSV. - Videos: MP4, WEBM,
MOV.

Allow multiple files per ticket. Recommended initial maximum: 20
attachments per ticket, subject to backend policy. Display the per-file
size limit near the upload area.

Do not claim a file is safe solely because its extension matches. The
backend is authoritative for validation.

### 11.2 Upload interaction

Provide a reusable `AttachmentUploader` component.

Features: - drag-and-drop; - click-to-browse; - multi-file selection; -
per-file progress; - queued/uploading/success/error states; - retry
failed upload; - remove queued file; - cancel upload where supported; -
duplicate filename handling; - accessible keyboard operation.

Before upload: - check file size client-side; - check extension against
allowed list; - show a clear error if over 10 MB; - do not block the
user from seeing server-side validation errors.

Suggested messages: - "This file is larger than 10 MB." - "This file
type is not supported." - "Upload failed. Try again." - "Your file was
uploaded."

Do not silently skip rejected files. Show which files failed and why.

### 11.3 Attachment presentation

**Images** - Show thumbnail previews. - Use a responsive grid with
consistent aspect ratios. - Clicking opens a lightbox. - Lightbox
supports next/previous, close, Escape, and accessible image description
based on filename. - Do not stretch images; use `object-fit: cover` for
thumbnails and `contain` for full preview.

**Documents** - Show file-type icon, filename, formatted size, and
download action. - PDF may have an inline preview if a safe viewer is
available. - Office documents should be downloadable; do not imply they
can be edited in Nexora.

**Videos** - Show video thumbnail or a clear video tile with play
affordance. - Use native video playback controls. - Do not autoplay. -
Set `preload="metadata"` or `none`. - Support MP4/WebM/MOV only where
browser playback is supported; if a browser cannot play a format, show
download action. - Keep video within responsive container.

**All attachments** - Display uploader and upload date where useful. -
Provide download action. - Provide delete/remove action only when
permitted. - Use safe fallback icon for unknown response metadata. - Do
not expose raw storage keys.

### 11.4 Upload API integration

Use:

``` http
POST /api/tickets/{ticketId}/attachments
Content-Type: multipart/form-data
file=<binary>
```

Then:

``` http
GET /api/tickets/{ticketId}/attachments
GET /api/attachments/{attachmentId}/download
DELETE /api/attachments/{attachmentId}
```

Use `FormData`; do not manually set multipart boundary. The HTTP client
should let the browser set the content type boundary.

For progress, use an HTTP client that supports upload progress events
(e.g. Axios) or an equivalent implementation. Keep upload state per
file. After successful upload, invalidate/refetch ticket attachments or
insert the returned attachment metadata into the query cache.

### 11.5 Attachment component breakdown

-   `AttachmentUploader.tsx`
-   `AttachmentQueueItem.tsx`
-   `AttachmentGallery.tsx`
-   `AttachmentGrid.tsx`
-   `AttachmentListItem.tsx`
-   `AttachmentPreviewDialog.tsx`
-   `ImageLightbox.tsx`
-   `VideoPreview.tsx`
-   `FileTypeIcon.tsx`

Keep upload validation helpers in `utils/file-types.ts` and upload state
logic in `useFileUpload.ts`.

------------------------------------------------------------------------

## 12. Board / Kanban

### 12.1 Board layout

-   Horizontal columns for Backlog, To Do, In Progress, In Review, Done.
-   Column header shows status name and ticket count.
-   Optional WIP indicator.
-   Cards are compact and consistent.
-   Horizontal scrolling when columns exceed viewport.
-   Board toolbar includes filters, grouping, and quick create.

### 12.2 Ticket card

Show: - ticket key; - title; - type icon; - priority marker; - assignee
avatar; - due date when present; - label chips only when space allows; -
attachment/comment indicators where useful.

Avoid showing every field on the card. Hover reveals secondary actions.

### 12.3 Drag and drop

-   Drag card to another column.
-   Show insertion line/placeholder.
-   Lifted card gets subtle shadow and slight scale.
-   On drop, call board reorder endpoint.
-   Optimistically update UI.
-   Roll back if API fails and show toast.
-   Prevent dragging if user cannot change status.
-   Keyboard-accessible alternative: card menu with "Move to..."
    actions.
-   Do not permit cross-project moves unless explicitly supported.

### 12.4 Board filters

-   Assignee.
-   Priority.
-   Type.
-   Label.
-   Due date.
-   Search.

Filters should be reflected in URL query parameters where useful so
links can be shared and browser back/forward works.

------------------------------------------------------------------------

## 13. My Issues and ticket list

Provide a dense, useful table/list view.

Columns: - Key - Title - Project - Status - Priority - Assignee - Due
date - Updated

Features: - search; - filters; - sortable columns; - pagination or
virtualized rows if needed; - saved filter presets only if implemented
in backend; - row selection for permitted bulk actions; - responsive
card layout on small screens.

Keep table headers sticky when scrolling a long list. Use subtle row
hover. Avoid heavy grid lines.

------------------------------------------------------------------------

## 14. Calendar

Show project/workspace tickets with start or due dates.

Views: - Month. - Week. - Agenda/list.

Calendar item: - ticket key and short title; - project/status marker; -
due date; - click opens ticket.

Features: - filter by project, assignee, status; - distinguish start
date from due date; - overdue items clearly marked; - timezone-aware
date display using user preference; - drag to reschedule only if backend
permissions and update semantics support it.

Do not invent calendar events if only ticket dates are available. If
events become a separate entity later, document that separately.

------------------------------------------------------------------------

## 15. People & Teams

This is a real functional destination, not a decorative nav item.

### 15.1 People directory

Show: - avatar; - display name; - presence (online/away/offline if
available); - workspace role; - projects in common or project membership
summary; - actions based on permissions.

Features: - search by name; - filter by role; - filter by project; -
open profile detail; - invite member for authorized users.

### 15.2 Member detail

Display: - avatar and name; - profile/bio; - workspace role; - project
memberships; - assigned tickets; - recent activity where permitted.

Avoid exposing private information such as email to users without
permission.

### 15.3 Roles

Workspace roles: - Owner - Administrator - Member - Guest

Project roles: - Project Admin - Project Manager - Developer - Viewer

Use clear labels in the UI. Do not merge workspace and project roles
into one selector. Show role scope in dialogs and tables.

### 15.4 Invitations

Invitation dialog: - email; - workspace role; - optional project and
project role; - optional message if supported.

Show pending invitations and expiry. Allow revoke/resend only for
authorized roles. Handle expired or already-used invitation responses
clearly.

------------------------------------------------------------------------

## 16. Messaging

### 16.1 Messages page layout

Three-zone desktop layout: 1. Left conversation/channel list. 2. Main
message timeline. 3. Optional details/member panel.

Keep it visually consistent with the app shell.

### 16.2 Channel list

-   Sections: starred, project channels, direct messages.
-   Unread count.
-   Last message preview.
-   Presence indicator for DMs.
-   Search/filter channels and people.
-   Selected conversation uses a soft primary tint.

### 16.3 Message timeline

-   Group consecutive messages from the same sender.
-   Avatar and sender name at group start.
-   Timestamp in subtle metadata.
-   Hover actions: reply, react (if supported), edit/delete if
    permitted.
-   Unread divider.
-   Scroll-to-latest affordance.
-   Loading older messages when scrolling upward.

### 16.4 Composer

-   Multiline text input.
-   Enter sends; Shift+Enter adds newline (make this discoverable).
-   Attachments only if message attachment endpoint is implemented.
-   Emoji picker if included.
-   Disabled state if user cannot post.
-   Clear sending and failed states.

### 16.5 Real-time

-   New messages appear without refresh.
-   Typing indicator.
-   Presence updates.
-   Read receipts if implemented.
-   Reconnect indicator and retry behavior.
-   Do not duplicate messages when REST response and WebSocket event
    both arrive; deduplicate by message ID.

------------------------------------------------------------------------

## 17. Notifications

### 17.1 Notification center

-   Bell icon with unread count.
-   Popover for recent notifications.
-   Full notifications page.
-   Mark one as read.
-   Mark all as read.
-   Filter by unread/all or type if supported.

Notification row: - actor avatar or event icon; - concise message; -
relative timestamp; - unread dot; - click navigates to referenced
ticket, comment, project, or conversation.

### 17.2 Notification types

-   Ticket assigned.
-   Ticket mentioned.
-   Ticket status changed.
-   Ticket priority changed.
-   Comment added/mentioned.
-   Message received/mentioned.
-   Workspace/project invitation.
-   Ticket due soon/overdue.

Do not display notifications for resources the current user cannot
access. Handle deleted resources gracefully.

### 17.3 Preferences

Allow users to configure notification preferences if backend supports
them. Clearly distinguish in-app and email preferences.

------------------------------------------------------------------------

## 18. Global search and quick actions

### 18.1 Search command palette

Open via topbar or `Ctrl/Cmd + K`.

Search categories: - Tickets. - Projects. - People. - Messages (if
supported by backend search).

UI: - centered command palette; - input focused on open; - grouped
results; - keyboard up/down navigation; - Enter opens selected result; -
Escape closes; - recent searches only if local persistence is
appropriate.

Debounce input and cancel stale requests. Show loading, no-results, and
error states.

### 18.2 Quick create

Quick-create menu can create: - Ticket. - Project (permission-gated). -
Channel (permission-gated).

When opened from a project, preselect the project.

------------------------------------------------------------------------

## 19. State management and API integration

### 19.1 Server state

Use TanStack Query for: - workspaces; - members; - projects; -
tickets; - ticket detail; - comments; - attachments; - board; -
messages; - notifications; - search.

Use query keys that include workspace/project/entity IDs. Invalidate the
narrowest affected queries after mutation.

### 19.2 Client state

Use Zustand for: - authenticated user/session metadata; - active
workspace; - theme; - sidebar state; - open dialogs/panels where
global; - WebSocket connection status.

Avoid storing duplicate server lists in Zustand.

### 19.3 HTTP client

Centralize: - base URL from environment; - credentials/cookie
behavior; - JSON parsing; - error normalization; - refresh-token
handling; - request cancellation; - upload progress where needed.

Do not retry non-idempotent mutations blindly. For a 401: 1. Attempt
refresh once. 2. Retry original request once if refresh succeeds. 3. If
refresh fails, clear auth state and redirect to login.

### 19.4 Error handling

Map API error codes to friendly messages: - `VALIDATION_ERROR`: show
field-level messages. - `UNAUTHENTICATED`: refresh or redirect. -
`FORBIDDEN`: show permission explanation. - `NOT_FOUND`: show
unavailable/deleted state. - `FILE_TOO_LARGE`: show 10 MB per-file
message. - `UNSUPPORTED_FILE_TYPE`: show supported formats. -
`RATE_LIMITED`: ask user to wait.

Keep technical details in development logs, not user-facing toast
messages.

------------------------------------------------------------------------

## 19.5 Spring Boot API integration

The frontend must integrate with the Java/Spring Boot API described in `backend.md`.

- Use the exact REST paths, request/response DTOs, pagination conventions, and error envelope defined in `backend.md`; do not invent parallel endpoint names.
- Configure the API base URL through `VITE_API_BASE_URL`.
- Follow the backend refresh-token cookie strategy. If refresh tokens are Secure/HttpOnly cookies, send requests with credentials enabled and implement the CSRF header/token flow specified by the backend. Keep short-lived access tokens in memory where required; never persist long-lived secrets in localStorage.
- The backend uses Spring WebSocket with STOMP, not Socket.IO. Connect using `@stomp/stompjs` to the configured endpoint, authenticate according to the backend contract, subscribe only to destinations authorized for the current user, and unsubscribe/close cleanly on logout or workspace changes.
- Treat REST as the source of truth. WebSocket messages update or invalidate TanStack Query caches; they are not a substitute for successful REST mutations.
- Handle Spring Security `401` and `403` responses distinctly. A `401` may trigger one coordinated refresh attempt; a `403` must not trigger refresh.
- Upload attachments using `multipart/form-data` and the backend's exact field names. Display the backend's per-file 10 MiB limit and handle server-side validation errors even if client validation passes.

## 20. Real-time frontend integration

Connect after authentication and disconnect on logout.

Subscribe only to STOMP destinations the backend authorizes. The client must not
assume it can subscribe to any destination.

Events: - ticket created/updated/deleted; - comment created; -
attachment created; - notification created/read; - message
created/updated/deleted; - presence updated; - channel updated.

On event: - update query cache if payload is complete and safe; -
otherwise invalidate relevant query; - deduplicate by entity/event ID; -
avoid showing duplicate toasts; - pause or reduce noisy updates while
user is typing.

On reconnect: - refresh unread notification count; - refetch active
conversation/ticket; - reconcile message history; - show small
connection status indicator if offline.

------------------------------------------------------------------------

## 21. Responsive design

### Desktop (≥ 1280 px)

-   Full sidebar.
-   Full topbar.
-   Multi-column dashboard and ticket detail.
-   Three-column messaging where useful.
-   Board columns visible with horizontal scroll.

### Tablet (768--1279 px)

-   Collapsed sidebar or overlay.
-   Two-column layouts where possible.
-   Ticket properties in collapsible panel.
-   Message details panel hidden by default.

### Mobile (\< 768 px)

-   Sidebar becomes slide-over drawer.
-   Topbar actions collapse.
-   One-column page layouts.
-   Ticket detail becomes stacked sections.
-   Board supports horizontal swipe/scroll.
-   Messaging uses conversation list and conversation detail as separate
    screens.
-   Touch targets at least 40--44 px.
-   Avoid hover-only actions; provide visible menus.

Test at common widths, not only one desktop viewport.

------------------------------------------------------------------------

## 22. Accessibility

-   Semantic HTML.
-   Keyboard navigation for all core workflows.
-   Visible focus rings.
-   Dialog focus management.
-   Labels for all form controls.
-   Accessible names for icon-only buttons.
-   Sufficient contrast in both themes.
-   Do not rely on color alone for status/priority.
-   Reduced-motion support.
-   Screen-reader announcements for upload progress and drag/drop
    result.
-   Keyboard alternative to drag/drop.
-   Use correct heading hierarchy.

------------------------------------------------------------------------

## 23. Performance

-   Lazy-load route chunks.
-   Avoid loading all messages or tickets at once.
-   Use server pagination/cursor pagination.
-   Debounce search.
-   Use image thumbnails where possible.
-   Avoid rendering large attachment lists or message histories without
    virtualization if performance becomes an issue.
-   Cache stable data with TanStack Query.
-   Cancel stale requests.
-   Use optimistic updates only where rollback behavior is implemented.
-   Keep bundle size reasonable; do not import entire icon or utility
    libraries unnecessarily.

------------------------------------------------------------------------

## 24. Theme and preferences

Support: - Light. - Dark. - System.

Persist user preference locally and, if backend profile preference is
supported, synchronize it. Avoid flash of incorrect theme on initial
load. Use a root class or data attribute and tokenized CSS.

All components must be tested in both themes: - popovers; - dialogs; -
dropdowns; - upload states; - tables; - board cards; - badges; -
markdown rendering; - video and image previews.

------------------------------------------------------------------------

## 25. Security considerations

-   Never treat frontend permission checks as authoritative.
-   Do not expose refresh tokens to JavaScript if using HttpOnly cookie
    strategy.
-   Do not render unsanitized HTML from Markdown.
-   Avoid `v-html` unless content is sanitized with a vetted sanitizer.
-   Do not expose private storage keys.
-   Use backend-authorized download endpoints.
-   Validate upload size/type client-side for UX, but trust backend
    result.
-   Do not store passwords or tokens in logs.
-   Avoid leaking private user email or workspace data in search
    results.
-   Escape user-generated text in all contexts.

------------------------------------------------------------------------

## 26. Testing strategy

### 26.1 Unit tests

Test: - file type/size helpers; - date formatting and overdue logic; -
permission-driven visibility; - API error mapping; - query key
helpers; - state/custom hook behavior.

### 26.2 Component tests

Test: - buttons and inputs; - dialogs and menus; - ticket card; - ticket
form; - attachment uploader; - attachment gallery; - image lightbox; -
video preview; - role selector; - notification row; - message composer.

Attachment tests: - exactly 10 MiB passes client validation; - 10 MiB +
1 byte is rejected; - unsupported extension is rejected; - multiple
files can be queued; - one failed upload does not hide successful
uploads; - retry works; - upload progress and error state are
accessible.

### 26.3 End-to-end tests

Core flows: 1. Login and logout. 2. Switch workspace. 3. Browse
projects. 4. Create ticket. 5. Edit ticket and change status. 6. Drag
ticket across board columns. 7. Add comment. 8. Upload image, document,
and video. 9. Preview image and play supported video. 10. Download
document. 11. Attempt upload over 10 MB and see clear rejection. 12.
Search for a ticket. 13. Open People & Teams and inspect members/roles.
14. Send and receive a message. 15. Mark notification as read. 16.
Verify Viewer cannot see or use create/edit actions.

Use mocked API responses for component tests and a real test backend for
end-to-end authorization flows.

------------------------------------------------------------------------

## 27. Implementation phases

### Phase 1 --- Design system and app shell

-   Tailwind tokens and theme.
-   Typography, buttons, inputs, cards, badges, dialogs, menus.
-   Sidebar, topbar, responsive shell.
-   Router and authenticated layout.

Acceptance: consistent polished shell in light/dark mode and responsive
behavior.

### Phase 2 --- Authentication and workspace

-   Login/register/refresh/logout.
-   Workspace switcher.
-   Workspace settings and member list.
-   Role-aware navigation.

Acceptance: session survives refresh appropriately; unauthorized routes
are guarded.

### Phase 3 --- Projects and tickets

-   Project list and overview.
-   Ticket create/detail/edit.
-   Comments and activity.
-   My Issues and list view.

Acceptance: core ticket workflows work against backend API, with
loading/error/empty states.

### Phase 4 --- Board and calendar

-   Kanban board and drag/drop.
-   Filters.
-   Calendar views and date navigation.

Acceptance: board changes persist and recover on failure; calendar links
to tickets.

### Phase 5 --- Attachments

-   Upload queue and progress.
-   Image gallery/lightbox.
-   Document rows/download.
-   Video preview.
-   Per-file 10 MB UX validation and backend error handling.

Acceptance: all supported types can be uploaded, displayed, and accessed
according to permission.

### Phase 6 --- People, messages, notifications

-   People & Teams.
-   Channels and DMs.
-   Real-time updates.
-   Notification center and preferences.

Acceptance: live events update the UI without duplicate messages or
unauthorized data exposure.

### Phase 7 --- Polish and quality

-   Responsive refinements.
-   Accessibility.
-   Keyboard shortcuts.
-   Performance.
-   E2E tests.
-   Error and edge-case review.

Acceptance: all primary flows work on desktop/tablet/mobile and in
light/dark themes.

------------------------------------------------------------------------

## 28. Definition of done

A frontend feature is complete only when: 1. It follows the design
tokens and component conventions. 2. It works in light and dark themes.
3. It is responsive. 4. It has loading, empty, error, and success
states. 5. It is keyboard accessible. 6. It respects backend permissions
in the UI. 7. It uses typed API contracts. 8. It handles network errors
and retries appropriately. 9. It has component or E2E coverage
appropriate to risk. 10. It does not contain fake production data or
dead navigation links. 11. It does not silently discard user input or
failed uploads. 12. It matches the backend API contract in `backend.md`.

------------------------------------------------------------------------

## 29. Claude implementation instructions

Before implementation: - inspect the existing frontend and the current
`index.html` prototype; - preserve its visual identity and improve
consistency rather than redesigning it arbitrarily; - use React +
TypeScript + Tailwind; - build reusable design-system components before
duplicating UI; - keep pages focused and move reusable behavior into
custom hooks; - use TanStack Query for API/server state; - keep
permission checks centralized; - ensure People & Teams is a fully
working route; - implement attachment upload with the exact 10 MB
per-file limit; - do not fake successful API operations when the backend
is unavailable; - use realistic mock data only in an explicitly marked
development/demo mode; - do not leave buttons or navigation items
inert; - document any backend contract mismatch instead of silently
inventing endpoints.

The final result should be a polished, working React application connected
to the backend contract in `backend.md`, not a static mockup.
