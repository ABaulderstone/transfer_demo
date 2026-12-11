CREATE TABLE transfers(
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, 
    from_account_id BIGINT          NOT NULL REFERENCES accounts(id), 
    to_account_id   BIGINT          NOT NULL REFERENCES accounts(id),
    amount          NUMERIC(19, 2)  NOT NULL CHECK (amount > 0), 
    status          VARCHAR(20)     NOT NULL, 
    created_at      TIMESTAMPTZ     NOT NULL, 
    completed_at    TIMESTAMPTZ
);

CREATE INDEX transfers_from_account_id_idx ON transfers (from_account_id);
CREATE INDEX transfers_to_account_id_idx   ON transfers (to_account_id);