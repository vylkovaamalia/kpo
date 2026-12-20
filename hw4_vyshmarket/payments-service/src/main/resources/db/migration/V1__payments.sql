CREATE TABLE accounts (
    user_id TEXT PRIMARY KEY CHECK (btrim(user_id) <> ''),
    balance BIGINT NOT NULL DEFAULT 0 CHECK (balance >= 0)
);

CREATE TABLE inbox (
    message_id UUID PRIMARY KEY,
    order_id UUID NOT NULL UNIQUE,
    user_id TEXT NOT NULL,
    amount BIGINT NOT NULL CHECK (amount > 0),
    received_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    processed_at TIMESTAMPTZ
);

CREATE INDEX inbox_pending ON inbox (received_at) WHERE processed_at IS NULL;

CREATE TABLE outbox (
    message_id UUID PRIMARY KEY,
    order_id UUID NOT NULL UNIQUE,
    event_type TEXT NOT NULL,
    payload JSONB NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    published_at TIMESTAMPTZ
);

CREATE INDEX outbox_pending ON outbox (created_at) WHERE published_at IS NULL;
