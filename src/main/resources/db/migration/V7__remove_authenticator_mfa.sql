ALTER TABLE users
    DROP COLUMN mfa_enabled,
    DROP COLUMN mfa_secret_encrypted,
    DROP COLUMN mfa_pending_secret_encrypted,
    DROP COLUMN mfa_recovery_codes,
    DROP COLUMN mfa_failed_attempts,
    DROP COLUMN mfa_locked_until,
    DROP COLUMN mfa_last_accepted_step;