# Adaptive Learning Path Generator: Tech Plan

Project plan for Suvan Agrawal · Last updated 13 December 2026

## 1. What we’re building

A placement-prep platform for CS/IT students. It launches with **DSA only (15 concepts)**, but the engine is domain-agnostic: every concept has a `domain` field, so OOPS, DBMS or OS can be added later as data, not code. Aptitude and verbal reasoning are out of scope because they have no prerequisite structure.

**Core loop:** the student picks a domain → the system builds a prerequisite-ordered path → an LLM generates a quiz question at the student’s level → a Bayesian Knowledge Tracing (BKT) model updates their mastery → the next concept unlocks.

## 2. Final tech stack

| Layer | Choice | Why |
| --- | --- | --- |
| Language / build | Java 21 (LTS) + Maven | Most Spring tutorials and CI images target 21; Maven is the most documented |
| Backend framework | Spring Boot (latest stable from start.spring.io) | Your requirement: backend purely in Spring Boot |
| REST layer | Spring Web + Bean Validation | Controllers, DTO validation |
| Persistence | Spring Data JPA (Hibernate) + Flyway | JPA for entities and queries, Flyway for versioned schema migrations |
| Database | **PostgreSQL 16** | See decision below |
| Security | Spring Security + JWT (jjwt) + BCrypt | Stateless auth, works cleanly with a separate React frontend |
| Knowledge graph | Own code: adjacency list + Kahn’s algorithm | A DSA project should show DSA; no library needed |
| ML | BKT in plain Java | Pure maths, easy to unit test and explain |
| LLM | Grok API through Spring `RestClient`, behind an interface | OpenAI-compatible; interface lets you swap providers in one class |
| Caching | Spring Cache + Caffeine (in-memory) | Replaces Redis; enough for this scale |
| API docs | springdoc-openapi (Swagger UI) | Free interactive docs, great for demos |
| Testing | JUnit 5, Mockito, Testcontainers | Unit tests for BKT and graph; real PostgreSQL in integration tests |
| Frontend | **React + Vite**, Tailwind CSS, React Router, Axios, React Flow, Recharts | See decision below |
| Containers | Docker + Docker Compose | One command to run the whole stack |
| CI/CD | GitHub Actions | Your requirement |
| Image registry | GitHub Container Registry (ghcr.io) | Free, lives next to your repo |
| Hosting | See section 6 | No AWS |

## 3. Key decisions and the reasoning

**PostgreSQL over MSSQL Server.** PostgreSQL is free, runs in a small Docker container, works as a GitHub Actions service container, and has free hosted options. MSSQL needs a much heavier container, has licensing limits, and has fewer free hosting options. Spring Data JPA works with both, so this choice costs you nothing in code.

**React (Vite) over Next.js.** This is a logged-in app with no SEO need, so server-side rendering adds complexity without benefit. A Vite single-page app builds to static files, which deploy for free on GitHub Pages. You already know React, so your learning time goes into Spring Boot instead.

**No Redis, no Celery.** The earlier plan had them, but Celery is Python-only and Redis isn’t needed at this scale. We cache LLM-generated questions in PostgreSQL (so we call Grok less) and use Caffeine for hot data. You can mention Redis as a future scaling step.

**Own graph implementation.** NetworkX was a Python library. In Java you write the directed graph and topological sort (Kahn’s algorithm) yourself. About 60 lines, and it gives you a strong interview answer.

**Java records for DTOs, no Lombok.** You see exactly what each class contains, which helps while you’re learning Spring.

**Grok behind an interface.** Define `QuestionGenerator` with a `GrokQuestionGenerator` implementation. Model names and free-tier limits change, so check current limits on console.x.ai before relying on them, and keep the model name in configuration, not in code.

## 4. Repo structure (monorepo)

```
adaptive-learning/
├── .github/workflows/
│   ├── backend-ci.yml
│   ├── frontend-ci.yml
│   └── deploy.yml
├── backend/                      ← Spring Boot (Maven)
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/
│       ├── main/java/com/suvan/adaptivelearning/
│       │   ├── config/           ← security, CORS, cache config
│       │   ├── controller/       ← HTTP only
│       │   ├── service/          ← BKT, graph, LLM, quiz logic
│       │   ├── repository/       ← Spring Data JPA interfaces
│       │   ├── entity/           ← DB tables
│       │   ├── dto/              ← request/response records
│       │   └── exception/        ← global error handling
│       ├── main/resources/
│       │   ├── application.yml
│       │   └── db/migration/     ← Flyway SQL files
│       └── test/
├── frontend/                     ← React + Vite
├── docs/
├── docker-compose.yml
├── .env.example
└── .gitignore
```

Same separation of concerns as before: controllers only handle HTTP, services hold the logic.

**Cleanup needed from Step 1:** the Python files are now obsolete. Delete `backend/config.py`, `backend/requirements.txt` and the `venv/` folder. Keep the repo, `.gitignore` and `.env.example` (we will rewrite the variables). Add these lines to `.gitignore`: `target/`, `.idea/`, `*.class`, `*.log`, `application-local.yml`. If your branch is still called `master`, run `git branch -M main`.

## 5. Stage-by-stage plan (about 6 weeks)

