CREATE TABLE orders (
    id UUID PRIMARY KEY,
    user_id TEXT NOT NULL CHECK (btrim(user_id) <> ''),
    amount BIGINT NOT NULL CHECK (amount > 0),
    description TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'NEW' CHECK (status IN ('NEW', 'FINISHED', 'CANCELLED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX orders_by_user ON orders (user_id, created_at DESC);

CREATE TABLE outbox (
    message_id UUID PRIMARY KEY,
    order_id UUID NOT NULL UNIQUE,
    event_type TEXT NOT NULL,
    payload JSONB NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    published_at TIMESTAMPTZ
);

CREATE INDEX outbox_pending ON outbox (created_at) WHERE published_at IS NULL;
