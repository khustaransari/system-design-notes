CREATE TABLE users (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL
);
CREATE TABLE groups (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500) NOT NULL DEFAULT '',
    created_by BIGINT NOT NULL REFERENCES users(id),
    status VARCHAR(10) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE','DELETED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE group_members (
    group_id BIGINT NOT NULL REFERENCES groups(id),
    user_id BIGINT NOT NULL REFERENCES users(id),
    role VARCHAR(10) NOT NULL CHECK (role IN ('ADMIN','MEMBER')),
    status VARCHAR(10) NOT NULL CHECK (status IN ('ACTIVE','LEFT')),
    PRIMARY KEY(group_id,user_id)
);
CREATE INDEX member_groups_idx ON group_members(user_id,group_id);
CREATE TABLE expenses (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    group_id BIGINT NOT NULL REFERENCES groups(id),
    created_by BIGINT NOT NULL REFERENCES users(id),
    description VARCHAR(500) NOT NULL,
    total_amount BIGINT NOT NULL CHECK (total_amount > 0),
    split_type VARCHAR(12) NOT NULL CHECK (split_type IN ('EQUAL','EXACT','PERCENTAGE')),
    version BIGINT NOT NULL DEFAULT 1,
    status VARCHAR(10) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE','DELETED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX group_expenses_idx ON expenses(group_id,id DESC);
CREATE TABLE expense_payers (
    expense_id BIGINT NOT NULL REFERENCES expenses(id),
    user_id BIGINT NOT NULL REFERENCES users(id),
    paid_amount BIGINT NOT NULL CHECK (paid_amount > 0),
    PRIMARY KEY(expense_id,user_id)
);
CREATE TABLE expense_splits (
    expense_id BIGINT NOT NULL REFERENCES expenses(id),
    user_id BIGINT NOT NULL REFERENCES users(id),
    owed_amount BIGINT NOT NULL CHECK (owed_amount >= 0),
    PRIMARY KEY(expense_id,user_id)
);
-- One signed row per unordered pair. Positive means user_id_1 receives.
CREATE TABLE pairwise_balances (
    group_id BIGINT NOT NULL,
    user_id_1 BIGINT NOT NULL,
    user_id_2 BIGINT NOT NULL,
    balance BIGINT NOT NULL,
    PRIMARY KEY(group_id,user_id_1,user_id_2),
    CHECK(user_id_1 < user_id_2),
    FOREIGN KEY(group_id,user_id_1) REFERENCES group_members(group_id,user_id),
    FOREIGN KEY(group_id,user_id_2) REFERENCES group_members(group_id,user_id)
);
CREATE INDEX pairwise_user2_idx ON pairwise_balances(group_id,user_id_2);
CREATE TABLE expense_debt_contributions (
    expense_id BIGINT NOT NULL REFERENCES expenses(id),
    user_id_1 BIGINT NOT NULL REFERENCES users(id),
    user_id_2 BIGINT NOT NULL REFERENCES users(id),
    balance_delta BIGINT NOT NULL CHECK(balance_delta <> 0),
    CHECK(user_id_1 < user_id_2),
    PRIMARY KEY(expense_id,user_id_1,user_id_2)
);
CREATE TABLE expense_events (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    expense_id BIGINT NOT NULL REFERENCES expenses(id),
    actor_id BIGINT NOT NULL REFERENCES users(id),
    event_type VARCHAR(10) NOT NULL,
    snapshot JSONB NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX expense_events_idx ON expense_events(expense_id,id);
CREATE TABLE settlements (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    group_id BIGINT NOT NULL,
    from_user_id BIGINT NOT NULL,
    to_user_id BIGINT NOT NULL,
    amount BIGINT NOT NULL CHECK(amount > 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CHECK(from_user_id <> to_user_id),
    FOREIGN KEY(group_id,from_user_id) REFERENCES group_members(group_id,user_id),
    FOREIGN KEY(group_id,to_user_id) REFERENCES group_members(group_id,user_id)
);
CREATE INDEX settlements_group_idx ON settlements(group_id,id DESC);
-- Scope zero is reserved for group creation; group IDs start at one.
CREATE TABLE idempotency_requests (
    actor_id BIGINT NOT NULL REFERENCES users(id),
    scope_id BIGINT NOT NULL,
    operation VARCHAR(30) NOT NULL,
    request_key VARCHAR(128) NOT NULL,
    request_hash CHAR(64) NOT NULL,
    resource_id BIGINT NOT NULL,
    PRIMARY KEY(actor_id,scope_id,operation,request_key)
);
