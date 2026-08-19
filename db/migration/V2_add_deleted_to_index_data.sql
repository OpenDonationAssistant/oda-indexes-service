alter table index_data
  add column if not exists deleted boolean not null default false;
