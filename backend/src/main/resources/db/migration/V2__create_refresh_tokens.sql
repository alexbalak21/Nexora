create table refresh_tokens (
  id uuid primary key,
  user_id uuid not null references users(id) on delete cascade,
  family_id uuid not null,
  token_hash varchar(64) not null unique,
  expires_at timestamptz not null,
  revoked_at timestamptz
);
create index on refresh_tokens(family_id);
