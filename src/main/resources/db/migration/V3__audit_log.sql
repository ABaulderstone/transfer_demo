-- Deliberately not using a FK as audits should last forever

CREATE TABLE audit_log (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    from_account_id BIGINT         NOT NULL,
    to_account_id   BIGINT         NOT NULL,
    amount          NUMERIC(19, 2) NOT NULL,
    outcome         VARCHAR(20)    NOT NULL,
    detail          VARCHAR(500)   NOT NULL,
    created_at      TIMESTAMPTZ    NOT NULL
);

CREATE INDEX audit_log_from_account_id_idx ON audit_log (from_account_id);
CREATE INDEX audit_log_to_account_id_idx ON audit_log (to_account_id);