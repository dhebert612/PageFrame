# PageFrame

[![CI](https://github.com/dhebert612/PageFrame/actions/workflows/ci.yml/badge.svg)](https://github.com/dhebert612/PageFrame/actions/workflows/ci.yml)

**A cozy, scrapbook-style tracker for the books you read and the movies you watch.**

Add something to your shelf, start it, finish it, rate it — and it gets pinned to a corkboard,
where each card flips over to show what you thought of it.

**Live:** [pageframe.davidhebert.site](https://pageframe.davidhebert.site) — create an account and try it.

![PageFrame shelf](docs/screenshots/shelf.png)

| Pinboard | Finishing a book |
|---|---|
| ![Pinboard](docs/screenshots/pinboard.png) | ![Finish dialog](docs/screenshots/finish.png) |

---

## Features

- **Accounts** — sign up with email and password; every shelf is private to its owner
- **Shelf** — every book and movie you track, with its status: *Planned*, *In progress*, *Finished* or *Dropped*
- **Entry lifecycle** — start, finish (with a date, a half-star rating and notes), drop, try again, revisit, or remove
- **Pinboard** — finished entries pinned to a corkboard; filter books/movies, search by title or author, sort by
  date, rating or title, and click a card to flip it and see your rating and notes
- **Add books** with multiple authors, genres, year and page count
- **Clear error messages** — validation rules live in the backend and are shown directly in the UI

## Tech stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 4 (Web MVC, Data JPA, Security, Validation), Hibernate 7 |
| Database | PostgreSQL 18, Flyway migrations |
| Frontend | Vue 3 (Composition API, `<script setup>`), TypeScript, Pinia, Vue Router, Vite |
| Testing | JUnit 5, AssertJ, Mockito, `@WebMvcTest`, Testcontainers, Playwright |
| Delivery | Docker (multi-stage builds), nginx, GitHub Actions, GHCR, Tailscale, Cloudflare Tunnel |
| Tooling | Maven, Docker Compose, Bruno (API collection) |

## Architecture highlights

**A domain model that protects its own rules.** `Entry` has no setters for its status, rating or dates.
State changes go through intention-revealing methods — `start()`, `finish()`, `drop()` — which update every
related field together and reject invalid transitions (a rating outside 0–10, a finish date before the start date,
dropping something already finished…). An entry can't be put into an inconsistent state, so the rest of the code
never has to check for one.

**Inheritance mapped with `JOINED`.** `MediaItem` is an abstract entity with `Book` and `Movie` subclasses.
Shared fields live in `media_item`; type-specific fields live in `book` and `movie`, so the database can enforce
real constraints for each type. The type and the creators (authors or directors) are exposed through polymorphic
`getType()` / `getCreators()` rather than `instanceof` checks, which also stays correct when Hibernate hands back
a lazy-loading proxy.

**DTOs at the boundary.** Controllers only exchange Java `record` DTOs, never entities. Conversion happens
inside the service's transaction (lazy collections are copied there), and `open-in-view` is disabled so
lazy-loading mistakes surface during development instead of being hidden.

**Two layers of validation.** Bean Validation on the request records (`@NotBlank`, `@Positive`, `@Min/@Max`…)
rejects malformed input at the edge; the entities enforce the domain rules no matter who calls them.

**Consistent errors.** A `@RestControllerAdvice` maps every failure to the same JSON shape — validation errors,
malformed JSON and bad path ids to **400**, wrong credentials to **401**, missing (or someone else's) data to
**404**, duplicate emails to **409**:

```json
{ "statusCode": 400, "error": "Bad Request", "message": "rating must be less than or equal to 10", "timestamp": "…" }
```

**No N+1 queries.** Loading the shelf used to run 1 + 2N queries (one per entry for its item, one for its
creators — 21 for 10 entries). A `join fetch` plus batch fetching brought it to **3 queries regardless of shelf
size**, and a test counts the SQL statements so it can't regress.

**Schema as code.** The database is managed by versioned Flyway migrations (`V1__init.sql`, `V2__users.sql`)
reviewed in pull requests like any other code. Hibernate only *validates* the schema (`ddl-auto=validate`), so a
mismatch fails at startup instead of silently changing production.

**Frontend state in one place.** Pinia stores own the shelf and the logged-in user, and a single `send()` helper
makes every API call (CSRF header, error messages, session expiry), so pages never talk to `fetch` directly.

## Security

- **Session-based auth with Spring Security.** Logging in stores the user in a server-side session; the browser
  only holds an `HttpOnly`, `SameSite=Lax` cookie (`Secure` in production) that JavaScript can't read. The
  frontend and API share one origin through nginx, so no tokens live in `localStorage`.
- **CSRF protection.** The token lives in an `XSRF-TOKEN` cookie and must come back in an `X-XSRF-TOKEN` header on
  every `POST`/`PATCH`/`DELETE`. Another site can make the browser send our cookies, but can't read them to
  forge the header.
- **Passwords** are hashed with BCrypt; the API never returns the hash. Wrong password and unknown email get the
  *same* answer, so accounts can't be enumerated. A new session id is issued at login (no session fixation).
- **Data isolation.** Every entry query is scoped to the logged-in user (`findByIdAndOwnerId`). Someone else's
  entry returns **404**, not 403, so ids can't be probed. An integration test and an E2E test both prove that
  user B can't read, change or delete user A's entries.
- **At the edge.** The app is published through a Cloudflare Tunnel (no open ports on the server), and a
  rate-limiting rule throttles login and registration attempts.

## API

Base path: `/api/v1`. Everything except `csrf`, `register` and `login` requires a logged-in session (`401` otherwise),
and every `POST`/`PATCH`/`DELETE` needs the `X-XSRF-TOKEN` header.

| Method | Path | Description |
|---|---|---|
| `GET` | `/auth/csrf` | Sets the `XSRF-TOKEN` cookie (`204`) |
| `POST` | `/auth/register` | Create an account and log in — `{ "email", "password", "displayName" }` (`201`) |
| `POST` | `/auth/login` | Log in — `{ "email", "password" }` |
| `POST` | `/auth/logout` | End the session (`204`) |
| `GET` | `/auth/me` | The logged-in user |
| `GET` | `/entries` | Your shelf |
| `GET` | `/entries/{id}` | One of your entries |
| `POST` | `/entries` | Add a media item to your shelf — `{ "mediaItemId": 1 }` |
| `POST` | `/entries/{id}/start` | Start an entry — `{ "dateStarted": "2026-11-20" }` |
| `POST` | `/entries/{id}/finish` | Finish an entry — `{ "dateFinished": "2026-11-25", "rating": 8 }` (rating 0–10, optional) |
| `POST` | `/entries/{id}/drop` | Drop an entry |
| `PATCH` | `/entries/{id}/notes` | Update notes — `{ "notes": "…" }` |
| `DELETE` | `/entries/{id}` | Remove an entry (`204`); the media item goes too once no shelf uses it |
| `GET` | `/media` | List all media items |
| `GET` | `/media/{id}` | Get one media item |
| `POST` | `/media/books` | Create a book |
| `POST` | `/media/movies` | Create a movie |

A ready-to-use [Bruno](https://www.usebruno.com/) collection is in [`bruno/`](bruno/).

## Project structure

```
PageFrame/
├── page-frame/                Spring Boot backend
│   └── src/main/
│       ├── java/site/davidhebert/page_frame/
│       │   ├── model/         JPA entities and domain rules (MediaItem, Book, Movie, Entry, AppUser)
│       │   ├── repository/    Spring Data repositories
│       │   ├── service/       Transactional application logic (entries, auth)
│       │   ├── controller/    REST endpoints
│       │   ├── security/      Spring Security config, session login, user lookup
│       │   ├── dto/           Request/response records
│       │   └── exception/     Custom exceptions + global error handler
│       └── resources/db/migration/   Flyway migrations
├── frontend/                  Vue 3 + TypeScript app
│   ├── src/
│   │   ├── api/               The one HTTP helper (CSRF, errors, 401 handling)
│   │   ├── views/             Pages (login/register, shelf, pinboard, add book)
│   │   ├── components/        Entry card, flip card, star rating, finish dialog, nav
│   │   ├── stores/            Pinia stores (auth, entries)
│   │   ├── router/            Routes + login guard
│   │   └── types/             TypeScript mirrors of the API DTOs
│   └── e2e/                   Playwright end-to-end tests
├── bruno/                     API request collection
├── .github/workflows/         CI/CD pipeline
├── docker-compose.yml         PostgreSQL for local development
└── docker-compose.prod.yml    Full stack: db + backend + frontend (nginx)
```

## Running locally

**Prerequisites:** JDK 21, Node.js 22.18+ (or 24+), Docker.

### The whole stack in Docker (easiest)

```bash
cp .env.example .env          # then set POSTGRES_PASSWORD
docker compose -f docker-compose.prod.yml up --build
```

Open `http://localhost:8097` and create an account. nginx serves the built frontend and proxies `/api/` to the
backend container; Flyway creates the schema on first start.

### Or run each part for development

**1. Start PostgreSQL**

```bash
cp .env.example .env          # then set POSTGRES_PASSWORD
docker compose up -d
```

**2. Start the backend** (from `page-frame/`)

```bash
export POSTGRES_PASSWORD=your-password
export DB_URL=jdbc:postgresql://localhost:5432/pageframe
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

**3. Start the frontend** (from `frontend/`)

```bash
npm install
npm run dev
```

Open `http://localhost:5173`. Vite proxies `/api` to the backend, so the session cookie and CSRF work the same
way they do in production.

## Tests

| Level | What | Tooling |
|---|---|---|
| **Domain** | `Entry` lifecycle rules, `Book`/`Movie` validation, `equals`/`hashCode` contract | JUnit 5, AssertJ |
| **Service** | `EntryService` logic, ownership scoping, orphan clean-up | Mockito |
| **Web layer** | Routes, status codes, JSON shape, validation and error responses, 401/403 with the real security config | `@WebMvcTest`, MockMvc |
| **Integration** | Flyway migrations + Hibernate validation, repositories, the full auth flow with real sessions, user isolation, and a **query-count test** guarding against N+1 | Testcontainers (PostgreSQL 18) |
| **End-to-end** | A real browser against the full Docker stack (nginx → Spring → Postgres): sign up, log in/out, add/start/finish/drop/remove, pinboard filters, error messages, two users who can't see each other's books | Playwright |

```bash
cd page-frame && ./mvnw test          # unit, web and integration tests (Docker must be running)

docker compose -f docker-compose.prod.yml up -d --build
cd frontend && npm run test:e2e       # end-to-end tests
```

Every E2E test registers its own fresh user, so tests run in parallel and never share data.

## CI/CD and deployment

Every pull request runs the checks for the parts it changed; all of them are required before anything can merge
into `main`. Merging builds the images and ships them to a self-hosted server with no manual steps:

```
PR ──► Detect changes ─► Backend tests ──┐
                         Frontend build ─┤
                         E2E tests ──────┴─► (merge to main) ─► Publish images ─► Deploy to NAS
```

| Stage | What happens |
|---|---|
| **Detect changes** | A docs-only change skips everything; a frontend-only change skips the Java build and image |
| **Test** | `./mvnw verify` (unit, web, Testcontainers integration) and `npm run build` (`vue-tsc` + Vite) |
| **E2E** | Builds both images, starts the full stack with a throwaway database, runs Playwright; uploads the HTML report and container logs on failure |
| **Publish** | Multi-stage Docker builds for the backend (Maven → JRE, non-root user) and frontend (Node → unprivileged nginx), pushed to GitHub Container Registry, tagged `latest` and with the commit SHA. Docker layers are cached in the GitHub Actions cache |
| **Deploy** | The runner joins the private Tailscale network as an ephemeral `tag:ci` node, SSHes into the server and runs `docker compose pull && docker compose up -d`; Flyway migrates the database on startup |

**Security decisions**

- **No inbound ports.** The server is never exposed directly. The CI runner reaches it over Tailscale (an access
  rule only lets `tag:ci` reach SSH on that one machine), and visitors reach it through a Cloudflare Tunnel.
- **A deploy key that can only deploy.** The SSH key is pinned in `authorized_keys` with
  `restrict,command="…/deploy.sh"`. Whatever the client asks for, the key runs that script and nothing else: no
  shell, no port forwarding. Tailscale SSH is turned off on the server for this reason, because it bypasses
  `authorized_keys`.
- **Least-privilege credentials.** The Tailscale OAuth client can only create `tag:ci` auth keys; the registry
  token is the built-in `GITHUB_TOKEN` scoped to `packages: write`; the host key is pinned through `known_hosts`
  instead of turning off host verification.
- **Protected `main`.** Changes go through pull requests with required status checks (including E2E); force
  pushes and deletion are blocked.
- **Secrets stay out of git.** Database passwords come from environment variables and `.env` files that are
  git-ignored.

## Roadmap

- [x] CI with GitHub Actions, Docker images, and automatic deployment to a self-hosted server
- [x] Repository and integration tests against a real PostgreSQL with Testcontainers
- [x] Database migrations with Flyway
- [x] End-to-end tests with Playwright
- [x] User accounts and authentication
- [ ] Search books and movies through Open Library / TMDB instead of typing details by hand
- [ ] Home page with "currently reading"
- [ ] Movie flow and a book/movie mode
- [ ] Series and box sets
- [ ] Demo account for visitors
- [ ] Cover images on cards