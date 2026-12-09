# DataBridge — Master Implementation Plan

**Document ID:** DB-PLAN-001  
**Revision:** 0.1 | 9 December 2026 | Draft for architecture review  
**Status:** Planning baseline; no implementation or compatibility certification completed.

## 1. Product vision and scope
DataBridge is an embeddable Java library and project generator for specification-driven CRUD APIs and incremental legacy modernization. Teams describe approved database resources and relationships in YAML, generate an independent Spring Boot repository, and deploy it using their own delivery pipeline. Generic operations execute through a shared runtime rather than duplicated generated controllers, entities and repositories. Custom domain logic remains team-owned.

Success means a team can take an existing Oracle schema, review a generated specification, expose approved APIs, retrieve nested relationships, perform transactional writes, generate OpenAPI, and upgrade the library without recreating its repository. Measure onboarding effort, handwritten code, API correctness and performance against a conventional implementation during the pilot; no productivity claims are established yet.

### V1 scope
- Versioned YAML, JSON Schema, parser, semantic validation, compiler and metadata discovery.
- Generic create, read, list/search, PATCH, PUT and explicitly enabled delete; composite keys, sequence/identity keys, defaults and validation.
- All four standard cardinalities, self-reference, composite joins, logical joins, optional links, multiple links to the same table, junction attributes and bounded multi-level traversal.
- Filtering, sorting, projection, pagination, named queries, joins and basic aggregations; reviewed parameterized SQL as an escape hatch.
- Transactional parent-child writes, explicit nested updates, custom Java hooks, standard errors and OpenAPI.
- Oracle-first JDBC implementation; PostgreSQL and optional jOOQ subject to adapter testing and licensing.
- Project initializer, Maven tooling, safe regeneration, Docker/Helm templates, examples and versioned documentation for Confluence/RAG.

### Explicitly deferred
Dedicated authentication/authorization engine, multi-tenancy, staging engine, stored procedure framework, event publishing, distributed transactions, workflow language, cross-database federation, polymorphic relationships, automatic three-way template merging and full developer portal UI. Recursive hierarchy queries beyond bounded self-reference are future work. Production deployment requires consuming-team access controls and approval; V1 is not an unauthenticated public API platform.

## 2. Developer experience
1. Inspect an existing database using read-only metadata access; select tables/views explicitly.
2. Generate a draft YAML specification and metadata snapshot. Review field exposure, keys, relationships, write eligibility and API names.
3. Validate offline against JSON Schema and the snapshot; validate against the actual database in an integration environment.
4. Preview API contract and generated files; generate an independent Maven Spring Boot repository.
5. Add custom Java only where needed; run tests and deploy through the team's pipeline.
6. Upgrade runtime dependencies normally; migrate specifications or templates only when necessary.

Proposed commands (not implemented):
```bash
databridge inspect --schema PAYMENT
databridge generate spec
databridge validate
databridge plan
databridge generate project
databridge diff --database
databridge upgrade --target 1.1.0 --dry-run
```
Existing services may instead add the starter and specifications without generating a new repository. The initializer is design-time tooling, not a central runtime dependency.

## 3. Architecture and module boundaries
Design-time: database metadata → draft specification → validation/compiler → OpenAPI and project generator → independent repository.
Runtime: REST/Java facade → resource registry → validation → logical query/mutation plan → persistence SPI → JDBC/jOOQ → database → response assembly.

Use a Maven monorepo and hexagonal boundaries. Core depends on contracts, not Spring MVC, JDBC or jOOQ. Adapters implement ports; Spring auto-configuration wires components. Keep modules coarse initially and extract only when justified.

