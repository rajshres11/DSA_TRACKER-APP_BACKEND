ALTER TABLE users
    ADD COLUMN credits BIGINT NOT NULL DEFAULT 0;

ALTER TABLE user_question_progress
    ADD COLUMN credit_awarded BIT(1) NOT NULL DEFAULT b'0';

UPDATE user_question_progress
SET credit_awarded = b'1'
WHERE completed = b'1';

UPDATE users AS u
SET credits = (
    SELECT COUNT(*) * 10
    FROM user_question_progress p
    WHERE p.user_id = u.user_id
      AND p.credit_awarded = b'1'
);
