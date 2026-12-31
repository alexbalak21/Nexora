alter table projects add column next_ticket_number int not null default 1;
create table tickets (
  id uuid primary key,
  project_id uuid not null references projects(id) on delete cascade,
  number int not null,
  title varchar(200) not null,
  priority varchar(8) not null check (priority in ('LOW','MEDIUM','HIGH','URGENT')),
  status varchar(12) not null check (status in ('BACKLOG','TODO','IN_PROGRESS','IN_REVIEW','DONE')),
  version bigint not null,
  unique (project_id, number)
);
create table comments (
  id uuid primary key,
  ticket_id uuid not null references tickets(id) on delete cascade,
  author_id uuid not null references users(id),
  body varchar(5000) not null,
  created_at timestamptz not null
);
create index on comments(ticket_id, created_at);
