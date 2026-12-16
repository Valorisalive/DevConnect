# DevConnect – Lab 01

**Group:** A  <!-- confirm: starter uses database `devconnecta` -->
**Stack:** Spring Boot 4.1.2, Java 17, Spring Data JPA (Hibernate), PostgreSQL

REST API for two modules, **Developer** and **Project**, with request/response DTOs, a service layer with
mappers, and JPA repositories. Entities are never accepted or returned by controllers.

## 1. Setup

### Database
```sql
CREATE USER devconnect_a WITH PASSWORD '<choose-a-password>';
CREATE DATABASE devconnecta OWNER devconnect_a;
```
Tables are created/updated automatically (`spring.jpa.hibernate.ddl-auto=update`), and data is kept between restarts.

### Credentials (not stored in the repo)
`application.properties` reads the connection from environment variables:

| Variable | Default | Notes |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/devconnecta` | |
| `DB_USERNAME` | `devconnect_a` | |
| `DB_PASSWORD` | *(none – required)* | the app will not start without it |

```bash
export DB_PASSWORD='<your-password>'      # PowerShell: $env:DB_PASSWORD='<your-password>'
./mvnw spring-boot:run
```
The app listens on `http://localhost:8080`. Health check: `GET /health`.

### Seeded skills
Skills have no controller in this lab. On the first start (empty `skills` table) `SkillDataLoader` inserts:
`1 Java, 2 Python, 3 JavaScript, 4 Spring Boot, 5 React, 6 PostgreSQL, 7 Docker, 8 AWS`.
Developers and projects reference skills **by ID** (`skillIds`, `techStackIds`).

## 2. Endpoints

### Developers – `/api/v1/developers`
| Method | Path | Purpose | Success | Errors |
|---|---|---|---|---|
| POST | `/` | create | 201 + `Location` | 400 invalid body, 404 unknown skill id, 409 email/phone exists |
| GET | `/` | list all | 200 (`[]` if none) | |
| GET | `/{id}` | get by id | 200 | 404 |
| PUT | `/{id}` | full update | 200 | 400, 404 (developer/skill), 409 (email/phone used by another developer) |
| PATCH | `/{id}` | partial update | 200 | 400 (blank required field), 404, 409 |
| GET | `/search?skill=Java` | skill search (case-insensitive, exact skill name) | 200 (`[]` if no match) | 400 blank skill |

### Projects – `/api/v1/projects`
| Method | Path | Purpose | Success | Errors |
|---|---|---|---|---|
| POST | `/` | create | 201 + `Location` | 400, 404 (owner/skill), 409 (owner already has a project with this title) |
| GET | `/` | list all | 200 (`[]` if none) | |
| GET | `/{id}` | get by id | 200 | 404 |
| PUT | `/{id}` | full update | 200 | 400, 404, 409 |
| PATCH | `/{id}` | partial update | 200 | 400, 404, 409 |
| GET | `/search?skill=Java` | projects whose tech stack contains the skill | 200 (`[]` if no match) | 400 blank skill |
| GET | `/developers/{id}` | projects **owned** by a developer | 200 (`[]` if none) | 404 unknown developer |

Empty results are **200 with `[]`** (an empty search is not a missing resource). 404 is reserved for IDs that do not exist.
Errors are returned as Spring's default JSON error body (`status`, `error`, `message`, `path`).

## 3. Request / response contracts

### Developer
**Create (POST)** and **Full update (PUT)** – same fields:

| Field | Type | Required | Notes |
|---|---|---|---|
| `name` | string | yes | 2–100 chars |
| `email` | string | yes | valid email, unique |
| `phoneNumber` | string | yes | E.164, e.g. `+919876543210`, unique |
| `bio` | string | yes | ≤ 2000 chars |
| `yearsOfExperience` | number | yes | 0–60 |
| `githubUrl`, `linkedInUrl` | string | no | valid URL |
| `skillIds` | number[] | no | resolved through `SkillRepository`; unknown id → 404 |

**Partial update (PATCH)** – the same fields, all optional.

**Response (`DeveloperResponseDTO`)**: `id, name, email, phoneNumber, bio, yearsOfExperience, githubUrl, linkedInUrl,
skills[{id,name,category}], activeProjectCount, createdAt, updatedAt`.

### Project
**Create (POST)**: `projectTitle` (req), `description` (req), `githubUrl`, `ownerId` (req, must exist), `techStackIds`.
**Full update (PUT)**: `projectTitle` (req), `description` (req), `githubUrl`, `techStackIds`.
**Partial update (PATCH)**: `projectTitle`, `description`, `githubUrl`, `techStackIds` – all optional.
**Response (`ProjectResponseDTO`)**: `id, projectTitle, description, githubUrl, owner{id,name}, techStack[{id,name,category}], createdAt`.

