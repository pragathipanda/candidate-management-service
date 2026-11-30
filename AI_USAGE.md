# AI-Assisted Development

I used GitHub Copilot in VS Code to help develop this assignment. I used AI for
both **coding** and **documentation**.

## How I used AI

- **Coding:** I used AI to help scaffold the Spring Boot application and draft
  the controller, service, repository, DTOs, validation, candidate search
  filters, and integration tests.
- **Documentation:** I used AI to help write and refine the README run/API
  instructions, the technical design and scalability document, and this
  reflection on AI-assisted development.
- **Review and refinement:** I compared the generated implementation with the
  assignment requirements and adjusted it to use the required candidate
  profile fields, UUID identifiers, API routes, and status values.

## Changes and decisions

The initial scaffold was simpler than the final assignment solution. I extended
it with candidate title, experience, location, skills, and notes; changed IDs
to UUIDs; added combined search filters; and standardized the API under
`/api/v1/candidates`.

I also made skills filtering require **all** requested skills, rather than
returning a candidate who has only one of them. Email and skills are normalized
before saving, and DTOs keep the HTTP API separate from the persistence entity.

I kept the implementation as a small Spring Boot service with H2 rather than
adding infrastructure such as Redis, Kafka, or a separate search engine. Those
may be options if usage grows, but they would add setup and operational
complexity beyond the current assignment.

## Validation

I ran the Maven integration tests. They cover candidate create/read/update/
delete, duplicate emails, invalid input, UUID errors, combined filters,
multi-skill matching, invalid experience ranges, and the OpenAPI document. The
latest test run passed all **5 tests**. I also packaged and started the
application and confirmed the candidate-list endpoint returned HTTP 200.

The integration tests use an in-memory database. They do not prove that records
survive an application restart; the README describes how to verify that behavior
manually with the file-backed local database.

AI-generated code and documentation were reviewed and adjusted during
implementation. I should be able to explain the design decisions and trade-offs
in my own words during evaluation.
