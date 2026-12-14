# DevConnect — Lab 01 (Group C)

Spring Boot REST API for the DevConnect Developer and Project modules, completed
end to end: DTOs at the API boundary, business logic and mapping in the service
layer, and JPA/JPQL persistence in PostgreSQL.

- **Group:** C
- **Starter:** [ayushsharmasst/DevConnectGroupC](https://github.com/ayushsharmasst/DevConnectGroupC)
  (kept as the `upstream` remote)
- **Stack:** Java 17+, Spring Boot 4.1.2, Spring Data JPA / Hibernate, PostgreSQL
- **Postman collection:** [`postman/DevConnect-Lab01-GroupC.postman_collection.json`](postman/DevConnect-Lab01-GroupC.postman_collection.json)
  (36 requests covering every endpoint plus the conflict and not-found cases)

---

## 1. Setup

### Database

Create the role and database, then let Hibernate build the schema
(`spring.jpa.hibernate.ddl-auto=update`):

```sql
CREATE ROLE devconnect_user WITH LOGIN PASSWORD 'choose-your-own';
CREATE DATABASE devconnect OWNER devconnect_user;
```

### Credentials

No password is committed to this repository. `application.properties` reads the
connection from the environment:

| Variable                 | Required | Default                                        |
|--------------------------|----------|------------------------------------------------|
| `DEVCONNECT_DB_URL`      | no       | `jdbc:postgresql://localhost:5432/devconnect`   |
| `DEVCONNECT_DB_USERNAME` | no       | `devconnect_user`                               |
| `DEVCONNECT_DB_PASSWORD` | **yes**  | none — startup fails if unset                   |

```bash
# PowerShell
$env:DEVCONNECT_DB_PASSWORD = "choose-your-own"
./mvnw spring-boot:run

# bash
export DEVCONNECT_DB_PASSWORD="choose-your-own"
./mvnw spring-boot:run
```

The app starts on `http://localhost:8080`; `GET /health` is a quick liveness check.
`application-local.properties` and `.env` are git-ignored if you prefer a file.

---

## 2. Endpoints

Base path: `/api/v1`

### Developers

| Method  | Path                                       | Body DTO                  | Success | Other statuses |
|---------|--------------------------------------------|---------------------------|---------|----------------|
| `POST`   | `/developers`                              | `CreateDeveloperRequest`  | 201 + `Location` | 400 validation, 409 email/phone taken |
| `GET`    | `/developers`                              | —                         | 200 (`[]` when empty) | — |
| `GET`    | `/developers/{id}`                         | —                         | 200     | 404 |
| `GET`    | `/developers/search?skill=&name=`          | —                         | 200 (`[]` when no match) | — |
| `PUT`    | `/developers/{id}`                         | `UpdateDeveloperRequest`  | 200     | 400, 404, 409 |
| `PATCH`  | `/developers/{id}`                         | `PatchDeveloperRequest`   | 200     | 400, 404, 409 |

### Projects

| Method  | Path                                       | Body DTO                | Success | Other statuses |
|---------|--------------------------------------------|-------------------------|---------|----------------|
| `POST`   | `/projects`                                | `CreateProjectRequest`  | 201 + `Location` | 400, 404 unknown owner/member, 409 duplicate title or repeated member |
| `GET`    | `/projects`                                | —                       | 200 (`[]` when empty) | — |
| `GET`    | `/projects/{projectId}`                    | —                       | 200     | 404 |
| `GET`    | `/projects/search?skill=`                  | —                       | 200 (`[]` when no match) | — |
| `GET`    | `/projects/developer/{developerId}`        | —                       | 200     | 404 unknown developer |
| `PUT`    | `/projects/{projectId}`                    | `UpdateProjectRequest`  | 200     | 400, 404, 409 |
| `PATCH`  | `/projects/{projectId}`                    | `PatchProjectRequest`   | 200     | 400, 404, 409 |

GET endpoints take their input from the path and query string only — they have no
request-body DTOs. A search that matches nothing returns `200` with an empty
array, not `404`: the collection resource exists, it is simply empty.

---

## 3. Request / response fields

### `CreateDeveloperRequest` · `UpdateDeveloperRequest` (PUT)

| Field              | Type           | Notes |
|--------------------|----------------|-------|
| `name`             | string         | required, 2–100 chars |
| `email`            | string         | required, unique across developers |
| `phoneNumber`      | string         | required, unique across developers |
| `bio`              | string         | required, ≤ 1000 chars |
| `city`             | string         | optional |
| `yearsOfExperience`| number         | required, 0–60 |
| `githubUrl`        | string         | optional (maps to the entity's `github_url`) |
| `linkedInUrl`      | string         | optional |
| `skills`           | array\<string> | skill **names**, e.g. `["Java","Spring Boot"]` |

`id`, `createdAt` and `updatedAt` are server-controlled and are not accepted in
any request body. The two DTOs are separate types rather than one reused type:
create additionally establishes identity (uniqueness against a brand-new row),
and the contracts are free to diverge.

### `PatchDeveloperRequest` (PATCH)

Same fields, all optional, all without `@NotBlank`/`@NotNull`.

### `CreateProjectRequest` · `UpdateProjectRequest` (PUT) · `PatchProjectRequest`

| Field                | Type                   | Notes |
|----------------------|------------------------|-------|
| `projectTitle`       | string                 | required on create/PUT, ≤ 255 chars |
| `projectDescription` | string                 | required on create/PUT, ≤ 2000 chars |
| `ownerId`            | number                 | required on create/PUT; resolved via `DeveloperRepository` |
| `skills`             | array\<string>         | free-text tags stored on the project |
| `techStack`          | array\<string>         | skill **names**, resolved onto shared `Skill` rows |
| `gitHubUrl`          | string                 | optional |
| `members`            | array\<`{developerId, role}`> | `role` ∈ `ADMIN` \| `MENTOR` \| `MEMBER` |

`projectId` and `projectCreatedAt` are server-controlled.

### Response DTOs

| DTO | Used by | Carries |
|-----|---------|---------|
| `DeveloperResponse` | POST / GET by id / PUT / PATCH | full profile, `skills` as `SkillResponse`, `ownedProjects` as `ProjectRefResponse`, `joinedProjects` as `DeveloperMembershipResponse`, timestamps |
| `DeveloperSummaryResponse` | list + search | id, name, email, city, yearsOfExperience, skill **names** |
| `DeveloperRefResponse` | embedded in project responses | id, name, email |
| `ProjectResponse` | POST / GET by id / PUT / PATCH | full project, `owner` as `DeveloperRefResponse`, `techStack` as `SkillResponse`, `members` as `ProjectMemberResponse` |
| `ProjectSummaryResponse` | list + search + by-developer | projectId, title, ownerId, ownerName, skills, techStack names, gitHubUrl |
| `ProjectRefResponse` | embedded in developer responses | projectId, projectTitle |

Related records appear as ids or bounded summaries, never as nested entity
graphs, so every response has a fixed depth and no `Developer → Project →
Developer` cycle. No persistence entity is accepted or returned at any
controller boundary.

---

## 4. Update semantics

### PUT — full replacement

Every client-owned field is overwritten. **An optional field the request omits
is cleared**, which is what distinguishes PUT from PATCH here. Preserved across a
PUT: `id`/`projectId`, `createdAt`/`projectCreatedAt`, and a developer's
owned/joined project relationships. For projects the member list is replaced
wholesale; a developer who appears in both the old and new list keeps their
membership row and its `joined_at`, with only the role refreshed.

### PATCH — partial update

- A field **omitted** from the body is left unchanged.
- A field sent **explicitly as `null`** is indistinguishable from an omitted one
  under plain Jackson binding, so it is **also treated as "leave unchanged"**.
  PATCH therefore cannot null out a field — use PUT to clear optional fields.
- A supplied **collection replaces** the stored one; it is not merged. Send
  `[]` to empty `skills`, `techStack` or `members`.
- Validation constraints only fire on fields that are present, so a one-field
  PATCH is not rejected for the fields it leaves out.

---

## 5. Duplicate and relationship rules

| Rule | Status |
|------|--------|
| Developer `email` unique (case-insensitive) | 409 |
| Developer `phoneNumber` unique | 409 |
| An update may keep the developer's **own** email/phone | 200 — no false conflict |
| One owner may not hold two projects with the same title (case-insensitive) | 409 |
| The same title under a **different** owner | 201 — allowed |
| The same developer listed twice in one `members` array | 409 |
| Unknown `ownerId` or member `developerId` | 404 |

Skill names are resolved case-insensitively onto existing `Skill` rows and
inserted when new, so the vocabulary never fragments into `Java` / `java` /
`JAVA`; duplicates inside a single request are collapsed so a join table never
receives the same pair twice.

---

## 6. Structure

```
controller/   DeveloperController, ProjectController    — HTTP in/out + delegation only
service/      DeveloperService, ProjectService          — interfaces that speak DTOs
service/impl/ *ServiceImpl                              — business logic, transactions
mapper/       DeveloperMapper, ProjectMapper            — DTO <-> entity conversion
repository/   Developer, Project, Skill, ProjectMember  — JpaRepository + derived + JPQL
dto/          developer/, project/, skill/              — request and response contracts
model/        Developer, Project, ProjectMember, Skill, ProjectMemberRole  (group's model, retained)
exception/    ResourceNotFoundException, DuplicateResourceException, ApiExceptionHandler
```

Mapping lives in the mapper classes, which the services call; the mappers never
touch a repository. Each service method is `@Transactional`, which is what lets a
mapper walk the lazy `skills`, `ownedProjects` and `members` collections while
building a response.

### Repository queries

`JpaRepository` covers `save`, `findById`, `findAll` and `existsById`. Added on top:

**Derived methods** — `findByEmail`, `findByPhoneNumber`, `existsByEmailIgnoreCase`,
`existsByPhoneNumber`, `findByNameIgnoreCase` (Skill),
`findByProjectOwner_Id`, `existsByProjectTitleIgnoreCaseAndProjectOwner_Id`,
`findByProject_ProjectIdAndDeveloper_Id` (ProjectMember).

**Custom JPQL** — where a derived name would be unclear or insufficient:

```java
// developers holding a skill — DISTINCT, so the join cannot repeat a developer
SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s.name) = LOWER(:skill)

// projects a developer owns OR is a member of, in one query
SELECT DISTINCT p FROM Project p LEFT JOIN p.members m
WHERE p.projectOwner.id = :developerId OR m.developer.id = :developerId
```

`DISTINCT` and a merge keyed by id keep joined collections from returning the
same profile or project twice — a developer who both owns a project and is
listed as a member of it still appears once.

**Project skill search covers both collections the model defines.** `Project`
carries a `techStack` `@ManyToMany` to shared `Skill` rows *and* a `skills`
`@ElementCollection` of free-text tags. `/projects/search` queries both (one
JPQL join per collection — note the tag query compares `LOWER(tag)` directly,
since the joined value *is* the string) and merges the results by project id.

---

## 7. Checks performed

Verified with curl against PostgreSQL; the same requests are in the Postman
collection. Results observed:

**Developers**
- Create → `201` + `Location: /api/v1/developers/1`; retrieve by id → `200`
- List → `200` with summaries (no bio, no project graph)
- Lowercase `"java"` on a second developer reused `Skill` id 1 — no duplicate row
- Duplicate email → `409`; duplicate phone → `409`; unknown id → `404`
- Invalid body → `400` with a `fieldErrors` map
- Skill search `java` → both developers; `COBOL` → `200` `[]`; `skill=Java&name=nam` → one
- **PUT** → `bio` replaced, omitted `city`/`linkedInUrl` cleared, `id`/`createdAt`
  and both project relationships preserved; keeping its own email/phone was not a conflict
- **PATCH** `{"city":"Gurugram"}` → only `city` changed, all 9 other fields identical
- **PATCH** `{"githubUrl":null,"bio":null}` → both unchanged, as documented
- **PATCH** `{"skills":[...]}` → replaced wholesale, `city` untouched
- **PATCH** email to a taken address → `409`

**Projects**
- Create with owner, members and techStack → `201`; `membershipId` and `joinedAt` populated
- Duplicate title for the same owner → `409`; same title, different owner → `201`
- Unknown owner → `404`; the same developer twice in `members` → `409`
- Search by techStack skill `java` → 2 projects; by tag `rest` → 1; `haskell` → `200` `[]`
- `/projects/developer/1` → the project owned + the project joined, each once
- `/projects/developer/777` → `404`
- **PUT** → title/description/techStack replaced, omitted `skills`/`gitHubUrl` cleared,
  retained member kept `membershipId` 1 and its original `joined_at` with the role
  updated `MENTOR` → `ADMIN`, `projectCreatedAt` preserved
- **PATCH** description only → every other field unchanged
- **PATCH** `{"members":[]}` → memberships removed; confirmed deleted in `project_members`
- **PUT** unknown project → `404`

**Persistence** — the app was stopped and restarted; developers, projects, skills
and the PATCHed skill set were all still present and correct. Row counts were
checked directly in psql after the membership delete. Response JSON was inspected
for recursion and unintended fields: none found.

---

## 8. Notes on the starter

Changes beyond filling in the TODOs, all of which were needed to make the
modules work:

- `ProjectServiceImpl` held a `ConcurrentHashMap` in-memory store and returned
  `List.of()` / `null` from every method. Removed in favour of JPA.
- `Skill` had no getters, setters or constructors, so it could not be mapped.
- `Developer.setSkills` and `addSkills` had inverted null checks
  (`if (skills == null) this.skills = skills;`) and silently dropped every
  skill passed in. Collection setters now replace contents in place rather than
  reassigning, which is what a Hibernate-managed collection requires.
- `CreateDeveloperRequest` was missing `phoneNumber`, which the entity requires
  and the uniqueness check reads, and `city` and `skills`.
- `DeveloperController.getDevelopersBySkill` had an unused `cpunt` parameter.
- `ProjectRepository`, `SkillRepository` and `ProjectMemberRepository` did not exist.
- `GET /api/v1/projects` returned `404` on an empty table; it now returns `200 []`.
- Controllers returned entities directly; they now exchange DTOs only.
- A stale local schema from earlier versions of the model (a `developer_skills`
  table with a leftover non-nullable `id` column, duplicate `skill`/`skills`
  columns) was dropped and rebuilt from the current entities. All tables were
  empty, so no data was lost.

**Beyond the lab's scope, included deliberately:** a small
`@RestControllerAdvice` maps `ResourceNotFoundException` → 404 and
`DuplicateResourceException` → 409 so those stay distinguishable without pushing
persistence knowledge into the controllers, and `@Valid` is wired up since the
starter's DTO already carried Bean Validation annotations and the dependency was
already in the POM. Pagination and authentication were not required and are not
implemented.

## 9. Incomplete work

None — all required endpoints for both modules are implemented end to end, with
no placeholder returns, unfinished DTO conversions, hardcoded results or
in-memory stores remaining.
