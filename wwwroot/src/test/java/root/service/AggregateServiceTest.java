package root.service;

import org.junit.jupiter.api.Test;
import root.configuration.AppProperties;
import root.model.CaddyLog;
import root.model.Statistics;
import root.model.aggregation.DayOfYear;
import root.model.aggregation.DayOfYearBot;
import root.model.aggregation.DayOfYearCode;
import root.model.aggregation.DayOfYearPage;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AggregateServiceTest {

    private final AggregateService service = new AggregateService(
            new AppProperties(Path.of("caddy.log"), 10_000, "Europe/Paris",
                    new AppProperties.Auth("admin", "admin")));

    private static CaddyLog log(Instant ts, int status, String uri, String ip, Map<String, List<String>> headers) {
        return new CaddyLog("info", ts, "http.log.access.log0", "handled request",
                new CaddyLog.Request(ip, "1234", ip, "HTTP/1.1", "GET", "example.cz", uri, headers, null),
                0, null, 0.0, 0, status, Map.of());
    }

    @Test
    void countsHitsCodesAndPagesWithCorrectDayOfYear() {
        AggregateService.Builder builder = service.builder();
        builder.accept(log(Instant.parse("2025-01-10T12:00:00Z"), 200, "/index.html", "1.2.3.4", Map.of()));

        Statistics stats = builder.build();
        assertEquals(1, stats.dayHits().get(new DayOfYear(2025, 10)));
        assertEquals(1, stats.codeHits().get(new DayOfYearCode(2025, 10, 200)));
        assertEquals(1, stats.pageHits().get(new DayOfYearPage(2025, 10, "/index.html")));
    }

    @Test
    void non200IsNotCountedAsPage() {
        AggregateService.Builder builder = service.builder();
        builder.accept(log(Instant.parse("2025-01-10T12:00:00Z"), 404, "/missing.html", "1.2.3.4", Map.of()));

        Statistics stats = builder.build();
        assertTrue(stats.pageHits().isEmpty());
        assertEquals(1, stats.codeHits().get(new DayOfYearCode(2025, 10, 404)));
    }

    @Test
    void outOfOrderLinesAreStillCounted() {
        AggregateService.Builder builder = service.builder();
        builder.accept(log(Instant.parse("2025-01-12T12:00:00Z"), 200, "/a.html", "1.2.3.4", Map.of()));
        builder.accept(log(Instant.parse("2025-01-10T12:00:00Z"), 200, "/b.html", "1.2.3.4", Map.of()));

        Statistics stats = builder.build();
        assertEquals(2, stats.dayHits().values().stream().mapToInt(Integer::intValue).sum());
        assertEquals(Instant.parse("2025-01-12T12:00:00Z"), stats.lastProcessed());
    }

    @Test
    void fromHeaderIsCaseInsensitiveBot() {
        AggregateService.Builder builder = service.builder();
        builder.accept(log(Instant.parse("2025-01-10T12:00:00Z"), 200, "/a.html", "1.2.3.4",
                Map.of("from", List.of("bot@example.com"))));

        assertEquals(1, builder.build().botHits().get(new DayOfYearBot(2025, 10, "bot@example.com")));
    }

    @Test
    void nullRequestIsIgnored() {
        AggregateService.Builder builder = service.builder();
        builder.accept(new CaddyLog("info", Instant.parse("2025-01-10T12:00:00Z"), "l", "m", null,
                0, null, 0.0, 0, 200, Map.of()));
        assertTrue(builder.build().dayHits().isEmpty());
    }
}
