CREATE TABLE domains (
    id    BIGSERIAL PRIMARY KEY,
    name  VARCHAR(100) NOT NULL UNIQUE,
    slug  VARCHAR(50)  NOT NULL UNIQUE
);

CREATE TABLE concepts (
    id          BIGSERIAL PRIMARY KEY,
    domain_id   BIGINT           NOT NULL REFERENCES domains(id),
    name        VARCHAR(100)     NOT NULL,
    description TEXT,
    difficulty  INTEGER          NOT NULL DEFAULT 1 CHECK (difficulty BETWEEN 1 AND 3),
    p_init      DOUBLE PRECISION NOT NULL DEFAULT 0.3 CHECK (p_init  > 0 AND p_init  < 1),
    p_learn     DOUBLE PRECISION NOT NULL DEFAULT 0.1 CHECK (p_learn > 0 AND p_learn < 1),
    p_slip      DOUBLE PRECISION NOT NULL DEFAULT 0.1 CHECK (p_slip  > 0 AND p_slip  < 1),
    p_guess     DOUBLE PRECISION NOT NULL DEFAULT 0.2 CHECK (p_guess > 0 AND p_guess < 1),
    UNIQUE (domain_id, name)
);

CREATE TABLE concept_prerequisites (
    concept_id      BIGINT NOT NULL REFERENCES concepts(id) ON DELETE CASCADE,
    prerequisite_id BIGINT NOT NULL REFERENCES concepts(id) ON DELETE CASCADE,
    PRIMARY KEY (concept_id, prerequisite_id),
    CHECK (concept_id <> prerequisite_id)
);
