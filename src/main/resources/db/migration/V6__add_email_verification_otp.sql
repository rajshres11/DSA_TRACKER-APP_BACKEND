ALTER TABLE users
    ADD COLUMN email_verified BIT(1) NOT NULL DEFAULT b'1',
    ADD COLUMN email_otp_hash VARCHAR(64) NULL,
    ADD COLUMN email_otp_purpose VARCHAR(20) NULL,
    ADD COLUMN email_otp_expires_at DATETIME(6) NULL,
    ADD COLUMN email_otp_last_sent_at DATETIME(6) NULL,
    ADD COLUMN email_otp_failed_attempts INT NOT NULL DEFAULT 0;
