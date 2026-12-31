create table conversations (
  id uuid primary key,
  workspace_id uuid not null references workspaces(id) on delete cascade,
  type varchar(8) not null check (type in ('DIRECT','GROUP')),
  direct_key varchar(120) unique
);
create table conversation_members (
  conversation_id uuid not null references conversations(id) on delete cascade,
  user_id uuid not null references users(id),
  last_read_at timestamptz,
  primary key (conversation_id, user_id)
);
create table messages (
  id uuid primary key,
  conversation_id uuid not null references conversations(id) on delete cascade,
  sender_id uuid not null references users(id),
  body varchar(5000) not null,
  created_at timestamptz not null default now()
);
create index on messages(conversation_id, created_at);
create table notifications (
  id uuid primary key,
  user_id uuid not null references users(id),
  text varchar(300) not null,
  read_at timestamptz,
  created_at timestamptz not null default now()
);
create index on notifications(user_id, created_at);
