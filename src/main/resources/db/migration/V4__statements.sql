CREATE TABLE statements (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    account_id     BIGINT         NOT NULL REFERENCES accounts (id),
    status         VARCHAR(20)    NOT NULL,
    addressed_to   VARCHAR(200),
    transfer_count INT,
    total_in       NUMERIC(19, 2),
    total_out      NUMERIC(19, 2),
    created_at     TIMESTAMPTZ    NOT NULL,
    completed_at   TIMESTAMPTZ
);

CREATE INDEX statements_account_id_idx ON statements (account_id);

-- One line per transfer on the statement. Positive amounts are money in, negative are money out.
CREATE TABLE statement_lines (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    statement_id BIGINT         NOT NULL REFERENCES statements (id),
    transfer_id  BIGINT         NOT NULL REFERENCES transfers (id),
    amount       NUMERIC(19, 2) NOT NULL
);

CREATE INDEX statement_lines_statement_id_idx ON statement_lines (statement_id);