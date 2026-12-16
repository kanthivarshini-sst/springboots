# DevConnect API — Lab 01 (Group A)

Spring Boot REST API for the **DevConnect** platform (Starter: Group A `ayushsharmasst/DevConnect-2`), completing the **Developer** and **Project** modules with request/response DTO boundaries, service mapping logic, and JPA/JPQL repository queries.

---

## 1. Tech Stack & Architecture

- **Java 17** + **Spring Boot 4.1.2** (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`)
- **PostgreSQL** (`org.postgresql:postgresql`)
- **Layered structure**:
  - `controller`: `DeveloperController`, `ProjectController`, `SkillController`, `HealthController`
  - `dto`: `dto.developer.*`, `dto.project.*`, `dto.skill.*`
  - `model`: `Developer`, `Project`, `ProjectMember`, `ProjectMemberRole`, `Skill`, `DeveloperPrimaryKey`
  - `repository`: `DeveloperRepository`, `ProjectRepository`, `SkillRepository`
  - `service` / `service.Impl`: `DeveloperService`, `ProjectService`, `SkillService` and implementations

---

## 2. Database & Local Setup

### Prerequisites
- JDK 17+
- PostgreSQL running locally on port `5432`

### PostgreSQL Setup
Create the local database and user (do not commit credentials to Git):

```sql
CREATE USER devconnect_a WITH PASSWORD 'your_local_password';
CREATE DATABASE devconnecta OWNER devconnect_a;
```

### Configuration
`src/main/resources/application.properties` reads credentials from environment variables so no passwords are committed:

```properties
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/devconnecta}
spring.datasource.username=${DB_USERNAME:devconnect_a}
spring.datasource.password=${DB_PASSWORD:}
```

Set the environment variables (or create a gitignored `src/main/resources/application-local.properties`) before starting the app:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/devconnecta"
$env:DB_USERNAME="devconnect_a"
$env:DB_PASSWORD="your_local_password"
.\mvnw.cmd spring-boot:run
```

On first startup against an empty `skills` table, `DevConnectApplication` seeds default skills (`Java`, `Spring Boot`, `PostgreSQL`, `React`, `TypeScript`, `Docker`, `Python`, `Node.js`).

---

## 3. DTO Contracts & Update Semantics

### Server-Controlled & Bounded Fields
- Generated IDs (`developerId`, `projectId`), `createdAt`, and `updatedAt` are server-managed and excluded from all request DTOs.
- Related entities are passed via IDs (`ownerId`, `skillIds`, `techStackSkillIds`, `members[].developerId`) and returned as flattened skill names (`List<String>`) or bounded summary DTOs (`ProjectOwnerDTO`, `ProjectMemberResponseDTO`).
- List/search endpoints return summary DTOs (`DeveloperSummaryDTO`, `ProjectSummaryDTO`); single-resource endpoints return full detail DTOs (`DeveloperResponseDTO`, `ProjectResponseDTO`).

### `PUT` (Full Update) vs `PATCH` (Partial Update)
- **`PUT /api/v1/developers/{id}` (`UpdateDeveloperRequestDTO`)** and **`PUT /api/v1/projects/{id}` (`UpdateProjectRequestDTO`)**:
  - Full replacement of mutable fields.
  - Required fields must be supplied; optional fields (`githubUrl`, `linkedInUrl`, `skillIds`, `techStackSkillIds`, `members`) replace existing values (if `null` or omitted, optional URLs are cleared to `null`, skill lists are cleared, and project `members` reset to the owner).
- **`PATCH /api/v1/developers/{id}` (`PatchDeveloperRequestDTO`)** and **`PATCH /api/v1/projects/{id}` (`PatchProjectRequestDTO`)**:
  - Partial update: omitted fields stay unchanged.
  - **Explicit `null` handling**: Standard Java DTO fields deserialize both omitted JSON properties and explicit JSON `null` values to `null`; any `null` field on a PATCH DTO is treated as "leave existing value unchanged". To clear optional fields (`githubUrl`, `linkedInUrl`, skills/tech stack, or extra members), use `PUT`.

---

## 4. API Endpoints

### Health & Skills
| Method | Path | Description | Status Codes |
|---|---|---|---|
| `GET` | `/health` | Plain-text health check | `200` |
| `GET` | `/api/v1/status` | Application status metadata | `200` |
| `GET` | `/api/v1/skills` | List available skills | `200` |
| `POST` | `/api/v1/skills` | Create a skill (`name`, `category`) | `201`, `400`, `409` |

