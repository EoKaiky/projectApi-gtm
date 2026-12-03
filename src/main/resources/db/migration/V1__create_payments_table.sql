CREATE TABLE payments (
                          id              UUID           PRIMARY KEY,
                          external_id     VARCHAR(100),
                          reference       VARCHAR(100)   NOT NULL,
                          description     VARCHAR(255),
                          amount          NUMERIC(12,2)  NOT NULL CHECK (amount > 0),
                          currency        VARCHAR(3)     NOT NULL,
                          method          VARCHAR(20)    NOT NULL,
                          status          VARCHAR(20)    NOT NULL,
                          pix_code        VARCHAR(512),
                          failure_reason  VARCHAR(255),
                          idempotency_key VARCHAR(100),
                          version         BIGINT         NOT NULL,
                          created_at      TIMESTAMPTZ    NOT NULL,
                          updated_at      TIMESTAMPTZ    NOT NULL
);

CREATE UNIQUE INDEX uq_payments_idempotency_key
    ON payments (idempotency_key) WHERE idempotency_key IS NOT NULL;
CREATE UNIQUE INDEX uq_payments_external_id
    ON payments (external_id) WHERE external_id IS NOT NULL;
CREATE INDEX idx_payments_status_created_at ON payments (status, created_at DESC);
CREATE INDEX idx_payments_reference ON payments (reference);