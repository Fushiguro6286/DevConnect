# DevConnect API: Lab 01 (Group B)

Spring Boot course, Lab 01: complete the **Developer** and **Project** modules with request/response DTOs, service logic and JPA queries.

- **Group:** B
- **Starter:** [ayushsharmasst/DevConnectGroupB](https://github.com/ayushsharmasst/DevConnectGroupB). The first commit is the starter code as provided; later commits are my changes.
- **Stack:** Spring Boot 4.1.2, Spring Data JPA (Hibernate), PostgreSQL, Java 17+.

The group's packages (`controller`, `dto`, `model`, `repository`, `service`, `service/Impl`), entity model and layered structure are retained.

## Contents

1. [Setup](#1-setup)
2. [Endpoints](#2-endpoints)
3. [DTO contracts](#3-dto-contracts)
4. [Repository queries](#4-repository-queries)
5. [Changes made to the starter](#5-changes-made-to-the-starter)
6. [Checks performed](#6-checks-performed)
7. [Troubleshooting](#troubleshooting)
8. [Incomplete work and notes](#7-incomplete-work-and-notes)

---

## 1. Setup

### Database

1. Create the role and database once, as a PostgreSQL superuser:
   ```bash
   psql -U postgres -f db/setup.sql      # edit the password in the file first
   ```
2. Give the app your credentials. **No password is committed.** Choose one of these:
   - copy `local.properties.example` to `local.properties` (git-ignored) and fill it in, or
   - set environment variables `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.

   Defaults: `DB_URL=jdbc:postgresql://localhost:5432/devconnectB`, `DB_USERNAME=devconnect_b`.

Hibernate creates or updates the tables on start (`ddl-auto=update`): `developers`, `skills`, `developer_skills`, `projects`, `project_skills`, `project_members`.

### Run

```bash
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
# or
./mvnw -DskipTests package && java -jar target/DevConnect-0.0.1-SNAPSHOT.jar
```

The API listens on `http://localhost:8080`, and `GET /health` returns a liveness message.

> `DevConnectApplicationTests.contextLoads` starts the full context, so it needs the database configured too.

---

### Project structure

```
src/main/java/com/devconnect/DevConnect
├── controller/     DeveloperController, ProjectController, HealthController (HTTP only)
├── dto/
│   ├── developer/  Create / Update / Patch request DTOs, DeveloperResponseDTO, DeveloperSummaryDTO
│   └── project/    Create / Update / Patch request DTOs, ProjectResponseDTO, ProjectMemberSummaryDTO
├── exception/      ResourceNotFoundException (404), DuplicateResourceException (409)
├── model/          JPA entities: Developer, Project, ProjectMember, Skill + enums
├── repository/     Spring Data JPA repositories (derived queries + JPQL)
└── service/        Service interfaces and Impl/ classes (business rules + DTO mapping)
```

---

## 2. Endpoints

| Method | Path | Body | Success | Errors |
|---|---|---|---|---|
| POST | `/api/v1/developers` | `CreateDeveloperRequestDTO` | 201 + `Location` | 400, 409 |
| GET | `/api/v1/developers` | none | 200 `[DeveloperResponseDTO]` | none |
| GET | `/api/v1/developers/{id}` | none | 200 `DeveloperResponseDTO` | 404 |
| PUT | `/api/v1/developers/{id}` | `UpdateDeveloperRequestDTO` | 200 | 400, 404, 409 |
| PATCH | `/api/v1/developers/{id}` | `PatchDeveloperRequestDTO` | 200 | 400, 404, 409 |
| GET | `/api/v1/developers/search?skill=Java` | none | 200 `[DeveloperResponseDTO]` | 400 (blank skill) |
| POST | `/api/v1/projects` | `CreateProjectRequestDTO` | 201 + `Location` | 400, 404 (owner/member), 409 |
| GET | `/api/v1/projects` | none | 200 `[ProjectResponseDTO]` | none |
| GET | `/api/v1/projects/{id}` | none | 200 `ProjectResponseDTO` | 404 |
| PUT | `/api/v1/projects/{id}` | `UpdateProjectRequestDTO` | 200 | 400, 404, 409 |
| PATCH | `/api/v1/projects/{id}` | `PatchProjectRequestDTO` | 200 | 400, 404, 409 |
| GET | `/api/v1/projects/search?skill=Kotlin` | none | 200 `[ProjectResponseDTO]` | 400 (blank skill) |
| GET | `/api/v1/projects/developers/{id}` | none | 200 `[ProjectResponseDTO]` | 404 (unknown developer) |

**Status conventions**
- Lists and searches return **200 with `[]`** when nothing matches. They never return 404 or 204.
- **404** means an unknown id: in the path, in `ownerId` / `memberIds`, or for the developer in `/projects/developers/{id}`.
- **409** means a uniqueness rule is broken (see below).
- **400** means malformed JSON, an invalid enum value or a failed field validation.
- Error bodies are Spring Boot's default error JSON, with a readable `message`, for example `"Developer not found with id 99"`. No global exception handler is used. The service throws `ResourceNotFoundException` / `DuplicateResourceException`, which extend `ResponseStatusException`.

**Duplicate and conflict rules**
- Developer: `email` (case-insensitive), `phoneNumber`, `githubUrl` and `linkedinUrl` must be unique. These are the starter's unique columns. Checking them in the service gives a 409 instead of a database error.
- Project: one owner cannot have two projects with the same `title` (case-insensitive). Different owners may reuse a title.

---

### Example requests

Create a developer:

```bash
curl -X POST http://localhost:8080/api/v1/developers \
  -H "Content-Type: application/json" \
  -d '{"name":"Asha Rao","email":"asha@example.com","phoneNumber":"+919800000001",
       "bio":"Backend developer","yearsOfExperience":3.5,"skills":["Java","Spring Boot"]}'
```

Response `201 Created` (`Location: /api/v1/developers/1`):

```json
{
  "id": 1, "name": "Asha Rao", "email": "asha@example.com", "phoneNumber": "+919800000001",
  "city": null, "bio": "Backend developer", "yearsOfExperience": 3.5,
  "githubUrl": null, "linkedinUrl": null, "skills": ["Java", "Spring Boot"],
  "createdAt": "2026-12-15T20:57:01.951575", "updatedAt": "2026-12-15T20:57:01.951575"
}
```

Create a project owned by developer 1 with developer 2 as a member:

```bash
curl -X POST http://localhost:8080/api/v1/projects \
  -H "Content-Type: application/json" \
  -d '{"title":"DevConnect Mobile","description":"Mobile client","ownerId":1,
       "skills":["Kotlin"],"memberIds":[2]}'
```

Partial update: only `status` changes, everything else stays as it was:

```bash
curl -X PATCH http://localhost:8080/api/v1/projects/1 \
  -H "Content-Type: application/json" -d '{"status":"IN_PROGRESS"}'
```

Error example (`404`):

```json
{ "status": 404, "error": "Not Found", "message": "Developer not found with id 99",
  "path": "/api/v1/developers/99" }
```

---

## 3. DTO contracts

Entities never cross the controller boundary. Every endpoint accepts a request DTO and returns response DTOs. The mapping happens in the service layer (`from(...)` factories on the response DTOs, called inside `@Transactional` service methods; `spring.jpa.open-in-view=false`).

Server-controlled fields are never accepted from the client: `id`/`projectId`, `createdAt`, `updatedAt` and `joinedAt`.

### Developer

**`CreateDeveloperRequestDTO`** (POST)

| Field | Type | Rules |
|---|---|---|
| `name` | string | required, 2–100 chars |
| `email` | string | required, valid email, unique |
| `phoneNumber` | string | required, 7–15 digits, optional leading `+`, unique |
| `bio` | string | required, ≤ 255 chars |
| `city` | string | optional, ≤ 100 chars |
| `yearsOfExperience` | number | required, 0–60 |
| `githubUrl` | string | optional, `https://github.com/<user>`, unique |
| `linkedinUrl` | string | optional, ≤ 255 chars, unique |
| `skills` | string[] | optional skill names. Trimmed, de-duplicated ignoring case, matched to existing skills ignoring case; unknown names are created with category `General` |

**`UpdateDeveloperRequestDTO`** (PUT, full replacement): same fields and rules as create.
- Required fields must be present.
- An omitted or null optional field is **cleared**: `city`, `githubUrl`, `linkedinUrl` become `null` and `skills` becomes `[]`.
- It is a separate class even though the fields match today, because "create" and "replace" are different operations that can change independently.

**`PatchDeveloperRequestDTO`** (PATCH, partial update): all fields are optional.
- **Omitted or explicit `null` means unchanged.** A JSON null never wipes data.
- Required fields cannot be cleared: a blank `name`, `bio` or `email` returns 400.
- `""` clears an optional text field (`city`, `githubUrl`, `linkedinUrl`).
- `skills: []` removes all skills; a non-empty list replaces them.

**`DeveloperResponseDTO`**: `id, name, email, phoneNumber, city, bio, yearsOfExperience, githubUrl, linkedinUrl, skills (string[] sorted), createdAt, updatedAt`.
No project relationships are included, which prevents recursion. Use `/api/v1/projects/developers/{id}` to get a developer's projects.

### Project

**`CreateProjectRequestDTO`** (POST)

| Field | Type | Rules |
|---|---|---|
| `title` | string | required, ≤ 150 chars, unique per owner (ignoring case) |
| `description` | string | required, ≤ 255 chars |
| `status` | enum | optional: `OPEN` (default), `IN_PROGRESS`, `COMPLETED`, `CANCELLED` |
| `ownerId` | number | required, must be an existing developer (resolved through `DeveloperRepository`) |
| `skills` | string[] | optional skill names (same resolution as developers) |
| `memberIds` | number[] | optional developer ids, added as `CONTRIBUTOR`. Duplicates and the owner's id are ignored; any unknown id returns 404 |

The owner is always stored as a `ProjectMember` with role `OWNER`.

**`UpdateProjectRequestDTO`** (PUT): `title`, `description`, `status` (all required), plus `skills` and `memberIds`.
- **No `ownerId`**: ownership is fixed at creation. This is why the class is separate from the create DTO.
- Omitted `skills` / `memberIds` are treated as `[]`.
- Replacing members keeps the existing members that stay (with their role and `joinedAt`), adds new ones as `CONTRIBUTOR` and deletes the rest. The `OWNER` membership is never removed.

**`PatchProjectRequestDTO`** (PATCH): `title`, `description`, `status`, `skills`, `memberIds`, all optional.
- Omitted or `null` means unchanged.
- A blank `title` / `description` returns 400.
- `[]` clears `skills` or the non-owner members.

**`ProjectResponseDTO`**: `projectId, title, description, status, owner {developerId, name}, skills (string[]), members [{developerId, name, role, joinedAt}], createdAt, updatedAt`.
Related records are bounded summaries. No entity graph is nested.

---

## 4. Repository queries

| Repository | Method | Kind |
|---|---|---|
| `DeveloperRepository` | `findDevelopersBySkill(skill)`: `SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s.name) = LOWER(:skillName)` | JPQL |
| | `existsByEmailIgnoreCase`, `existsByPhoneNumber`, `existsByGithubInURL`, `existsByLinkedInURL` and their `...AndDeveloperIdNot` variants for updates | derived |
| `ProjectRepository` | `findProjectsBySkill(skill)`: `SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name) = LOWER(:skillName)` | JPQL |
| | `findProjectsByDeveloperId(id)`: `SELECT DISTINCT p FROM Project p LEFT JOIN p.members m WHERE p.owner.developerId = :developerId OR m.developer.developerId = :developerId` (owned **or** member of) | JPQL |
| | `existsByOwnerDeveloperIdAndTitleIgnoreCase` (+ `...AndProjectIdNot`) | derived |
| `SkillRepository` | `findByNameIgnoreCase` | derived |
| `ProjectMemberRepository` | `delete` (inherited), used when a member is removed | JpaRepository |

`DISTINCT` is used wherever a query joins a collection, so the same developer or project is never returned twice.

---

## 5. Changes made to the starter

These are fixes and additions needed to complete the lab. Each one is commented in the code.

- `Project` had no getters for most fields and **no skill relation**, so project skill search had nothing to query. I added getters/setters and a `@ManyToMany List<Skill> techStack` (join table `project_skills`), mirroring `Developer.skills` and the Group A/C starters.
- `Developer.setSkills` **appended** to the list (the starter asked "Is this method safe?"), so a PUT could never remove a skill. It now replaces the list.
- `DeveloperRepository`:
  - The JPQL `LOWER(s)` compared the `Skill` entity itself and failed validation at startup; it now compares `s.name`.
  - The native `SELECT COUNT FROM ...` was invalid SQL.
  - `findByEmailOrPhoneNumber` returned `Optional`, which throws when the email and phone belong to two different developers.
  - These were replaced by `exists...` derived queries.
- `CreateDeveloperRequestDTO`:
  - `@Pattern(regexp = "")` on `phoneNumber` matched only an empty string and rejected every phone number; it now uses a real pattern.
  - The GitHub field used a *username* regex; it now validates a GitHub URL.
  - Field names were aligned with the response DTO (`githubUrl`, `linkedinUrl`).
- `DeveloperResponseDTO` had no getters, so Jackson could not serialise it. I added getters plus `phoneNumber` and `city`.
- `DeveloperController.updateDeveloper` bound `@PathVariable Long developerId` to `{id}` and had no `@RequestBody`, so it could never receive its input.
- The unused `name` and `cpunt` search parameters were removed. Search is by `skill` only.
- `Project.touch()` was added, and the services set `updatedAt` explicitly on PUT/PATCH. A change to only skills or members does not UPDATE the parent row, so `@PreUpdate` alone would leave `updatedAt` stale.
- Database credentials moved out of `application.properties` (see Setup).
- `server.error.*` is renamed to `spring.web.error.*` in Spring Boot 4, so `spring.web.error.include-message=always` is used to show error messages.

---

## 6. Checks performed

Run against PostgreSQL 19 with the app started from the packaged jar. The Postman collection (`postman/DevConnect-GroupB-Lab01.postman_collection.json`) contains every check below as a request with tests, and **all 39 requests returned their expected status**.

**Developer module**
- [x] Create two developers → 201 with generated `id`, timestamps and a `Location` header; duplicate skill names collapsed.
- [x] Retrieve by id → 200, same data. List → 200, contains both.
- [x] Unknown id (GET / PUT / PATCH) → 404 with message.
- [x] Duplicate email (different case) → 409; duplicate phone → 409; PUT/PATCH to another developer's email/phone → 409.
- [x] Invalid body (bad email, short phone, blank bio, negative experience) → 400.
- [x] Search `skill=jAvA` → only matching developers, no duplicates. Search for an unknown skill → `[]`.
- [x] PUT → every field replaced, omitted `city` cleared, `id` and `createdAt` preserved, `updatedAt` advanced.
- [x] PATCH `{"bio": ..., "city": null}` → only `bio` changed; name, city and skills untouched. PATCH `{"githubUrl": ""}` cleared it while leaving `linkedinUrl` alone.

**Project module**
- [x] Create → 201, default status `OPEN`, owner stored as `OWNER` member, `memberIds` `[B, A, B]` → only B added as `CONTRIBUTOR`.
- [x] Same owner + same title (different case) → 409. Unknown `ownerId` / `memberIds` → 404. Invalid `status` → 400.
- [x] Retrieve, list, unknown id → 200 / 200 / 404.
- [x] Search by matching skill (case-insensitive) → only matching projects; non-matching skill → `[]`.
- [x] Projects by developer → owned **and** member-of projects, each once; unknown developer → 404.
- [x] PUT → fields replaced, `memberIds: []` removed the contributor (row deleted from `project_members`), owner kept. PUT without `status` → 400.
- [x] PATCH `status` only → title and skills untouched; PATCH `memberIds` added a contributor; PATCH title clashing with the owner's other project → 409.

**Persistence and JSON shape**
- [x] Stopped and restarted the application: developers, projects, skills and memberships were all still returned with the updated values (`R01`/`R02` in the collection). Checked the rows directly in `psql` as well.
- [x] Response JSON contains only DTO fields. There are no `ownedProjects` / `enrolledProjects` / entity graphs and no recursion; related records appear as ids or `{developerId, name}` summaries.

### Using the Postman collection

Import `postman/DevConnect-GroupB-Lab01.postman_collection.json` and set the `baseUrl` collection variable (default `http://localhost:8080`). Then run folders **1** and **2** in order. Restart the app and run folder **3**. Each run generates a new `run` id, so the collection can be re-run against the same database.

---

## Troubleshooting

| Problem | Fix |
|---|---|
| `password authentication failed for user "devconnect_b"` | The password in `local.properties` (or `DB_PASSWORD`) does not match the one used in `db/setup.sql`. |
| `database "devconnectB" does not exist` | Run `db/setup.sql` first. The name is case-sensitive, so keep the quotes in `"devconnectB"`. |
| App starts but cannot find `local.properties` | Run it from the project root. In IntelliJ, set the run configuration's working directory to the project folder. |
| `Port 8080 was already in use` | Stop the other process, or start with `--server.port=8081` and change `baseUrl` in Postman. |
| `400 Bad Request` with no obvious reason | Check the `errors` array in the response: it lists every field that failed validation. |

---

## 7. Incomplete work and notes

- All required endpoints for both modules are implemented. No placeholders or in-memory stores remain.
- Not implemented, because the lab doesn't require them: DELETE endpoints, pagination, authentication, a global exception handler. Bean Validation annotations from the starter were kept and corrected, but validation is not the focus.
- Changing a project's owner is intentionally not supported by PUT/PATCH (see the DTO contracts).