```text
databridge/
  pom.xml, mvnw, README.md
  databridge-bom/
  databridge-spec/
  databridge-core/       # API, domain, application, SPI
  databridge-jdbc/
  databridge-jooq/       # optional
  databridge-web/
  databridge-spring-boot-starter/
  databridge-generator/
  databridge-cli/
  databridge-testkit/
  examples/
  docs/
  knowledge-base/
```
Publish versioned Maven artifacts and BOM to the enterprise artifact repository. Keep jOOQ dependencies optional and isolate design-time tools from runtime. Java 21 baseline, Spring Boot 4, Maven Wrapper, JUnit, ArchUnit, Testcontainers where permitted, API compatibility checks and CI are proposed defaults. Validate enterprise dependency and build-environment constraints.

Patterns: Strategy for persistence/fetching, Adapter for database/web integration, Registry for resources, Specification/Composite for filters, Builder for plans, Command for mutations, lifecycle pipeline for validation, Facade for Java consumers and dependency inversion for extension ports. Avoid unnecessary abstract factories or modules.

## 4. Data API Specification (DAS)
DAS is a proposed internal specification, not an industry standard. OpenAPI remains the external REST contract. Use a single simple root YAML initially; normalize shorthand into typed immutable definitions. Allow splitting files later without changing semantics. Explicit API fields and operations are required before exposure; introspection supplies draft mappings, not automatic publication.

Illustrative syntax (not a frozen or executable contract):
```yaml
apiVersion: databridge.io/v1alpha1
service:
  name: merchant-service
  groupId: com.enterprise
  basePath: /api/v1
database:
  dialect: ORACLE
  provider: JDBC
  schema: PAYMENT
resources:
  merchants:
    table: MERCHANT
    primaryKey: MERCHANT_ID
    operations: [CREATE, READ, UPDATE, SEARCH]
    fields:
      id: MERCHANT_ID
      name: MERCHANT_NAME
    relationships:
      settlements:
        type: ONE_TO_MANY
        target: settlements
        sourceKey: MERCHANT_ID
        targetKey: MERCHANT_ID
  settlements:
    table: SETTLEMENT
    primaryKey: SETTLEMENT_ID
    operations: [READ, SEARCH]
    fields:
      id: SETTLEMENT_ID
      merchantId: MERCHANT_ID
      amount: AMOUNT
```
The advanced form must support explicit writable/filterable/sortable fields, key generation, ordered composite key columns, validation overrides, named queries and mutation options. Freeze exact grammar after three representative schemas are modeled. Keep credentials outside YAML in application/environment configuration.

Compiler stages: safe YAML parsing (reject duplicate keys and unsafe tags), JSON Schema validation, normalization, reference resolution, semantic validation, capability checks and immutable metadata generation. Build-time compilation uses a versioned metadata snapshot; runtime verifies compatibility and loads compiled definitions. No production database connection required for reproducible builds. Fail on unknown properties, invalid relationships, duplicate routes and unsupported capabilities. Generate stable diagnostic codes with file/property paths.

## 5. Relationship engine
Represent relationships as directed graph edges between API resources, with cardinality, ordered source/target column pairs, optionality and optional junction mapping. Separate relationship traversal from write permissions. Infer candidates from FK and unique constraints; require explicit review for logical relationships or uncertain cardinality.

| Relationship | Default fetch | Required correctness |
|---|---|---|
| One-to-one | JOIN | Unique join key; detect invalid cardinality |
| Many-to-one | JOIN | Optional links preserve parent |
| One-to-many | BATCH | Group children by complete parent key |
| Many-to-many | BATCH via junction | Preserve junction attributes and association identity |
| Self-reference | Bounded traversal | Detect cycles and enforce depth |
| Composite keys | JOIN/BATCH | Match every ordered key component |

Use LEFT JOIN for optional to-one expansion; filter semantics must be explicit. Paginate root resources before collection expansion, use deterministic ordering with key tie-breakers, batch child IDs within dialect limits, and avoid N+1 and Cartesian multiplication. Bound depth, collection size, total rows and query duration; never silently truncate. For missing to-one return null; missing to-many return empty array. Decide junction response shape and nested collection pagination in the specification POC.

