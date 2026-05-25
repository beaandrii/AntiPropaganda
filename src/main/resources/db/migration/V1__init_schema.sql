CREATE TABLE users (
    id              BIGSERIAL PRIMARY KEY,
    email           VARCHAR(255) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    full_name       VARCHAR(255) NOT NULL,
    role            VARCHAR(20) NOT NULL DEFAULT 'USER',
    enabled         BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT users_role_check CHECK (role IN ('USER', 'ADMIN'))
);

CREATE TABLE text_analyses (
    id                BIGSERIAL PRIMARY KEY,
    user_id           BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    input_text        TEXT NOT NULL,
    risk_level        VARCHAR(20) NOT NULL,
    propaganda_score  DECIMAL(5, 2) NOT NULL,
    fake_score        DECIMAL(5, 2) NOT NULL,
    detected_signals  JSONB NOT NULL DEFAULT '[]',
    ai_explanation    TEXT NOT NULL,
    source            VARCHAR(20) NOT NULL DEFAULT 'RULES',
    created_at        TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT text_analyses_risk_check CHECK (risk_level IN ('LOW', 'MEDIUM', 'HIGH')),
    CONSTRAINT text_analyses_source_check CHECK (source IN ('RULES', 'AI', 'HYBRID'))
);

CREATE INDEX idx_text_analyses_user_created ON text_analyses(user_id, created_at DESC);

CREATE TABLE learning_materials (
    id           BIGSERIAL PRIMARY KEY,
    title        VARCHAR(500) NOT NULL,
    content      TEXT NOT NULL,
    category     VARCHAR(100) NOT NULL DEFAULT 'general',
    order_index  INT NOT NULL DEFAULT 0,
    published    BOOLEAN NOT NULL DEFAULT TRUE,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE quizzes (
    id             BIGSERIAL PRIMARY KEY,
    title          VARCHAR(500) NOT NULL,
    passing_score  INT NOT NULL DEFAULT 60,
    published      BOOLEAN NOT NULL DEFAULT TRUE,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE quiz_questions (
    id              BIGSERIAL PRIMARY KEY,
    quiz_id         BIGINT NOT NULL REFERENCES quizzes(id) ON DELETE CASCADE,
    question_text   TEXT NOT NULL,
    question_type   VARCHAR(20) NOT NULL DEFAULT 'SINGLE',
    points          INT NOT NULL DEFAULT 1,
    order_index     INT NOT NULL DEFAULT 0,
    CONSTRAINT quiz_questions_type_check CHECK (question_type IN ('SINGLE', 'MULTIPLE'))
);

CREATE TABLE quiz_options (
    id           BIGSERIAL PRIMARY KEY,
    question_id  BIGINT NOT NULL REFERENCES quiz_questions(id) ON DELETE CASCADE,
    option_text  TEXT NOT NULL,
    is_correct   BOOLEAN NOT NULL DEFAULT FALSE,
    order_index  INT NOT NULL DEFAULT 0
);

CREATE TABLE quiz_attempts (
    id            BIGSERIAL PRIMARY KEY,
    user_id       BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    quiz_id       BIGINT NOT NULL REFERENCES quizzes(id) ON DELETE CASCADE,
    score         INT NOT NULL DEFAULT 0,
    max_score     INT NOT NULL DEFAULT 0,
    passed        BOOLEAN NOT NULL DEFAULT FALSE,
    answers_json  JSONB NOT NULL DEFAULT '[]',
    started_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    finished_at   TIMESTAMPTZ
);

CREATE INDEX idx_quiz_attempts_user ON quiz_attempts(user_id, finished_at DESC);
