create table attachments (
  id uuid primary key,
  ticket_id uuid not null references tickets(id) on delete cascade,
  uploaded_by_id uuid not null references users(id),
  filename varchar(200) not null,
  content_type varchar(100) not null,
  size_bytes bigint not null
);
create index on attachments(ticket_id);
