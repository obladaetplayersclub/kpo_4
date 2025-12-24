CREATE TABLE accounts (
    user_id UUID PRIMARY KEY,
    balance NUMERIC(18, 2) NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE payment_inbox (
    message_id UUID PRIMARY KEY,
    payload JSONB NOT NULL,
    status VARCHAR(32) NOT NULL,
    retries INT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    processed_at TIMESTAMPTZ
);

CREATE TABLE payment_outbox (
    id UUID PRIMARY KEY,
    payload JSONB NOT NULL,
    status VARCHAR(32) NOT NULL,
    retries INT NOT NULL DEFAULT 0,
    available_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    last_error TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX payment_outbox_status_idx ON payment_outbox (status, available_at);