### Developer Module (`/api/v1/developers`)
| Method | Path | Request DTO | Response DTO | Status Codes |
|---|---|---|---|---|
| `GET` | `/api/v1/developers` | — | `List<DeveloperSummaryDTO>` | `200` |
| `GET` | `/api/v1/developers/{id}` | — | `DeveloperResponseDTO` | `200`, `404` |
| `GET` | `/api/v1/developers/search?skill=...&name=...&count=10` | Query params | `List<DeveloperSummaryDTO>` | `200`, `400` |
| `POST` | `/api/v1/developers` | `CreateDeveloperRequestDTO` | `DeveloperResponseDTO` | `201`, `400`, `404`, `409` |
| `PUT` | `/api/v1/developers/{id}` | `UpdateDeveloperRequestDTO` | `DeveloperResponseDTO` | `200`, `400`, `404`, `409` |
| `PATCH` | `/api/v1/developers/{id}` | `PatchDeveloperRequestDTO` | `DeveloperResponseDTO` | `200`, `400`, `404`, `409` |

#### Developer Field Descriptions
- **Request (`Create` / `Update` / `Patch`)**: `name` (2–100 chars), `email` (unique email), `phoneNumber` (unique E.164 format e.g. `+919876543210`), `bio` (max 2000 chars), `githubUrl` (optional URL), `linkedInUrl` (optional URL), `yearsOfExperience` (0–60), `skillIds` (optional `List<Long>`).
- **`DeveloperSummaryDTO`**: `id`, `name`, `email`, `yearsOfExperience`, `skills` (`List<String>`), `activeProjectCount`.
- **`DeveloperResponseDTO`**: all summary fields plus `bio`, `githubUrl`, `linkedinUrl`, `createdAt`, `updatedAt` (`phoneNumber` is kept private and excluded from responses).

### Project Module (`/api/v1/projects`)
| Method | Path | Request DTO | Response DTO | Status Codes |
|---|---|---|---|---|
| `GET` | `/api/v1/projects` | — | `List<ProjectSummaryDTO>` | `200` |
| `GET` | `/api/v1/projects/{id}` | — | `ProjectResponseDTO` | `200`, `404` |
| `GET` | `/api/v1/projects/search?skill=...` | Query param | `List<ProjectSummaryDTO>` | `200`, `400` |
| `GET` | `/api/v1/projects/developers/{id}` | Path var | `List<ProjectSummaryDTO>` | `200`, `404` |
| `POST` | `/api/v1/projects` | `CreateProjectRequestDTO` | `ProjectResponseDTO` | `201`, `400`, `404`, `409` |
| `PUT` | `/api/v1/projects/{id}` | `UpdateProjectRequestDTO` | `ProjectResponseDTO` | `200`, `400`, `404`, `409` |
| `PATCH` | `/api/v1/projects/{id}` | `PatchProjectRequestDTO` | `ProjectResponseDTO` | `200`, `400`, `404`, `409` |

#### Project Field Descriptions
- **Request (`Create` / `Update` / `Patch`)**: `projectTitle` (2–150 chars, unique per owner), `description` (max 2000 chars), `ownerId` (`Long`), `githubUrl` (optional URL), `techStackSkillIds` (optional `List<Long>`), `members` (optional `List<{ developerId, role }>` where `role` is `OWNER | ADMIN | MENTOR | CONTRIBUTOR`, defaulting to `CONTRIBUTOR`).
- **`ProjectSummaryDTO`**: `id`, `projectTitle`, `description`, `githubUrl`, `ownerId`, `ownerName`, `techStack` (`List<String>`), `memberCount`, `createdAt`.
- **`ProjectResponseDTO`**: `id`, `projectTitle`, `description`, `githubUrl`, `owner` (`ProjectOwnerDTO`: `id`, `name`, `email`), `techStack` (`List<String>`), `members` (`List<ProjectMemberResponseDTO>`: `developerId`, `developerName`, `role`, `joinedAt`), `createdAt`.

---

## 5. Verification Checklist & Status

### Completed Checks
- **Build & Compilation**: Verified `mvn test-compile` (35 main source files + 1 test file) passes cleanly on JDK 17.
- **Entity & Query Fixes**: Fixed `@ManyToOne` mappings on `ProjectMember`, NPE-safe collection handling in `Developer` and `Project`, and JPQL queries (`LOWER(s.name)` and `DISTINCT` collection joins) in `DeveloperRepository` and `ProjectRepository`.
- **Postman Collection**: Included [DevConnect-Lab01.postman_collection.json](./DevConnect-Lab01.postman_collection.json) covering all Developer, Project, and Skill endpoints, matching/nonmatching skill search, projects-by-developer lookup, unknown ID (`404`), and duplicate/conflict (`409`) checks.

### Pending Local Verification (Requires Local PostgreSQL Password)
- Configure local PostgreSQL database `devconnecta` and user `devconnect_a`, set `DB_PASSWORD`, start the app with `.\mvnw.cmd spring-boot:run`, and execute the Postman collection (including restarting the app to verify persistence).
