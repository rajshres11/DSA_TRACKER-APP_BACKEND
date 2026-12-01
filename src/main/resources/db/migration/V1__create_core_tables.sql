CREATE TABLE users (
    user_id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(255) NOT NULL,
    created_at DATETIME(6) NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_users PRIMARY KEY (user_id),
    CONSTRAINT uk_users_email UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE topics (
    topic_id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(2000) NULL,
    sequence_number INT NULL,
    created_at DATETIME(6) NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_topics PRIMARY KEY (topic_id),
    CONSTRAINT uk_topics_title UNIQUE (title)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE questions (
    question_id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    problem_statement LONGTEXT NOT NULL,
    video_url VARCHAR(255) NULL,
    sequence_number INT NULL,
    method_name VARCHAR(128) NULL,
    java_method_signature VARCHAR(1000) NULL,
    cpp_method_signature VARCHAR(1000) NULL,
    java_hidden_main LONGTEXT NULL,
    cpp_hidden_main LONGTEXT NULL,
    topic_id BIGINT NOT NULL,
    created_at DATETIME(6) NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_questions PRIMARY KEY (question_id),
    INDEX ix_questions_topic_id (topic_id),
    CONSTRAINT fk_questions_topic FOREIGN KEY (topic_id)
        REFERENCES topics (topic_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE user_question_progress (
    progress_id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    completed BIT(1) NULL DEFAULT b'0',
    java_code LONGTEXT NULL,
    cpp_code LONGTEXT NULL,
    failed_attempts INT NULL DEFAULT 0,
    last_failure_type VARCHAR(32) NULL,
    last_failed_language VARCHAR(8) NULL,
    last_failed_at DATETIME(6) NULL,
    updated_at DATETIME(6) NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_user_question_progress PRIMARY KEY (progress_id),
    CONSTRAINT uk_user_question_progress_user_question UNIQUE (user_id, question_id),
    INDEX ix_user_question_progress_question_id (question_id),
    CONSTRAINT fk_user_question_progress_user FOREIGN KEY (user_id)
        REFERENCES users (user_id),
    CONSTRAINT fk_user_question_progress_question FOREIGN KEY (question_id)
        REFERENCES questions (question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
