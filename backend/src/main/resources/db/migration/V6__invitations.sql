create table invitations (
  id uuid primary key,
  workspace_id uuid not null references workspaces(id) on delete cascade,
  email varchar(320) not null,
  role varchar(16) not null check (role in ('ADMIN','MEMBER','GUEST')),
  token_hash varchar(64) not null unique,
  invited_by_id uuid not null references users(id),
  expires_at timestamptz not null,
  accepted_at timestamptz,
  revoked_at timestamptz
);
create index on invitations(workspace_id);