Example request: `GET /api/v1/merchants/1001?include=settlements.transactions` (requires a configured transactions relationship). Test duplicate rows, null foreign keys, multiple collection branches, composite keys, cyclic paths and large fan-out.

## 6. CRUD, queries and legacy writes
Default legacy resources to read-only until the owner explicitly approves write operations and fields. Use parameterized INSERT/UPDATE/DELETE, not staging by default. Preserve existing defaults, triggers, generated columns and constraints. Discover mandatory columns; require an explicit source for values not supplied by clients. Validate existing sequence names and key retrieval. Never change legacy DDL automatically.

PATCH modifies only present fields and distinguishes absent from explicit null. PUT replaces the writable representation according to the documented contract. DELETE and cascading writes are disabled by default. Read-only views and tables without a reliable unique identifier cannot expose unsafe mutations. Use explicit nested mutation mappings, parent-first insert ordering, generated-key propagation and rollback on any failure within one local transaction. Association removal must not imply deleting the target record. Reject unsupported cycles and ambiguous nested updates.

Concurrent legacy writers require review. Optimistic version checks are effective only if all writers participate or the database enforces them; otherwise do not promise lost-update protection. Define conflict handling and test shared-write scenarios. POST retry/idempotency policy must be documented; generic durable idempotency may be deferred if pilot does not need it.

Query pipeline: normalize request → resolve resource → validate approved fields/operators → logical plan → dialect-specific execution → assemble result. Support typed EQ/NE/range/IN/null operators, AND/OR groups, stable sort, projection, bounded pagination and named queries. Registered SQL is developer-reviewed, parameterized and not supplied by API callers. Use a custom Java handler for business rules not safely expressible in YAML. No arbitrary SQL or identifiers from requests.

REST defaults: POST 201 for committed creation; GET 200; PATCH/PUT 200 or documented 204; DELETE 204; validation 400; missing resource 404; conflicts 409. Use consistent problem details and stable error codes; do not expose SQL or sensitive values. Generate OpenAPI from compiled metadata and check route/schema compatibility in CI. Existing contract-first migration needs explicit mapping and contract tests; do not silently overwrite consumer-owned OpenAPI.

## 7. Persistence and non-functional requirements
Persistence SPI accepts typed QueryPlan and MutationPlan, returns typed results and declares supported capabilities. JDBC is the initial reference adapter; jOOQ is optional and must pass the same contract tests. Oracle jOOQ licensing and supported versions require confirmation before distribution. PostgreSQL is secondary; do not claim parity until certified.

Oracle POC covers NUMBER precision, VARCHAR2, DATE/TIMESTAMP, LOB/RAW, null handling, sequences, identity, composite keys, schema-qualified identifiers, views, synonyms if needed, bind limits and pagination. Use Spring-managed local transactions and shared connection semantics. Avoid database-specific logic in core.

Mandatory safeguards even without a security engine: approved identifier mapping, bind parameters, least-privilege credentials, input validation, bounded query complexity, timeouts, connection pooling, redacted errors/logs, health checks and basic Micrometer metrics. Establish latency, throughput, memory and query-count baselines with representative data before committing numerical SLAs.

## 8. Generation and future upgrades
Generate the project skeleton once: Maven POM, main application, specifications, custom extension packages, tests, application configuration, OpenAPI, Dockerfile, Helm and README. Runtime CRUD code remains in the library. Package compiled metadata in the application JAR.

Track framework, specification and template versions separately. Compatible runtime updates use Maven dependency/BOM changes. Specification migrations are explicit, validated and reviewable. Template upgrades use a manifest with relative paths, ownership, original template version and content hashes.

| Ownership | Upgrade rule |
|---|---|
| Developer Java/tests/specifications | Never overwrite automatically |
| Generated metadata and generated OpenAPI | Deterministic regeneration |
| Shared POM/Docker/Helm/CI files | Update unchanged files; report modified files |
| Consumer-owned contracts/config | Preserve; require explicit review |

