-- ============================================================
-- ApexClient — Initial Schema (Flyway Migration V1)
-- PostgreSQL
-- ============================================================

-- WORKSPACES: Top-level project container
CREATE TABLE workspace (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    description TEXT,
    sort_order  INTEGER NOT NULL DEFAULT 0,
    created_at  TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

-- COLLECTIONS: Logical groups of requests (folders / collections)
CREATE TABLE collection (
    id              BIGSERIAL PRIMARY KEY,
    workspace_id    BIGINT NOT NULL REFERENCES workspace(id) ON DELETE CASCADE,
    parent_id       BIGINT REFERENCES collection(id) ON DELETE CASCADE,
    name            VARCHAR(255) NOT NULL,
    description     TEXT,
    sort_order      INTEGER NOT NULL DEFAULT 0,
    icon            VARCHAR(50) DEFAULT 'folder',
    is_folder       BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_collection_workspace ON collection(workspace_id);
CREATE INDEX idx_collection_parent    ON collection(parent_id);

-- SAVED_REQUESTS: Individual API requests within a collection
CREATE TABLE saved_request (
    id                  BIGSERIAL PRIMARY KEY,
    collection_id       BIGINT NOT NULL REFERENCES collection(id) ON DELETE CASCADE,
    name                VARCHAR(255) NOT NULL,
    description         TEXT,
    method              VARCHAR(20) NOT NULL DEFAULT 'GET',
    url                 TEXT NOT NULL,
    protocol            VARCHAR(20) DEFAULT 'REST',
    headers_json        TEXT DEFAULT '[]',
    query_params_json   TEXT DEFAULT '[]',
    path_vars_json      TEXT DEFAULT '[]',
    body_type           VARCHAR(30) DEFAULT 'NONE',
    body_content        TEXT,
    form_data_json      TEXT,
    binary_file_path    VARCHAR(500),
    auth_profile_id     BIGINT,
    auth_type_override  VARCHAR(30),
    pre_request_script  TEXT,
    test_script         TEXT,
    follow_redirects    BOOLEAN NOT NULL DEFAULT TRUE,
    timeout_ms          INTEGER NOT NULL DEFAULT 30000,
    verify_ssl          BOOLEAN NOT NULL DEFAULT TRUE,
    encode_url          BOOLEAN NOT NULL DEFAULT TRUE,
    sort_order          INTEGER NOT NULL DEFAULT 0,
    created_at          TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_saved_request_collection ON saved_request(collection_id);

-- ENVIRONMENTS: Named sets of variables (local, staging, prod)
CREATE TABLE environment (
    id          BIGSERIAL PRIMARY KEY,
    workspace_id BIGINT NOT NULL REFERENCES workspace(id) ON DELETE CASCADE,
    name        VARCHAR(255) NOT NULL,
    color       VARCHAR(10) DEFAULT '#7c3aed',
    is_active   BOOLEAN NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_environment_workspace ON environment(workspace_id);

-- ENVIRONMENT_VARIABLES: Key-value pairs within an environment
CREATE TABLE environment_variable (
    id              BIGSERIAL PRIMARY KEY,
    environment_id  BIGINT NOT NULL REFERENCES environment(id) ON DELETE CASCADE,
    variable_key    VARCHAR(255) NOT NULL,
    variable_value  TEXT NOT NULL,
    variable_type   VARCHAR(20) NOT NULL DEFAULT 'STRING',
    is_secret       BOOLEAN NOT NULL DEFAULT FALSE,
    enabled         BOOLEAN NOT NULL DEFAULT TRUE,
    sort_order      INTEGER NOT NULL DEFAULT 0
);
CREATE INDEX idx_env_var_environment ON environment_variable(environment_id);
CREATE UNIQUE INDEX idx_env_var_unique ON environment_variable(environment_id, variable_key);

-- AUTH_PROFILES: Reusable authentication configurations
CREATE TABLE auth_profile (
    id                          BIGSERIAL PRIMARY KEY,
    workspace_id                BIGINT NOT NULL REFERENCES workspace(id) ON DELETE CASCADE,
    name                        VARCHAR(255) NOT NULL,
    auth_type                   VARCHAR(20) NOT NULL DEFAULT 'NONE',
    basic_username              VARCHAR(255),
    basic_password              VARCHAR(255),
    bearer_token                TEXT,
    api_key                     VARCHAR(255),
    api_key_header              VARCHAR(100) DEFAULT 'X-API-Key',
    api_key_location            VARCHAR(20) DEFAULT 'HEADER',
    oauth2_grant_type           VARCHAR(30),
    oauth2_token_url            VARCHAR(500),
    oauth2_authorization_url    VARCHAR(500),
    oauth2_client_id            VARCHAR(255),
    oauth2_client_secret        VARCHAR(255),
    oauth2_scope                VARCHAR(255),
    oauth2_access_token         TEXT,
    oauth2_refresh_token        TEXT,
    oauth2_token_expires_at     TIMESTAMP,
    created_at                  TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at                  TIMESTAMP NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_auth_profile_workspace ON auth_profile(workspace_id);

-- REQUEST_HISTORY: Log of every sent request
CREATE TABLE request_history (
    id                  BIGSERIAL PRIMARY KEY,
    saved_request_id    BIGINT REFERENCES saved_request(id) ON DELETE SET NULL,
    method              VARCHAR(20) NOT NULL,
    url                 TEXT NOT NULL,
    protocol            VARCHAR(20) DEFAULT 'REST',
    request_headers_json TEXT,
    request_body        TEXT,
    response_status     INTEGER,
    response_headers_json TEXT,
    response_body       TEXT,
    response_time_ms    BIGINT,
    response_size_bytes BIGINT,
    timing_dns_ms       BIGINT,
    timing_tcp_ms       BIGINT,
    timing_tls_ms       BIGINT,
    timing_ttfb_ms       BIGINT,
    timing_content_ms    BIGINT,
    error_message       TEXT,
    sent_at             TIMESTAMP NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_history_saved_request ON request_history(saved_request_id);
CREATE INDEX idx_history_sent_at         ON request_history(sent_at);

-- TEST_RESULTS: Persisted test run outcomes
CREATE TABLE test_result (
    id              BIGSERIAL PRIMARY KEY,
    history_id      BIGINT NOT NULL REFERENCES request_history(id) ON DELETE CASCADE,
    test_name       VARCHAR(255) NOT NULL,
    passed          BOOLEAN NOT NULL DEFAULT FALSE,
    expected_value  TEXT,
    actual_value    TEXT,
    error_message   TEXT,
    duration_ms     BIGINT,
    executed_at     TIMESTAMP NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_test_result_history ON test_result(history_id);

-- PROXY_CONFIG: Proxy settings
CREATE TABLE proxy_config (
    id              BIGSERIAL PRIMARY KEY,
    workspace_id    BIGINT REFERENCES workspace(id) ON DELETE CASCADE,
    name            VARCHAR(255) NOT NULL,
    proxy_type      VARCHAR(20) NOT NULL DEFAULT 'HTTP',
    host            VARCHAR(255) NOT NULL,
    port            INTEGER NOT NULL,
    username        VARCHAR(255),
    password        VARCHAR(255),
    bypass_local    BOOLEAN NOT NULL DEFAULT TRUE,
    enabled         BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP NOT NULL DEFAULT NOW()
);

-- APP_SETTINGS: Key-value application settings
CREATE TABLE app_setting (
    setting_key   VARCHAR(100) PRIMARY KEY,
    setting_value TEXT,
    updated_at    TIMESTAMP NOT NULL DEFAULT NOW()
);

-- SYNC_STATE: Optional cloud sync tracking
CREATE TABLE sync_state (
    id              BIGSERIAL PRIMARY KEY,
    entity_type     VARCHAR(30) NOT NULL,
    entity_id       BIGINT NOT NULL,
    remote_id       VARCHAR(255),
    last_synced_at  TIMESTAMP,
    sync_status     VARCHAR(20) DEFAULT 'LOCAL',
    etag            VARCHAR(255)
);
CREATE UNIQUE INDEX idx_sync_entity ON sync_state(entity_type, entity_id);

-- Add foreign key for auth_profile in saved_request (deferred to avoid circular deps)
ALTER TABLE saved_request
    ADD CONSTRAINT fk_saved_request_auth_profile
    FOREIGN KEY (auth_profile_id) REFERENCES auth_profile(id) ON DELETE SET NULL;