| Stage | When | Tech used | What you build | What you’ll be able to explain |
| --- | --- | --- | --- | --- |
| **0. Setup** | Days 1-2 | Spring Initializr, Docker, PostgreSQL container, Git | Spring Boot skeleton connected to PostgreSQL, first green GitHub Actions run | Project layering, how Spring Boot starts, what a CI pipeline does |
| **1. Data model** | Week 1 | JPA, Hibernate, Flyway, PostgreSQL | Entities, relationships and migrations for concepts, prerequisites, students, progress, questions, attempts | Why each field exists, one-to-many vs many-to-many, why migrations beat auto-DDL |
| **2. Knowledge graph** | Week 1-2 | Plain Java, JUnit | Graph from DB, Kahn’s topological sort, unlock logic, DSA seed data | Directed graphs, prerequisites, how a valid learning order is computed |
| **3. BKT engine** | Week 2 | Plain Java, JUnit | BKT update service with unit tests | Bayesian inference, slip/guess/learn parameters, why this beats a score threshold |
| **4. REST API + auth** | Week 3 | Spring Web, Spring Security, JWT, Validation, springdoc | Register/login, path, next-concept, submit-answer endpoints, Swagger docs | Stateless auth, DTOs vs entities, global exception handling |
| **5. LLM integration** | Week 3 | RestClient, Jackson, Caffeine, Grok API | Adaptive question generation, question caching, personalised wrong-answer explanations | Prompt design based on mastery level, caching to control cost, interface-based design |
| **6. Frontend** | Weeks 4-5 | React, Vite, Tailwind, React Router, Axios, React Flow, Recharts | Login, interactive learning-path graph (nodes change colour with mastery), quiz screen, progress dashboard | Component structure, JWT handling on the client, CORS |
| **7. Containers + CI/CD** | Week 6 | Docker, Compose, GitHub Actions, ghcr.io, GitHub Pages | Multi-stage Dockerfile, full-stack compose file, test/build/deploy workflows | Pipeline stages, secrets management, why images are built once and deployed |
| **8. Polish** | Week 6 | Markdown, screen recording | README with architecture diagram, 2-minute demo video, resume bullets | The whole system on a whiteboard |

**Stretch goal (only if time remains):** log every attempt, then fit the BKT parameters from real student data instead of fixed defaults. This is the ML-ops story for the resume.

## 6. Deployment: what GitHub Actions can and can’t do

GitHub Actions is a **pipeline, not a server**. It tests, builds and ships your code, but it can’t keep a Spring Boot app running 24/7. So the plan is: Actions builds everything, and a free host runs it.

**Plan A (recommended, simplest)**

- Frontend: built by Actions and published to **GitHub Pages**.
- Backend: Actions builds the Docker image, pushes it to **ghcr.io**, then triggers the host to pull it.
- Host and database: a free container host plus a free managed PostgreSQL (Render, Fly.io, Neon and Supabase are typical choices). Free tiers change often and usually sleep after inactivity, so verify current terms when we reach Stage 7.

**Plan B (more control, more DevOps to show)**

- One free-tier VM from a non-AWS provider (for example Oracle Cloud Always Free), running Docker Compose.
- Actions deploys over SSH: connect, pull the new image, restart the containers.

**Workflows**

1. `backend-ci.yml`: on every push and pull request, set up Java 21, cache Maven, run `mvn verify` (tests run against PostgreSQL via Testcontainers).
2. `frontend-ci.yml`: install, lint, build.
3. `deploy.yml`: on merge to `main`, build and push the image, deploy the frontend, trigger the backend deploy.

**Secrets** (GitHub repository secrets, never in code): `GROK_API_KEY`, `JWT_SECRET`, `DB_URL`, `DB_USER`, `DB_PASSWORD`, plus any host token.

**Gotchas to remember:** GitHub Pages serves under `/repo-name/`, so Vite needs `base` set, and React Router needs `HashRouter` or a 404 fallback. The backend must allow the Pages origin in its CORS config.

## 7. Git workflow

- Default branch `main`, protected by passing CI.
- Work on short branches such as `feat/bkt-service`, then open a pull request even though you’re solo. A clean PR history reads well to recruiters.
- Conventional commits: `feat:`, `fix:`, `chore:`, `test:`, `docs:`, `ci:`.
- Commit small and often: one concept per commit, with its test.

## 8. Risks and how we handle them

| Risk | Mitigation |
| --- | --- |
| Spring Boot is new to you, which adds learning time | We go one concept per step, and Stages 1-3 are plain Java and SQL so you build confidence first |
| Grok free-tier limits or model names change | Interface plus config, cached questions, optional pre-generated question bank |
| Free hosting sleeps or changes terms | Deployment is decided late (Stage 7); Docker keeps you portable across hosts |
| Scope creep | DSA only, one frontend, no Redis, no microservices |
| Timeline slips | Stages 0-5 plus a simple frontend is already a strong, demoable project |

## 9. What happens next

1. Clean up the Python leftovers and update `.gitignore` (section 4).
2. Stage 0: generate the Spring Boot project together, with this dependency set: Spring Web, Spring Data JPA, PostgreSQL Driver, Validation, Spring Security, Flyway Migration, Spring Boot Actuator, Testcontainers.
3. Stage 1 begins with your question from before: what entities does this system need to remember? Think about it first, then we design the schema from your answer.
