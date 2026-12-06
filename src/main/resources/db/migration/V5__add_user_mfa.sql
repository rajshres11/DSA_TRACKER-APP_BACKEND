ALTER TABLE users
    ADD COLUMN mfa_enabled BIT(1) NOT NULL DEFAULT b'0',
    ADD COLUMN mfa_secret_encrypted VARCHAR(512) NULL,
    ADD COLUMN mfa_pending_secret_encrypted VARCHAR(512) NULL,
    ADD COLUMN mfa_recovery_codes VARCHAR(1024) NULL,
    ADD COLUMN mfa_failed_attempts INT NOT NULL DEFAULT 0,
    ADD COLUMN mfa_locked_until DATETIME(6) NULL,
    ADD COLUMN mfa_last_accepted_step BIGINT NOT NULL DEFAULT -1,
    ADD COLUMN auth_version BIGINT NOT NULL DEFAULT 0;
