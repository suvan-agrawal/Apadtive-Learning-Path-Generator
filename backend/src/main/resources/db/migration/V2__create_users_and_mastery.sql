CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL DEFAULT 'STUDENT',
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE concept_mastery (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT           NOT NULL REFERENCES users(id)    ON DELETE CASCADE,
    concept_id      BIGINT           NOT NULL REFERENCES concepts(id) ON DELETE CASCADE,
    p_known         DOUBLE PRECISION NOT NULL CHECK (p_known >= 0 AND p_known <= 1),
    attempts        INTEGER          NOT NULL DEFAULT 0,
    correct_answers INTEGER          NOT NULL DEFAULT 0,
    updated_at      TIMESTAMPTZ      NOT NULL DEFAULT now(),
    UNIQUE (user_id, concept_id)
);