### Server-controlled fields
`id`, `createdAt`, `updatedAt` are never read from a request. A PUT/PATCH preserves them (and a project's owner and members).

### PUT vs PATCH semantics
* **PUT** replaces every client-modifiable field. Optional fields that are omitted are **cleared**
  (`githubUrl`/`linkedInUrl` → `null`, `skillIds`/`techStackIds` → empty).
* **PATCH** changes only the fields that are sent:
  * omitted **or explicit `null`** → unchanged (a plain DTO cannot distinguish the two, so both mean "leave it");
  * optional URL fields: send `""` to clear the value;
  * `skillIds` / `techStackIds`: if present (even `[]`) the whole list is replaced; if absent/`null` it is untouched;
  * required text fields (`name`, `email`, `phoneNumber`, `bio`, `projectTitle`, `description`) cannot be set to blank → 400.

## 4. Design decisions
* **Layers:** controller (HTTP only) → service (rules, transactions, relationship resolution) → repository (entities only).
  Entity↔DTO conversion lives in `mapper/` and is called by the services.
* **Errors without a global handler:** services throw `ResourceNotFoundException` (404), `DuplicateResourceException` (409),
  `InvalidRequestException` (400). Each is annotated with `@ResponseStatus`; no `@ControllerAdvice` is used (out of scope).
* **Duplicate rules:** developer `email` and `phoneNumber` are unique (as in the entity). A developer cannot own two projects with the
  same title (case-insensitive). On PUT/PATCH the check ignores the record being updated.
* **Projects by developer** uses the `Project.owner` relationship (`findByOwner_DeveloperId…`). The owner is chosen at creation and is not
  changeable via PUT/PATCH. This matches `activeProjectCount`, which counts owned projects. `ProjectMember` is mapped but has no endpoints in this lab.
* **Searches** use JPQL joined through the collections with `LOWER(s.name) = LOWER(:skillName)` and `SELECT DISTINCT`, so a record never
  appears twice.
* **Duplicate checks run before the managed entity is modified** – Hibernate auto-flushes dirty entities before queries, which would
  otherwise surface a DB constraint violation (500) instead of a clean 409.

### Fixes made to the starter
* `ProjectMember` used `@ManyToMany` with `@JoinColumn` on single-valued associations → changed to `@ManyToOne`.
* Skill search JPQL compared `LOWER(s)` (the entity) instead of `LOWER(s.name)`; the native `findByEmailAndPhoneNumber` returned `COUNT(*)` as an entity → removed.
* `Developer.getActiveProjectCount()` threw an NPE for a new developer; `bio` column length now matches the 2000-char DTO limit.
* `Project.setTechStack` appended instead of replacing; added `Developer.setSkills` (replace). Create did not save `yearsOfExperience`.
* Removed the committed database password (now `DB_PASSWORD`).

## 5. Verification
Import `postman/DevConnect-Lab01.postman_collection.json` into Postman (variable `baseUrl` = `http://localhost:8080`) and run the
**Developers** folder, then **Projects** – each request carries assertions on status and body. Use a fresh database so the seeded skill ids are 1–8.

Checklist (tick after running – see "Status of verification" below):

- [ ] Developer: create → retrieve by id → list
- [ ] Developer: PUT full update; PATCH one field and confirm other fields and `createdAt` unchanged; PATCH with `null` and with a blank name
- [ ] Developer: search with matching (`java`) and non-matching (`COBOL`) skill; no duplicates in results
- [ ] Developer: unknown id → 404; duplicate email/phone → 409; unknown skill id → 404
- [ ] Project: create → retrieve → list; PUT; PATCH (others unchanged); search match / no match
- [ ] Project: by developer id; unknown developer → 404; unknown owner → 404; duplicate title → 409
- [ ] Restart the application and confirm all records are still returned
- [ ] Inspect JSON: no `projectsOwned`, `members`, `developers`, `projects` or recursive structures

### Status of verification
<!-- Replace with what you actually ran, e.g. "All items above checked on <date> with Postman." and list anything that failed. -->

### Incomplete work / limitations
<!-- Write "None" or list anything you did not finish. -->
* Skills can only be referenced (seeded list); there is no skills endpoint.
* List endpoints are not paginated; Bean Validation errors use Spring's default 400 body (no global handler) – per lab scope.
