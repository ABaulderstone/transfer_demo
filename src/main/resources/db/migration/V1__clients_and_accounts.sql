CREATE TABLE clients (
    id      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, 
    name    VARCHAR(200) NOT NULL, 
    email   VARCHAR(320) NOT NULL;
);

CREATE TABLE accounts(
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, 
    client_id   BIGINT          NOT NULL REFERENCES clients(id),
    balance     NUMERIC(19, 2)  NOT NULL, 
    status      VARCHAR(20)     NOT NULL
);

CREATE INDEX accounts_client_id_idx ON accounts (client_id);