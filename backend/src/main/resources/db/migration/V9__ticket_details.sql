alter table tickets add column description varchar(10000) not null default '';
alter table tickets add column assignee_id uuid references users(id);
alter table tickets add column due_date date;
create index on tickets(assignee_id);
