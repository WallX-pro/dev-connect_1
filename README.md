# DevConnect API: Lab 01 (Group A)

## Setup
Needs Java 17+ and PostgreSQL. Create the database once (in `psql` as a superuser):

```sql
CREATE USER devconnect_a WITH PASSWORD 'choose-a-password';
CREATE DATABASE devconnecta OWNER devconnect_a;
```

The password is read from an environment variable, so it is never committed.

```bash
export DB_PASSWORD='choose-a-password'      # PowerShell: $env:DB_PASSWORD='choose-a-password'
./mvnw spring-boot:run                      # Windows: mvnw.cmd spring-boot:run
```

Tables are created by `spring.jpa.hibernate.ddl-auto=update`. The app runs on port 8080.

## Endpoints

| Method | Path | Success | Errors |
|---|---|---|---|
| POST | /api/v1/developers | 201 | 400, 409 (email or phone taken) |
| GET | /api/v1/developers?page=0&size=20&sortBy=name&order=asc | 200 | 400 |
| GET | /api/v1/developers/{id} | 200 | 404 |
| PUT | /api/v1/developers/{id} | 200 | 400, 404, 409 |
| PATCH | /api/v1/developers/{id} | 200 | 400, 404, 409 |
| GET | /api/v1/developers/search?skill=java | 200 (`[]` if none) | 400 |
| POST | /api/v1/projects | 201 | 400, 404 (unknown owner), 409 |
| GET | /api/v1/projects | 200 | |
| GET | /api/v1/projects/{id} | 200 | 404 |
| PUT | /api/v1/projects/{id} | 200 | 400, 404, 409 |
| PATCH | /api/v1/projects/{id} | 200 | 400, 404, 409 |
| GET | /api/v1/projects/search?skill=java | 200 (`[]` if none) | 400 |
| GET | /api/v1/projects/developers/{id} | 200 (`[]` if none) | 404 (unknown developer) |

## Request fields

**Developer (POST and PUT)**

| Field | Rules |
|---|---|
| name | required, 2-100 characters |
| email | required, valid, unique |
| phoneNumber | required, E.164 such as `+919876543210`, unique |
| bio | required, up to 2000 characters |
| yearsOfExperience | required, 0-60 |
| githubUrl, linkedInUrl | optional URL |
| skills | optional list of names |

**Project**

| Field | Rules |
|---|---|
| ownerId | required on POST only; the owner cannot be changed later |
| projectTitle | required, up to 150 characters, unique per owner (ignoring case) |
| description | required, up to 255 characters |
| githubUrl | optional URL |
| techStack | optional list of skill names |

**PUT** replaces every editable field; an omitted optional field is cleared.

**PATCH** changes only the fields sent. Explicit `null` clears `githubUrl` and `linkedInUrl`;
`null` or `[]` removes all `skills` / `techStack`; `null` on a required field returns 400.

## Response fields

**Developer:** id, name, email, bio, yearsOfExperience, githubUrl, linkedInUrl, skills (names),
activeProjectCount (projects owned), createdAt, updatedAt. The list endpoint wraps these in
content, totalElements, totalPages, page, size, first, last, empty.

**Project:** id, projectTitle, description, githubUrl, techStack (names), owner {id, name}, createdAt.

## Design choices
- Skills are sent by name. An existing skill is reused (ignoring case); a new one gets category `General`.
- "Projects by developer" returns projects the developer owns or is a member of, without duplicates.
- The starter had no project duplicate rule; one title per owner was added.

## Changes to starter code
- `ProjectMember`: `@ManyToMany` changed to `@ManyToOne`.
- Skill search query now compares `s.name`, not the `Skill` object.
- `activeProjectCount` no longer fails for a newly created developer.
- Unused and incorrect native query removed from `DeveloperRepository`.
- Exception handler now returns 400/404/409 where it returned 500, and lists validation errors.
- Response field `linkedinUrl` renamed to `linkedInUrl` to match the request.
- Database password moved to `DB_PASSWORD`.

## Checks performed
- [x] Java sources compile against minimal stand-ins for the library classes.
- [ ] Maven build with the real dependencies
- [ ] Application startup and database connection
- [ ] Postman collection (`DevConnect.postman_collection.json`)
- [ ] Data still present after a restart
