# JAWAStats - Java Web Statistics

Inspired by end of life AWStats (see below) and focused only on Caddy server side logs.

![img.png](img.png)

Development is in progress.

## Running

```bash
./mvnw verify          # build + all tests (unit, integration, e2e)
./mvnw spring-boot:run # start the app (port 7770, login admin/admin by default)
```

Log file, zone and credentials are externalized in `wwwroot/src/main/resources/application.properties`
(`app.log-path`, `app.zone-id`, `app.auth.*`; override with `JAWA_STATS_LOG_PATH` / `JAWA_STATS_PASSWORD`).
See [docs/testing.md](docs/testing.md) for the test layout and e2e screenshots.

## Roadmap

JAWAStats is a Caddy-only successor to AWStats: plain JSON log file in, in-memory aggregation,
no database. Aggregation is cached until the log file's last-modified time changes.

### Done

- [x] Runnable build (`root.JawaStats` main class), externalized configuration
- [x] Immutable `record` models, French (`Locale.FRANCE`, `Europe/Paris`) calendar views
- [x] Monthly / weekly / referer reports, "last processed" date, single-user form login
- [x] Test pyramid: unit, integration (`MockMvc` + real parse pipeline), e2e with Playwright screenshots

### Next: foundation & reliability

- [ ] Incremental log processing with `WatchService` (parse only new lines)
- [ ] Log rotation handling (switch to the rotated file)
- [ ] Decide persistence: file-based snapshot vs. database (currently in-memory only)

### AWStats parity

- [ ] Browser / OS detection from `User-Agent`
- [ ] Search-engine & keyword tracking from referers
- [ ] Bot classification beyond the `From` header (Googlebot vs. scrapers)
- [ ] Geographic statistics (GeoIP)
- [ ] Session tracking (inactivity gap, bounce rate, entry/exit pages)

### UX

- [ ] Date-range filtering (currently year only)
- [ ] Export reports as CSV / JSON
- [ ] Live dashboard (SSE / WebSockets)
- [ ] Fully responsive Materialize layout

### Architecture

- [ ] REST API (`GET /api/overview?year=...`) for integrations
- [ ] Pluggable log formats (Nginx, Apache) behind the Caddy parser

# AWStats - Advanced Web Statistics

AWStats (Advanced Web Statistics) was a powerful, full-featured web server
logfile analyzer which shows you all your Web statistics including: visitors,
pages, hits, hours, search engines, keywords used to find your site, broken
links, robots and many more...

## ABOUT THE AUTHOR, LICENSE AND SUPPORT

Copyright (C) since 2026 - ME aka ppavel-k https://vse.abamo.eu https://www.amame.cz

This program is free software; you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation; either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.

You should have received a copy of the GNU General Public License
along with this program. If not, see <https://www.gnu.org/licenses/>.

Additionally, this software and derivatives cannot be used in countries:
Russia, Belorussia, Cuba, Iran, North Corea and by any linked companies and associations,
including occupied territories.