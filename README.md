# PageFrame
 
[![CI](https://github.com/dhebert612/PageFrame/actions/workflows/ci.yml/badge.svg)](https://github.com/dhebert612/PageFrame/actions/workflows/ci.yml)
 
**A cozy, scrapbook-style tracker for the books you read and the movies you watch.**
 
Add something to your shelf, start it, finish it, rate it — and it gets pinned to a corkboard,
where each card flips over to show what you thought of it.
 
![PageFrame shelf](docs/screenshots/shelf.png)
 
<!-- Add more screenshots here, e.g. the pinboard and a flipped card:
![Pinboard](docs/screenshots/pinboard.png)
-->
 
---
 
## Features
 
- **Shelf** — every book and movie you track, with its status: *Planned*, *In progress*, *Finished* or *Dropped*
- **Entry lifecycle** — start, finish (with a date, a half-star rating and notes), revisit, or remove
- **Pinboard** — finished entries pinned to a corkboard; click a card to flip it and see your rating and notes
- **Add books** with multiple authors, genres, year and page count
- **Clear error messages** — validation rules live in the backend and are shown directly in the UI
 
## Tech stack
 
| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 4 (Web MVC, Data JPA), Hibernate |
| Database | PostgreSQL 18 (Docker) |
| Frontend | Vue 3 (Composition API, `<script setup>`), TypeScript, Pinia, Vue Router, Vite |
| Testing | JUnit 5, AssertJ, Mockito, Spring `@WebMvcTest` |
| Delivery | Docker (multi-stage builds), nginx, GitHub Actions, GHCR, Tailscale |
| Tooling | Maven, Docker Compose, Bruno (API collection) |
 
## Architecture highlights
 
**A domain model that protects its own rules.** `Entry` has no setters for its status, rating or dates.
State changes go through intention-revealing methods — `start()` and `finish()` — which update every related
field together and reject invalid transitions (a rating outside 0–10, a finish date before the start date…).
An entry can't be put into an inconsistent state, so the rest of the code never has to check for one.
 
**Inheritance mapped with `JOINED`.** `MediaItem` is an abstract entity with `Book` and `Movie` subclasses.
Shared fields live in `media_item`; type-specific fields live in `book` and `movie`, so the database can enforce
real constraints for each type. The item's type is exposed through a polymorphic `getType()` rather than
`instanceof` checks, which also stays correct when Hibernate hands back a lazy-loading proxy.
 
**DTOs at the boundary.** Controllers only exchange Java `record` DTOs, never entities. Conversion happens
inside the service's transaction (lazy collections are copied there), and `open-in-view` is disabled so
lazy-loading mistakes surface during development instead of being hidden.
 
**Consistent errors.** A `@RestControllerAdvice` maps `NotFoundException` to **404** and domain rule violations
to **400**, always with the same JSON shape:
 
```json
{ "statusCode": 400, "error": "Bad Request", "message": "rating must be between 0 - 10", "timestamp": "…" }
```
 
**Frontend state in one place.** A Pinia store owns the list of entries and every API call, so the shelf and the
pinboard stay in sync without refetching. TypeScript interfaces mirror the backend DTOs.
 
## API
 
Base path: `/api/v1`
 
| Method | Path | Description |
|---|---|---|
| `GET` | `/entries` | List all entries |
| `GET` | `/entries/{id}` | Get one entry |
| `POST` | `/entries` | Add a media item to the shelf — `{ "mediaItemId": 1 }` |
| `POST` | `/entries/{id}/start` | Start an entry — `{ "dateStarted": "2026-11-20" }` |
| `POST` | `/entries/{id}/finish` | Finish an entry — `{ "dateFinished": "2026-11-25", "rating": 8 }` (rating 0–10, optional) |
| `PATCH` | `/entries/{id}/notes` | Update notes — `{ "notes": "…" }` |
| `DELETE` | `/entries/{id}` | Remove an entry (`204 No Content`) |
| `GET` | `/media` | List all media items |
| `GET` | `/media/{id}` | Get one media item |
| `POST` | `/media/books` | Create a book |
| `POST` | `/media/movies` | Create a movie |
 
A ready-to-use [Bruno](https://www.usebruno.com/) collection is in [`bruno/`](bruno/).
 
## Project structure
 
```
PageFrame/
├── page-frame/        Spring Boot backend
│   └── src/main/java/site/davidhebert/page_frame/
│       ├── model/        JPA entities and domain rules (MediaItem, Book, Movie, Entry)
│       ├── repository/   Spring Data repositories
│       ├── service/      Transactional application logic
│       ├── controller/   REST endpoints
│       ├── dto/          Request/response records
│       └── exception/    Custom exceptions + global error handler
├── frontend/          Vue 3 + TypeScript app
│   └── src/
│       ├── views/        Pages (shelf, pinboard, add book)
│       ├── components/   Entry card, flip card, star rating, finish dialog
│       ├── stores/       Pinia store (all API calls)
│       └── types/        TypeScript mirrors of the API DTOs
├── bruno/             API request collection
├── .github/workflows/ CI/CD pipeline
├── docker-compose.yml       PostgreSQL for local development
└── docker-compose.prod.yml  Full stack: db + backend + frontend (nginx)
```
 
## Running locally
 
**Prerequisites:** JDK 21, Node.js 22.18+ (or 24+), Docker.
 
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
 
The API runs on `http://localhost:8080`. Tables are created automatically on first start.
 
**3. Start the frontend** (from `frontend/`)
 
```bash
npm install
npm run dev
```
 
Open `http://localhost:5173`. Vite proxies `/api` to the backend, so no CORS setup is needed.
 
### Or run the whole stack in Docker
 
```bash
docker compose -f docker-compose.prod.yml up --build
```
 
Open `http://localhost:8097`. nginx serves the built frontend and proxies `/api/` to the backend container.
 
## Tests
 
```bash
cd page-frame
./mvnw test
```
 
- **Domain unit tests** — `Entry` lifecycle rules, `Book`/`Movie` validation, `equals`/`hashCode` contract
- **Service tests** — `EntryService` with Mockito-mocked repositories
- **Web-layer tests** — `@WebMvcTest` slices checking routes, status codes, JSON shape and error responses
 
## CI/CD and deployment
 
Every pull request runs the backend tests and a type-checked frontend build; both are required checks before
anything can merge into `main`. Merging to `main` builds the images and ships them to a self-hosted NAS with no
manual steps:
 
```
PR ──► Backend tests ─┐
       Frontend build ┴─► (merge to main) ─► Publish images ─► Deploy to NAS
```
 
| Stage | What happens |
|---|---|
| **Test** | `./mvnw verify` (JUnit, Mockito, `@WebMvcTest`) and `npm run build` (`vue-tsc` + Vite), with Maven and npm caches |
| **Publish** | Multi-stage Docker builds for the backend (Maven → JRE, non-root user) and frontend (Node → unprivileged nginx), pushed to GitHub Container Registry, tagged `latest` and with the commit SHA. Docker layers are cached in the GitHub Actions cache, so dependencies are only re-downloaded when `pom.xml` or `package-lock.json` change |
| **Deploy** | The runner joins the private Tailscale network as an ephemeral `tag:ci` node, SSHes into the NAS and runs `docker compose pull && docker compose up -d` |
 
**Security decisions**
 
- **No inbound ports.** The NAS is never exposed to the internet. The CI runner reaches it over Tailscale, and an
  access rule only lets `tag:ci` reach SSH on that one machine.
- **A deploy key that can only deploy.** The SSH key is pinned in `authorized_keys` with
  `restrict,command="…/deploy.sh"`. Whatever the client asks for, the key runs that script and nothing else: no shell,
  no port forwarding. Tailscale SSH was turned off on the NAS for this reason, because it bypasses `authorized_keys`.
- **Least-privilege credentials.** The Tailscale OAuth client can only create `tag:ci` auth keys; the registry token is
  the built-in `GITHUB_TOKEN` scoped to `packages: write`; the host key is pinned through `known_hosts` instead of
  turning off host verification.
- **Protected `main`.** Changes go through pull requests with required status checks; force pushes and deletion are blocked.
- **Secrets stay out of git.** Database passwords come from environment variables and `.env` files that are git-ignored.
 
## Roadmap
 
- [x] CI with GitHub Actions, Docker images, and automatic deployment to a self-hosted server
- [ ] Search books and movies through Open Library / OMDB instead of typing details by hand
- [ ] Cover images on cards
- [ ] Repository tests against a real PostgreSQL with Testcontainers
- [ ] User accounts and authentication
 