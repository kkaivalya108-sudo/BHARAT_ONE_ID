CREATE TABLE oneid_user_credentials (
    person_id UUID PRIMARY KEY REFERENCES persons(id) ON DELETE CASCADE,
    oneid_number VARCHAR(36) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(32) NOT NULL DEFAULT 'ONEID_CITIZEN',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_oneid_user_credentials_number CHECK (oneid_number ~ '^BOI-[A-F0-9]{32}$'),
    CONSTRAINT ck_oneid_user_credentials_role CHECK (role IN ('ONEID_CITIZEN', 'ONEID_ADMIN'))
);

CREATE TABLE spring_session (
    primary_id CHAR(36) NOT NULL PRIMARY KEY,
    session_id CHAR(36) NOT NULL UNIQUE,
    creation_time BIGINT NOT NULL,
    last_access_time BIGINT NOT NULL,
    max_inactive_interval INTEGER NOT NULL,
    expiry_time BIGINT NOT NULL,
    principal_name VARCHAR(100)
);
CREATE INDEX spring_session_ix2 ON spring_session(expiry_time);
CREATE INDEX spring_session_ix3 ON spring_session(principal_name);

CREATE TABLE spring_session_attributes (
    session_primary_id CHAR(36) NOT NULL REFERENCES spring_session(primary_id) ON DELETE CASCADE,
    attribute_name VARCHAR(200) NOT NULL,
    attribute_bytes BYTEA NOT NULL,
    PRIMARY KEY (session_primary_id, attribute_name)
);

REVOKE ALL ON TABLE oneid_user_credentials, spring_session, spring_session_attributes FROM PUBLIC;
GRANT SELECT, INSERT, UPDATE ON TABLE oneid_user_credentials TO oneid_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON TABLE spring_session, spring_session_attributes TO oneid_app;