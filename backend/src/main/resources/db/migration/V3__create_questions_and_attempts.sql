CREATE TABLE questions (
    id             BIGSERIAL PRIMARY KEY,
    concept_id     BIGINT      NOT NULL REFERENCES concepts(id) ON DELETE CASCADE,
    level          VARCHAR(20) NOT NULL CHECK (level IN ('BASIC', 'APPLIED', 'ADVANCED')),
    question_text  TEXT        NOT NULL,
    option_a       TEXT        NOT NULL,
    option_b       TEXT        NOT NULL,
    option_c       TEXT        NOT NULL,
    option_d       TEXT        NOT NULL,
    correct_option VARCHAR(1)  NOT NULL CHECK (correct_option IN ('A', 'B', 'C', 'D')),
    explanation    TEXT,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_questions_concept_level ON questions (concept_id, level);

CREATE TABLE attempts (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT           NOT NULL REFERENCES users(id)     ON DELETE CASCADE,
    question_id     BIGINT           NOT NULL REFERENCES questions(id) ON DELETE CASCADE,
    selected_option VARCHAR(1)       NOT NULL CHECK (selected_option IN ('A', 'B', 'C', 'D')),
    is_correct      BOOLEAN          NOT NULL,
    p_known_before  DOUBLE PRECISION NOT NULL,
    p_known_after   DOUBLE PRECISION NOT NULL,
    created_at      TIMESTAMPTZ      NOT NULL DEFAULT now()
);

CREATE INDEX idx_attempts_user_time ON attempts (user_id, created_at DESC);
CREATE INDEX idx_attempts_question  ON attempts (question_id);