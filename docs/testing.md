# Testing

Tests live under `wwwroot/src/test/java/root/` and are split by what they exercise:

| Layer | Package | What it covers | Spring context? |
|---|---|---|---|
| Unit | `root.unit.*` | `AggregateService`, `ParseService`, `ReportService` (mocked `ParseService`), calendar models (`Month`, `Year`, `DayOfYear`). No I/O except temp files. | No |
| Integration | `root.integration.*` | Real parse \u2192 report pipeline on the `caddy.log` fixture, cache invalidation on file change, `MockMvc` controller + login/logout flows, context loading. | Yes (`@SpringBootTest` / `MockMvc`) |
| E2E | `root.e2e.*` | Real browser (Playwright) against the app on a random port: login, year navigation, invalid year. Produces screenshots. | Yes (`RANDOM_PORT`) |

## Running

```bash
./mvnw test                              # all layers
./mvnw test -Dtest='root.unit.**'        # unit only
./mvnw test -Dtest='root.integration.**' # integration only
./mvnw test -Dtest='root.e2e.**'        # e2e only
```

## E2E screenshots

E2E tests write PNGs to `wwwroot/target/e2e-screenshots/` (git-ignored via `target/`):
`login-redirect.png`, `login-invalid.png`, `overview-home.png`, `overview-2025.png`, `overview-2026.png`.
Override the directory with `-Djawastats.e2e.screenshots=<dir>`.

E2E tests are skipped (not failed) when no Playwright browser is installed, so `./mvnw test`
stays green without a browser. Install one with:

```bash
npx playwright@1.49.0 install chromium
```

CI (`.github/workflows/maven.yml`) installs Chromium before `./mvnw verify`.

## Adding tests

- Pure logic \u2192 `root.unit.*`, no Spring annotations.
- Wiring / HTTP / security \u2192 `root.integration.*` with `@SpringBootTest` + `MockMvc`.
- User-visible flows \u2192 `root.e2e.*`, extending `AbstractE2ETest`; always take a screenshot.
