# AGENTS.md

Micronaut 5 microservice (Java 25, Netty) for the Open Donation Assistant. Maintains contribution "indexes" that aggregate history events into per-nickname totals. Event-driven via RabbitMQ, backed by PostgreSQL and Infinispan.

## Commands

- `mvn compile` — compile (also runs annotation processors; the primary quick validation)
- `mvn test` — run tests (the `src/test` directory is currently empty; no tests exist yet)
- `mvn package` — build the runnable jar
- `mvn mn:run` — run the app (main class `io.github.opendonationassistant.Application`)

There is **no `mvnw` script** in the repo (only `.mvn/wrapper/maven-wrapper.jar`). Use the system `mvn`. JDK 25 is required (see `jdk.version` in `pom.xml`).

## Build quirks (will fail builds if ignored)

- The compiler runs **ErrorProne + NullAway in strict mode** over `io.github.opendonationassistant` with JSpecify mode enabled (`-Xep:NullAway:ERROR`). Any nullable field/param/return must be annotated with `org.jspecify.annotations.@Nullable`, or compilation fails. Write null-safe code by default.
- Micronaut uses annotation processors (`micronaut-inject-java`, `micronaut-data-processor`, etc.) — generated sources land in `target/generated-sources/` and are excluded from NullAway checks. Don't fight the generated code.
- `micronaut.aot.enabled=false` and `micronaut.test.resources.enabled=false` — AOT and test-resources are off, despite the `aot-jar.properties` file being present.

## Environment profiles (critical)

Two profiles select the cache implementation, chosen by `@Requires(env=...)`:

- `allinone` (the **default**, forced in `Application.DefaultEnvironmentConfigurer`) — in-memory `HashMap` cache.
- `standalone` — remote Infinispan HotRod cache named `contributions-history`, using a custom `SerdeableEntryMarshaller` for JSON value marshalling.

Runtime dependencies are **not configured in code** — no datasource URL exists in `application.yml`. They come from environment variables at runtime: PostgreSQL (Flyway + Micronaut Data JDBC, `Dialect.POSTGRES`), RabbitMQ, Infinispan host/port/user/password (`INFINISPAN_*`), and Keycloak JWKS (`${JWKS_URI}`).

## Architecture

- **Domain**: `index_data` table (`IndexData` record → `IndexRepository`/`IndexDataRepository`). An `Index` wraps the data + a `BasicCache<String, HistoryItemEvent>` of history items and aggregates them by nickname (`contributionsByNickname()`), filtered by `from`/`to` timestamps and `type == "payment"`.
- **RabbitMQ**:
  - `EventsListener` consumes queue `index.events` (exchange `history`, routing key `event.HistoryItemEvent`), running on the single-threaded executor `event-listener` (nThreads: 1).
  - `HistoryRPC` is a `@RabbitClient("rpc")`; creating an index sends a `DumpHistoryRequest` (routing key `DumpHistoryRequest`) to `oda-history-service`.
- **HTTP** (all JWT-secured, extend `BaseController` from `oda-commons` which provides `getOwnerId(auth)` returning an `Optional`):
  - `GET /indexes?widgetId=...`
  - `POST /indexes/commands/create`
  - `POST /indexes/commands/delete?id=...`
  - Handlers return `CompletableFuture<HttpResponse<...>>`; `@Secured(SecurityRule.IS_AUTHENTICATED)` is applied on the API interfaces.

## Internal dependencies (not in this repo)

`oda-commons` and `oda-rabbit-conf` (`io.github.opendonationassistant`, version `${oda.version}` = 0.11.225) supply the shared plumbing: `BaseController`, `AMQPConfiguration`, `Exchange`, `Queue`, `MessageProcessor`, `AbstractMessageHandler`, and event records such as `HistoryItemEvent`. Changes to those types are published artifacts, not editable here.

## Gotchas

- **Naming mismatch**: the repo/artifact is `oda-indexes-service`, but `micronaut.application.name` is `oda-contributions-service`.
- **Flyway migrations** live in `db/migration/` (V1, V2). Note V1 creates `index_data` **without a primary key**; the `IndexData` record maps `@Id` to the `id` column.
- The README is auto-generated boilerplate and stale (says Micronaut 5.0.0-M3; `pom.xml` pins `micronaut-parent:5.1.0`). Trust `pom.xml`.
- `DeleteIndex` has an outstanding `TODO`: it marks the index deleted but does **not** clear its history items from the cache.
- Records use `@Serdeable` (Micronaut serialization) and `@MappedProperty` with explicit column names (e.g. `from_date`, `to_date`) for the DB mapping.
