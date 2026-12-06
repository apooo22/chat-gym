-- T029: esquema fundacional de GymChat (data-model.md §5).
-- La tabla participants se crea aquí (y no en V2) porque la sincronización de usuarios (R-09)
-- ya necesita registrar su pertenencia al canal de avisos.

create table gym_users (
    user_id      varchar(255) primary key,
    display_name varchar(120) not null,
    role         varchar(16)  not null check (role in ('MEMBER', 'TRAINER', 'STAFF', 'ADMIN')),
    active       boolean      not null,
    erased       boolean      not null default false,
    updated_at   timestamptz  not null default now()
);
create index ix_gym_users_role_active on gym_users (role, active);

create table trainer_relationships (
    trainer_id varchar(255) not null references gym_users (user_id),
    member_id  varchar(255) not null references gym_users (user_id),
    active     boolean      not null,
    primary key (trainer_id, member_id),
    check (trainer_id <> member_id)
);

create table conversations (
    id              uuid primary key,
    kind            varchar(16)  not null check (kind in ('PRIVATE', 'GROUP')),
    group_type      varchar(16)  check (group_type in ('CLASS', 'PROGRAM', 'CHALLENGE', 'EVENT', 'INSTITUTIONAL')),
    name            varchar(100),
    class_ref       varchar(255),
    state           varchar(16)  not null check (state in ('ACTIVE', 'ARCHIVED', 'CLOSED')),
    last_seq        bigint       not null default 0 check (last_seq >= 0),
    last_message_at timestamptz,
    created_by      varchar(255) not null,
    created_at      timestamptz  not null default now(),
    check ((kind = 'GROUP') = (group_type is not null)),
    check ((group_type = 'CLASS') is not true or class_ref is not null)
);
create unique index ux_conversations_class_ref on conversations (class_ref) where group_type = 'CLASS';
create unique index ux_conversations_institutional on conversations (group_type) where group_type = 'INSTITUTIONAL';
create index ix_conversations_state_last_message on conversations (state, last_message_at);

create table participants (
    conversation_id    uuid         not null references conversations (id),
    user_id            varchar(255) not null references gym_users (user_id),
    joined_at          timestamptz  not null default now(),
    left_at            timestamptz,
    left_reason        varchar(16)  check (left_reason in ('LEFT', 'EXPELLED', 'UNENROLLED')),
    visible_up_to_seq  bigint,
    last_delivered_seq bigint       not null default 0,
    last_read_seq      bigint       not null default 0,
    primary key (conversation_id, user_id),
    check (last_read_seq <= last_delivered_seq)
);
create index ix_participants_user_left on participants (user_id, left_at);

-- Solo inserciones: no contiene contenido de mensajes (FR-020).
create table audit_events (
    id               uuid primary key,
    type             varchar(64)  not null,
    actor            varchar(255) not null,
    occurred_at      timestamptz  not null,
    conversation_id  uuid,
    affected_user_id varchar(255),
    reason           varchar(500),
    correlation_id   varchar(128)
);
create index ix_audit_events_conversation on audit_events (conversation_id, occurred_at);
create index ix_audit_events_affected_user on audit_events (affected_user_id, occurred_at);

-- Idempotencia de los eventos del sistema del gimnasio (R-05).
create table integration_events (
    event_id    uuid primary key,
    type        varchar(64) not null,
    received_at timestamptz not null default now()
);

-- Canal de avisos institucional, único (R-09).
insert into conversations (id, kind, group_type, name, state, created_by)
values ('00000000-0000-0000-0000-000000000001', 'GROUP', 'INSTITUTIONAL', 'Avisos del gimnasio',
        'ACTIVE', 'SYSTEM');
