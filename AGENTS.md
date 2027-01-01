# AGENTS.md

## Build & Verification
- **Compile & Run All Tests:** `./mvnw test` (from repo root; wrapper pins Maven 3.9.11, JDK 21)
- **Single Test:** `./mvnw test -Dtest=ClassName#methodName`
- **Package:** `./mvnw verify`
- Always run existing tests before and after refactoring to confirm behavior remains intact.
- Never commit the changes, only add to git (`git add -A`).

## Tech Stack & Architecture
- **Java 21** with **Spring Boot 3.5.9** (parent BOM), **JTE 3.1.11**, Lombok, Spring Security.
- **Single Maven module** `wwwroot` (aggregator root `pom.xml`), package `root.*` under `wwwroot/src/main/java`:
  - `root.controller` — web controllers only
  - `root.service` — parsing, aggregation, report/view-model building
  - `root.model` / `root.model.aggregation` / `root.model.view` — records only
  - `root.configuration` — `AppProperties` (`@ConfigurationProperties("app")`), JTE engine, security
- **No Spring Modulith, no JPA/Hibernate, no database.** Data comes from a plain Caddy JSON log file
  (`app.log-path`, env `JAWA_STATS_LOG_PATH`); aggregation is computed in memory and cached until the
  file's last-modified time changes. Do not add JPA/Modulith without an explicit decision.
- **Authentication:** single in-memory user (`app.auth.*`, password via `JAWA_STATS_PASSWORD`,
  default `admin`/`admin` for local dev only). Every page requires login; static assets are public.
- **Locale:** French is intentional — `WeekFields.of(Locale.FRANCE)`, French month/weekday names,
  zone `Europe/Paris` (`app.zone-id`). Keep week calculations on `Locale.FRANCE` everywhere.

## Views (JTE)
- Templates under `wwwroot/src/main/jte`. Keep them strictly declarative: no streams, filtering,
  aggregation, or null-guards in `.jte`. Pre-aggregate and sanitize in `ReportService` and pass
  non-null `record` view models (`OverviewView` etc.). Never use `$unsafe` or HTML strings from Java.

## Coding Standards
- Constructor injection only (`@RequiredArgsConstructor` or explicit constructors); no field injection.
- Prefer `record`s for DTOs, aggregation keys, and view models; private fields otherwise.
- Use `Stream`/`Optional` idiomatically; never use `Optional` as method parameters, entity fields,
  or JTE `@param` types.
- Preserve Lombok annotations where useful; do not add `@Setter` to immutable/snapshot types.
- Write **JUnit 5** + **Mockito** tests for new logic; `@SpringBootTest` + MockMvc for controller/security.
- Keep chat responses concise — do not dump full file diffs into chat after modifying files on disk.
- Never use project-wide component/property scan annotations; use `@ConfigurationPropertiesScan`
  (already on `JawaStats`) and package-limited configuration.

## Tool & File Operations
- **Parallelism:** batch read-only tools (`read`, `grep`) in parallel; run state-changing tools sequentially.
- **Editing:** read the target file first; use targeted block replacements for large files.
