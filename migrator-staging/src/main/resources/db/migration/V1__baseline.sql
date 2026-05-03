-- Baseline schema for the Salesforce Org Migrator staging database.
--
-- id_map         : durable mapping of source-org record IDs to target-org IDs,
--                  used to remap lookup fields during ingest.
-- job_checkpoint : per-(plan_id, sobject) progress marker so a migration can be
--                  resumed after a crash without redoing completed work.

CREATE TABLE id_map (
    sobject     VARCHAR(64) NOT NULL,
    source_id   VARCHAR(18) NOT NULL,
    target_id   VARCHAR(18) NOT NULL,
    migrated_at TIMESTAMPTZ NOT NULL,
    PRIMARY KEY (sobject, source_id)
);

CREATE INDEX idx_id_map_target ON id_map (sobject, target_id);

CREATE TABLE job_checkpoint (
    plan_id      VARCHAR(64) NOT NULL,
    sobject      VARCHAR(64) NOT NULL,
    last_offset  BIGINT      NOT NULL DEFAULT 0,
    state        VARCHAR(32) NOT NULL,
    updated_at   TIMESTAMPTZ NOT NULL,
    PRIMARY KEY (plan_id, sobject)
);