V1 supports dry-run, conflict report, checksum detection, safe paths and deterministic output. Refuse destructive overwrites; require a clean Git worktree or explicit reviewed workflow. Stage changes before applying and verify resulting build. Repeated generation with identical inputs should produce no diff. Automatic three-way merge is deferred. Use Git for rollback; do not claim rollback of database mutations through project regeneration.

## 9. Implementation milestones and acceptance gates
All milestones are planned, not started. Dates and staffing are intentionally unset until capacity and pilot scope are known.

| Milestone | Implementation | Exit criteria |
|---|---|---|
| M0 / 0.1 | Vision, ADRs, three schema examples, grammar POC | Review scope and sample YAML; confirm Oracle versions/licensing |
| M1 / 0.2 | Monorepo, spec model/schema/parser/compiler, metadata | Valid/invalid fixtures; deterministic compilation; no core framework coupling |
| M2 / 0.3 | Oracle JDBC CRUD, keys, validation, REST baseline | Real Oracle integration tests; rollback; explicit field/operation exposure |
| M3 / 0.4 | Query and relationship engine | All standard cardinalities; composite keys; root pagination; bounded query counts |
| M4 / 0.5 | Nested mutations, extensions, named queries | Parent-child rollback; concurrency tests; custom hook contract |
| M5 / 0.6 | OpenAPI, CLI, initializer, Maven tooling | Generate independent project; build and run from clean checkout |
| M6 / 0.7 | Safe upgrades, PostgreSQL, optional jOOQ | No overwrite tests; adapter compatibility matrix; licensing gate |
| M7 / 0.9 | Legacy pilot, performance, Confluence/RAG | Owner-approved writes; contract regression; docs and RAG evaluation |
| M8 / 1.0 | Stable release | Compatibility review, release notes, onboarding and operational sign-off |

Dependencies: M0 precedes grammar freeze; M1 enables CRUD; M2 enables relationship integration; M3 precedes nested writes; generator consumes stable compiler outputs. Documentation and tests are continuous. Optional adapter work may be deferred without blocking the Oracle pilot.

## 10. Testing and release strategy
Unit tests for normalization, validation, plans, mapping and dialect rendering. Integration tests on real supported databases for CRUD, relationships, defaults, triggers, composite keys, transactions and concurrency. Adapter TCK verifies common semantics. Contract tests compare generated OpenAPI and actual responses. Test malformed YAML, injection attempts, unapproved fields, excessive depth, timeout and pagination boundaries. Generator tests cover idempotency, modified files, path traversal, partial failures and version migration. Use synthetic data only in public examples and documentation.

Pilot three scenarios: simple 3–5 table CRUD; 10–15 table relational service; complex legacy schema with composite keys, existing SQL and transactional writes. Choose non-critical, owner-approved data first. Compare against existing API behavior and measure SQL count, latency, memory, onboarding effort and manual code. Release with SemVer, BOM, compatibility matrix, migration guide, changelog and artifact provenance.

## 11. Documentation, Confluence and RAG
Git Markdown is the canonical documentation. Publish versioned, searchable Confluence pages from CI after validation; avoid screenshot-only or attachment-only knowledge. Separate draft designs from verified usage. Do not index drafts as supported instructions. Preserve historical versions and stable document IDs. Publish with approved enterprise credentials and access controls; actual publishing/indexing integration is not yet known.

