create table workspaces (
  id uuid primary key,
  name varchar(120) not null,
  slug varchar(140) not null unique,
  created_by_id uuid not null references users(id)
);
create table workspace_members (
  id uuid primary key,
  workspace_id uuid not null references workspaces(id) on delete cascade,
  user_id uuid not null references users(id),
  role varchar(16) not null check (role in ('OWNER','ADMIN','MEMBER','GUEST')),
  unique (workspace_id, user_id)
);
create table projects (
  id uuid primary key,
  workspace_id uuid not null references workspaces(id) on delete cascade,
  name varchar(120) not null,
  key varchar(10) not null,
  visibility varchar(16) not null check (visibility in ('WORKSPACE','PRIVATE')),
  created_by_id uuid not null references users(id),
  unique (workspace_id, key)
);
create table project_members (
  id uuid primary key,
  project_id uuid not null references projects(id) on delete cascade,
  user_id uuid not null references users(id),
  role varchar(20) not null check (role in ('PROJECT_ADMIN','PROJECT_MANAGER','DEVELOPER','VIEWER')),
  unique (project_id, user_id)
);
