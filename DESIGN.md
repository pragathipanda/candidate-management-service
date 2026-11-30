# Technical Design

## Scope and requirements

This is a Java 21 / Spring Boot 3.4 REST API for managing candidate profiles.
It implements create, retrieve, update, delete, keyword search, and combined
filters; validates input; persists records locally; returns structured errors;
and includes integration tests. Swagger UI is available at
`/swagger-ui/index.html`, with the OpenAPI document at `/v3/api-docs`.

There is no browser-based recruiter interface or authentication in this
assignment implementation. The API and local database are intended for
demonstration, not direct production use with real candidate data.

## Architecture

The code uses a small layered structure:

- **Controller** (`CandidateController`) maps HTTP routes and delegates to the
  service. Request and response DTOs keep the HTTP contract separate from the
  JPA entity.
- **Service** (`CandidateService`) applies normalization, duplicate-email
  checks, experience-range validation, and CRUD operations.
- **Repository and specification** (`CandidateRepository`,
  `CandidateSpecification`) use Spring Data JPA and dynamically compose
  optional search predicates.
- **Domain** (`Candidate`, `CandidateStatus`) models profile data, status,
  timestamps, optimistic versioning, and skills.
- **Exception handler** maps validation, malformed request, duplicate, missing
  resource, database-constraint, and unexpected errors to a consistent JSON
  response. Unexpected errors are logged.

Candidate IDs are UUIDs. The request boundary validates required names, email,
title, location, and experience; it also bounds field lengths, checks phone
format, and restricts experience to 0–60 years. Emails are trimmed and
lowercased by the service before duplicate checks and persistence. A database
unique constraint is a final guard against duplicate stored email values.
Skills are trimmed, lowercased, and stored as a set in the `candidate_skills`
collection table. The entity's `@Version` field enables optimistic-lock checks
when records are updated concurrently.

## API and search

All candidate routes use `/api/v1/candidates`:

| Method | Route | Behavior |
| --- | --- | --- |
| `POST` | `/api/v1/candidates` | Create; responds `201` and a `Location` header |
| `GET` | `/api/v1/candidates/{id}` | Retrieve by UUID |
| `GET` | `/api/v1/candidates` | Search/filter with pagination |
| `PUT` | `/api/v1/candidates/{id}` | Replace editable candidate fields |
| `DELETE` | `/api/v1/candidates/{id}` | Delete; responds `204` |

The list endpoint supports `q`, `status`, `location`, `minExperience`,
`maxExperience`, `skills`, and Spring Data `page`, `size`, and `sort`
parameters. Keyword and location matching are case-insensitive partial matches.
Keyword search covers first name, last name, email, current title, and skills.
All requested skills must match (AND semantics). The JPA specification marks
collection joins distinct so joined skill rows do not inflate result counts.
The default page size is 20, ordered by `createdAt` descending.

The endpoint currently serializes Spring Data's `Page` response directly. Its
JSON includes content and page metadata, but consumers should not treat the
framework's exact serialization shape as a long-term versioned contract.

## Persistence and local operation

The default datasource is file-backed H2 at `./data/candidates_db`; records
therefore survive normal application restarts. The H2 console is enabled for
local exploration. Hibernate uses `ddl-auto: update` to simplify local setup.
Integration tests override the datasource with an isolated in-memory H2
database, so those tests do not themselves prove restart persistence. The
README documents a manual create–restart–retrieve check.

For production, do not use this default setup with personal data: replace H2
with a managed database, use credentials from a secret store, apply reviewed
schema migrations, and disable the H2 console.

## Tests and verification

`CandidateIntegrationTest` exercises the HTTP API against Spring's test
application and in-memory H2. It covers the candidate lifecycle, duplicate
emails regardless of case, input validation, malformed and unknown UUIDs,
combined search filters, skill AND semantics, inverted experience ranges, and
OpenAPI document availability. Run it with `mvn test`.

## Growth and production evolution

The current service is a synchronous, single-process application. For a
substantially larger dataset or user base, evolve it based on measured
bottlenecks:

1. **Managed relational database and migrations:** move to PostgreSQL, adopt
   Flyway or Liquibase, externalize secrets, and inspect query plans before
   adding or changing indexes. Candidate status, location, experience, and
   email already have basic entity-level index/constraint definitions; indexes
   should be validated against real workload.
2. **Search:** leading-wildcard `LIKE` searches and joins over skills may become
   costly. First consider PostgreSQL trigram/full-text indexes. If requirements
   need fuzzy matching, ranking, or facets, introduce a dedicated search
   service and keep its index synchronized reliably with database writes.
3. **Pagination:** offset pagination is straightforward for current use. For
   deep pages or rapidly changing result sets, consider cursor/keyset
   pagination with stable ordering and an explicit response DTO.
4. **Availability and operations:** run stateless instances behind a load
   balancer; size connection pools from measurements; add health/readiness
   checks, metrics, tracing, and operational dashboards. Add normal-operation
   audit logging where required without logging sensitive candidate details.
5. **Security and privacy:** add authentication, role-based authorization,
   tenant isolation where the product requires it, rate limiting, and an audit
   trail. Define retention and deletion policies for personal data.
6. **Caching and asynchronous work:** introduce caching, read replicas, or
   asynchronous indexing only after measurements show a need and after
   invalidation/consistency behavior is designed.

These are future options, not features currently implemented or load-tested.