| Document family | Contents |
|---|---|
| DB-START | Quickstart, prerequisites, first generated service |
| DB-SPEC | YAML grammar, property types/defaults, JSON Schema, examples |
| DB-CRUD | CRUD, keys, sequence/identity, field mapping, PATCH/PUT |
| DB-REL | One page per relationship type, joins, junctions, composite keys, performance |
| DB-QUERY | Filters, sorting, pagination, named queries, SQL escape hatch |
| DB-TXN | Legacy writes, nested mutations, rollback, concurrency |
| DB-GEN | CLI, Maven, generated structure, file ownership |
| DB-UPG | Runtime/spec/template upgrades, compatibility and migration |
| DB-EXT | Java extensions, lifecycle, programmatic API |
| DB-MIG | Legacy assessment, pilot and contract preservation |
| DB-OPS | Deployment, metrics, configuration and troubleshooting |
| DB-ARCH | HLD, LLD, ADRs, contribution and test strategy |
| DB-FAQ | Developer questions, error catalogue and RAG evaluation |

Each page: stable ID, title, version, status, database/adapter support, purpose, when to use/not use, prerequisites, complete DDL/YAML, property reference, API request/response, execution behavior, errors, limitations and related pages. Use tested examples as source snippets; generate property reference from JSON Schema, API reference from OpenAPI, CLI reference from commands and Java reference from Javadoc.

Maintain `docs/`, `examples/`, `knowledge-base/feature-catalog.yaml`, `error-catalog.yaml`, `compatibility-matrix.yaml`, and `rag-evaluation/questions.jsonl`. Metadata includes document ID, framework/spec versions, status, supported adapters/databases, keywords and related IDs. Ensure metadata is visible in Confluence if the RAG index cannot read labels.

RAG evaluation: ask how to configure composite joins, many-to-many junctions, Oracle sequences, PATCH, nested rollback, generation and upgrades. Include unsupported-feature questions (e.g., V1 authorization). Verify retrieved page/version, citations, factual answer and generated YAML against compiler; execute representative generated examples. Proposed targets: 100% documented examples pass; 95% correct supported-feature answers and retrieval on a curated test set; no invented supported features in negative tests. These are targets, not measured results. Start with 20–30 questions and expand as features ship.

## 12. Definition of done
A feature is complete only when its contract and ADR (if needed) are reviewed, code and automated tests pass, schema and compatibility checks are updated, runnable examples and errors are documented, version/limitations are explicit, and release notes are updated. Publish verified docs before consumer onboarding and add RAG evaluation questions. If Confluence publishing is blocked, record the blocker and retain verified Git docs; do not mark publishing complete.

## 13. Decision register and open questions
| ID | Decision / question | Status |
|---|---|---|
| ADR-001 | Maven monorepo + hexagonal architecture | Proposed baseline |
| ADR-002 | Runtime library + one-time project skeleton | Agreed direction |
| ADR-003 | Simple versioned YAML, build-time compiler | Proposed baseline |
| ADR-004 | Oracle-first JDBC, optional jOOQ | Proposed; licensing/version gate |
| ADR-005 | Standard relationships and bounded fetch planning | Agreed direction; semantics POC |
| ADR-006 | Direct approved legacy writes; no staging engine | Agreed simplified scope |
| ADR-007 | No dedicated security engine in V1 | Agreed; external access controls required |
| ADR-008 | Safe regeneration and independent versioning | Agreed direction; manifest design proposed |
| ADR-009 | Git docs → Confluence → enterprise RAG | Agreed direction; integration unknown |

Open questions: exact YAML grammar and API key encoding; Oracle versions and metadata privileges; jOOQ license; nested mutation and junction semantics; legacy triggers and writer ownership; contract-first support depth; performance targets; enterprise artifact repository, CI and Confluence/RAG permissions. No implementation has been validated.

## 14. Next working session
Start M0. Select representative schemas (sanitized DDL), write complete YAML examples for simple CRUD, composite/many-to-many relationships and nested writes. Review generated API contracts and error semantics. Record ADRs and freeze the minimum v1alpha1 grammar only after the examples work conceptually. Then scaffold the Maven monorepo and implement the specification module first.

Maintain this document as the master baseline; update revision history and decision register when scope changes. Detailed HLD, LLD, specification reference and developer tutorials should become separate versioned documents linked to this plan, not competing sources of truth.
