alter table users add column theme varchar(6) not null default 'SYSTEM' check (theme in ('SYSTEM','LIGHT','DARK'));
alter table users add column avatar bytea;
alter table users add column avatar_type varchar(20);
