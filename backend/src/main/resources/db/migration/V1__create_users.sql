create table users (
  id uuid primary key,
  email varchar(320) not null unique check (email = lower(email)),
  password_hash varchar(255) not null,
  display_name varchar(120) not null,
  timezone varchar(64) not null default 'UTC',
  is_active boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
