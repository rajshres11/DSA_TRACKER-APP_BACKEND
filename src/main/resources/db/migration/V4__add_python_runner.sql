ALTER TABLE questions
    ADD COLUMN python_method_signature VARCHAR(1000) NULL,
    ADD COLUMN python_hidden_main LONGTEXT NULL;

ALTER TABLE user_question_progress
    ADD COLUMN python_code LONGTEXT NULL;
