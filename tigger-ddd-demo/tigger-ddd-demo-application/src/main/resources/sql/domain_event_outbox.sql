create table if not exists domain_event_outbox (
    event_id varchar(64) not null primary key,
    event_type varchar(255) not null,
    aggregate_type varchar(128) not null,
    aggregate_id varchar(128) not null,
    occurred_on timestamp not null,
    payload_json text not null,
    status varchar(32) not null,
    attempt_count int not null default 0,
    last_error varchar(1000) null,
    created_at timestamp not null,
    updated_at timestamp not null,
    published_at timestamp null
);

create index idx_domain_event_outbox_status_occurred_on
    on domain_event_outbox (status, occurred_on);