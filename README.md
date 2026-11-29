# Candidate Management Service

A REST API built with Java 21 and Spring Boot 3.4 for managing, searching, and
filtering recruiting candidates. Candidate records are persisted to a local
file-backed H2 database by default.

## Requirements

- Java 21 or newer
- Maven 3.9 or newer

## Run locally

```shell
mvn test
mvn spring-boot:run
```

The API is available at `http://localhost:8080`. H2 database files are written
under `./data/` and persist between application restarts. The H2 console is
available at `http://localhost:8080/h2-console` with JDBC URL
`jdbc:h2:file:./data/candidates_db`, username `sa`, and an empty password.
Do not expose the H2 console or its default credentials in a production
environment.

Interactive API documentation is available at
`http://localhost:8080/swagger-ui/index.html`. The OpenAPI document is at
`http://localhost:8080/v3/api-docs`.

### Verify persistence across restarts

1. Start the application and create a candidate through Swagger UI or the API.
2. Save the returned candidate `id`.
3. Stop the application with **Ctrl+C**, then start it again.
4. Request `GET http://localhost:8080/api/v1/candidates/{id}` using the saved ID.

The candidate should still be returned because the default database is stored
under `./data/`. The integration tests use an isolated in-memory database; this
manual check verifies the file-backed local configuration.

## Candidate API

All endpoints are under `/api/v1/candidates`.

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/api/v1/candidates` | Create a candidate |
| `GET` | `/api/v1/candidates/{id}` | Retrieve a candidate by UUID |
| `GET` | `/api/v1/candidates` | Search and filter candidates |
| `PUT` | `/api/v1/candidates/{id}` | Replace a candidate's editable fields |
| `DELETE` | `/api/v1/candidates/{id}` | Delete a candidate |

Example create request:

```json
{
  "firstName": "Aarav",
  "lastName": "Patel",
  "email": "aarav.patel@example.com",
  "phone": "+91-9876543210",
  "currentTitle": "Backend Engineer",
  "yearsOfExperience": 5,
  "location": "Bengaluru",
  "status": "SCREENING",
  "skills": ["Java", "Spring Boot", "AWS"],
  "notes": "Available with 30 days notice"
}
```

Names, email, current title, location, and years of experience are required.
Email is stored in lowercase and must be unique case-insensitively. Skills are
trimmed, lowercased, and stored as a set. Status defaults to `NEW`; supported
values are `NEW`, `SCREENING`, `INTERVIEWING`, `OFFERED`, `HIRED`, and `REJECTED`.
Phone and notes are optional.

### Search and filters

Filters can be combined with pagination and sorting:

```shell
curl "http://localhost:8080/api/v1/candidates?q=Engineer&location=Bengaluru&minExperience=3&skills=Java,Docker&page=0&size=10&sort=yearsOfExperience,desc"
```

Supported query parameters:

- `q`: case-insensitive partial match against first name, last name, email,
  current title, or any skill.
- `status`: exact pipeline status.
- `location`: case-insensitive partial match.
- `minExperience` / `maxExperience`: inclusive years-of-experience bounds.
- `skills`: candidates must have **all** supplied skills (AND semantics).
- `page`, `size`, `sort`: Spring Data pagination controls; defaults to page `0`,
  size `20`, ordered by `createdAt` descending.

The response is a Spring Data `Page` containing `content`, `totalElements`,
`totalPages`, and pagination metadata.

Creation returns `201 Created` with a `Location` header. Missing candidates
return `404`, invalid requests return `400`, and duplicate emails return `409`.
Error responses include timestamp, status, message, request path, and field-level
validation errors.

## Configuration and production notes

Local database settings are in `src/main/resources/application.yml`. This
zero-configuration H2 setup is intended for development and assignment review.
For production, use a managed database, credentials from a secret store, schema
migrations, authentication and authorization, and disable the H2 console.
See [DESIGN.md](./DESIGN.md) for the architecture and evolution plan.
