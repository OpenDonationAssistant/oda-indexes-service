create table index_data
(
  id           uuid not null,
  widget_id    uuid not null,
  recipient_id uuid not null,
  from_date    timestamp,
  to_date      timestamp,
  period       bigint,
  period_type  varchar(10)
);
