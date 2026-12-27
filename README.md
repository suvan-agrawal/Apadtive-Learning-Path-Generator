# Adaptive Learning Path Generator

![Backend CI](https://github.com/YOUR_USERNAME/YOUR_REPO/actions/workflows/backend-ci.yml/badge.svg)

A placement-prep platform for CS/IT students that builds a personalised, prerequisite-aware learning path and tracks what each student actually knows using Bayesian Knowledge Tracing (BKT). It launches with DSA (15 concepts). The engine is domain-agnostic: new subjects such as DBMS or OOPS are added as data, not code.

> **Status:** backend in progress. See the [roadmap](#roadmap).

## How it works

1. **Knowledge graph.** Concepts are nodes and "requires" relationships are directed edges. A topological sort (Kahn's algorithm, written from scratch) produces a valid learning order, and a concept unlocks only when all its prerequisites are mastered.
2. **Mastery tracking (BKT).** For every (student, concept) pair the system keeps P(student knows it). Each answer updates that belief with Bayes' theorem, accounting for lucky guesses and careless slips. A concept counts as mastered at 95%.
3. **Adaptive questions** *(planned)*. An LLM (Grok) generates multiple-choice questions at the student's current level and explains wrong answers. Generated questions are cached in the database.

## Tech stack

| Layer | Technology |
|---|---|
| Backend | Java 17, Spring Boot 4, Maven |
| Persistence | Spring Data JPA (Hibernate), Flyway migrations, PostgreSQL 16 |
| Security *(planned)* | Spring Security + JWT |
| Testing | JUnit 5, AssertJ, Testcontainers |
| Frontend *(planned)* | React + Vite, Tailwind CSS, React Flow |
| DevOps | Docker Compose, GitHub Actions |

## Data model

| Table | Purpose |
|---|---|
| `domains` | Subjects (DSA now, others later) |
| `concepts` | Topics, with per-concept BKT parameters |
| `concept_prerequisites` | Edges of the knowledge graph |
| `users` | Student accounts |
| `concept_mastery` | One BKT state per (student, concept) |
| `questions` | Cached LLM-generated questions |
| `attempts` | Append-only log of every answer, with p_known before and after |

## Project structure

```
backend/src/main/java/com/suvan/adaptivelearning/
  entity/       JPA entities
  repository/   Spring Data repositories
  service/      KnowledgeGraph, BktModel, LearningPathService
  dto/          PathNode, ConceptStatus
  exception/    custom exceptions
backend/src/main/resources/db/migration/   Flyway migrations (V1...)
.github/workflows/                         CI pipelines
docker-compose.yml                         local PostgreSQL
```

## Running locally

Prerequisites: JDK 17, Docker Desktop, Git.

```bash
docker compose up -d             # start PostgreSQL
cd backend
./mvnw spring-boot:run           # starts on http://localhost:8080
```

Health check: <http://localhost:8080/actuator/health>

Database settings default to the docker-compose values and can be overridden with the `DB_URL`, `DB_USER` and `DB_PASSWORD` environment variables.

## Testing

```bash
cd backend
./mvnw test                      # Docker must be running (Testcontainers starts PostgreSQL)
```

- Pure unit tests for the graph algorithm and the BKT maths (no database).
- Integration tests against a real PostgreSQL container, including assertions on SQL statement counts to prevent N+1 queries.

## Roadmap

- [x] **Stage 0:** repo skeleton, Spring Boot, PostgreSQL in Docker, CI
- [x] **Stage 1:** data model: migrations, entities, repositories
- [x] **Stage 2:** knowledge graph, DSA seed data, learning path service
- [ ] **Stage 3:** BKT engine (model done, answer-submission service next)
- [ ] **Stage 4:** REST API, JWT authentication, Swagger docs
- [ ] **Stage 5:** LLM question generation and caching
- [ ] **Stage 6:** React frontend with interactive graph
- [ ] **Stage 7:** Docker images, CI/CD, deployment
- [ ] **Stage 8:** demo and documentation polish

## Design decisions

- **BKT parameters live on the concept**, not on each student's row: they describe how hard and guessable a concept is.
- **`concept_mastery` is a summary and `attempts` is the source of truth**, so mastery can be recomputed and parameters fitted from real data later.
- **Unlock status is computed, never stored**, so it can't go stale when mastery or the curriculum changes.
- **Domain logic is framework-free** (`KnowledgeGraph`, `BktModel`): fast to test and easy to reason about.
- **Flyway owns the schema**; Hibernate only validates it.
