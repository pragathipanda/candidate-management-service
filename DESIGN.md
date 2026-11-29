# Technical Design and Architecture

## Architecture

The application separates HTTP transport, business operations, persistence, and
the candidate domain:

- **Controller:** exposes the versioned REST API and delegates operations.
- **DTOs:** define the public request and response shapes and validate incoming
  data without exposing the JPA entity.
- **Service:** normalizes candidate input, enforces email uniqueness, validates
  experience ranges, and coordinates persistence.
- **Repository and specification:** use Spring Data JPA and dynamically compose
  filters while preserving pagination totals for collection joins.
- **Domain:** models a candidate, pipeline status, timestamps, optimistic
  locking, and the candidate-to-skills collection.

Candidate IDs are UUIDs. Emails are normalized to lowercase before checking and
persisting, with a unique database constraint as the final integrity guarantee.
Skills are normalized to lowercase and stored in a separate collection table.
The entity's `@Version` field detects conflicting concurrent updates.

## Search behavior

`GET /api/v1/candidates` accepts optional keyword, status, location, experience,
and skills filters. Keyword search covers first name, last name, email, current
title, and skills. Requested skills use AND semantics: each supplied skill must
be present. The JPA specification marks joined queries distinct so matching
multiple skills does not inflate result counts. Spring Data supplies pagination
and sorting.

## Persistence

The default configuration stores H2 data in `./data/candidates_db`, which is
suitable for local review and survives application restarts. Hibernate updates
the local schema for convenience. This setup is not intended as production
storage.

## Scaling and production evolution

1. **Durable managed database:** migrate to PostgreSQL, use Flyway or Liquibase
   for reviewed schema changes, and externalize connection credentials. Evaluate
   indexes against real query plans.
2. **Search at scale:** SQL partial-match predicates will become expensive for
   large datasets. Consider PostgreSQL trigram/full-text indexes or a dedicated
   search service for fuzzy matching, relevance ranking, and faceting.
3. **Pagination and query costs:** offset pagination is simple for the current
   service. For very deep pages, adopt cursor/keyset pagination using a stable
   sort key and identifier.
4. **Availability and operations:** run stateless service instances behind a
   load balancer, tune connection pools from observed workload, and add health
   checks, metrics, tracing, and structured logs.
5. **Security and privacy:** add authentication, role-based authorization,
   tenant isolation where required, rate limiting, and audit trails. Disable the
   H2 console and replace default credentials before any non-local deployment.

These are recommended evolution steps, not enabled features in the local
development configuration.
