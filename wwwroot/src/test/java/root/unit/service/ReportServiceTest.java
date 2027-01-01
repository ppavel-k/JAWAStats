package root.unit.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentMatchers;
import root.configuration.AppProperties;
import root.model.Statistics;
import root.model.aggregation.DayOfYear;
import root.model.aggregation.DayOfYearBot;
import root.model.aggregation.DayOfYearHost;
import root.model.aggregation.DayOfYearPage;
import root.model.aggregation.DayOfYearReferer;
import root.model.aggregation.MonthOfYear;
import root.model.view.Month;
import root.model.view.Year;
import root.service.ParseService;
import root.service.ReportService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReportServiceTest {

    @TempDir
    Path tempDir;

    private static Statistics stats(Map<DayOfYear, Integer> dayHits, Map<MonthOfYear, Integer> monthHits,
                                    Map<DayOfYearHost, Integer> hostHits, Map<DayOfYearBot, Integer> botHits,
                                    Map<DayOfYearPage, Integer> pageHits, Map<DayOfYearPage, Integer> assetHits,
                                    Map<DayOfYearReferer, Integer> refererHits, Instant lastProcessed) {
        return new Statistics(Set.of("b.cz", "a.cz"), lastProcessed, dayHits, monthHits, hostHits,
                Map.of(), botHits, Map.of(), refererHits, pageHits, assetHits, 0L);
    }

    private static AppProperties properties(Path logPath) {
        return new AppProperties(logPath, 10_000, "Europe/Paris", new AppProperties.Auth("admin", "admin"));
    }

    @Test
    void monthFirstWeekStartsOnMonday() {
        Month january = new Month(2026, 0);
        LocalDate firstDay = january.monthWeeks().getFirst().getFirst();
        assertEquals(LocalDate.of(2025, 12, 29), firstDay);
        Year y2025 = new Year(2025);
        assertEquals(LocalDate.of(2025, 12, 1), y2025.months().get(11).monthWeeks().getFirst().getFirst());
        assertEquals(2025, y2025.year());
    }

    @Test
    void overviewPreAggregatesMonthlyAndWeeklyData() throws Exception {
        Statistics stats = stats(Map.of(new DayOfYear(2025, 10), 3, new DayOfYear(2025, 11), 1),
                Map.of(new MonthOfYear(2025, 0), 4), Map.of(), Map.of(), Map.of(), Map.of(), Map.of(),
                Instant.parse("2025-01-10T12:00:00Z"));
        ParseService parseService = mock(ParseService.class);
        when(parseService.doParse(ArgumentMatchers.any())).thenReturn(stats);
        ReportService reportService = new ReportService(parseService,
                properties(Path.of("wwwroot/src/test/resources/caddy.log")));
        var overview = reportService.getOverview(2025);
        assertEquals(List.of("a.cz", "b.cz"), overview.hosts());
        assertEquals(List.of(2025), overview.availableYears());
        assertEquals(4, overview.monthlyRows().get(0).totalHits());
        assertEquals(4, overview.months().get(0).weeks().stream()
                .flatMap(w -> w.bars().stream())
                .mapToInt(root.model.view.DayBar::value).sum());
    }

    @Test
    void emptyStatisticsProduceTwelveZeroRowsAndCalendars() throws IOException {
        ParseService parseService = mock(ParseService.class);
        when(parseService.doParse(ArgumentMatchers.any())).thenReturn(Statistics.empty());
        ReportService reportService = new ReportService(parseService, properties(Path.of("unused.log")));
        // statistics() falls back to the module-relative fixture when the configured path is missing,
        // so use a real temp file to keep this test hermetic.
        Path log = tempDir.resolve("empty.log");
        Files.writeString(log, "");
        reportService = new ReportService(parseService, properties(log));
        var overview = reportService.getOverview(2025);
        assertEquals(12, overview.monthlyRows().size());
        assertTrue(overview.monthlyRows().stream().allMatch(r -> r.totalHits() == 0));
        assertEquals(12, overview.months().size());
        assertTrue(overview.availableYears().isEmpty());
        assertEquals("\u2014", overview.lastProcessed());
    }

    @Test
    void lastProcessedIsFormattedInEuropeParis() throws IOException {
        Statistics stats = stats(Map.of(), Map.of(), Map.of(), Map.of(), Map.of(), Map.of(), Map.of(),
                Instant.parse("2025-01-10T23:30:00Z"));
        ParseService parseService = mock(ParseService.class);
        when(parseService.doParse(ArgumentMatchers.any())).thenReturn(stats);
        Path log = tempDir.resolve("log");
        Files.writeString(log, "");
        var overview = new ReportService(parseService, properties(log)).getOverview(2025);
        assertEquals("11-01-2025", overview.lastProcessed());
    }

    @Test
    void monthlyRowsCountDistinctHostsAndSumBotsAndPages() throws IOException {
        Statistics stats = stats(Map.of(), Map.of(new MonthOfYear(2025, 0), 5),
                Map.of(new DayOfYearHost(2025, 10, "1.1.1.1"), 2, new DayOfYearHost(2025, 10, "2.2.2.2"), 1),
                Map.of(new DayOfYearBot(2025, 10, "bot@x"), 3),
                Map.of(new DayOfYearPage(2025, 10, "/a.html"), 2),
                Map.of(new DayOfYearPage(2025, 10, "/a.html"), 2, new DayOfYearPage(2025, 10, "/b.css"), 1),
                Map.of(), Instant.parse("2025-01-10T12:00:00Z"));
        ParseService parseService = mock(ParseService.class);
        when(parseService.doParse(ArgumentMatchers.any())).thenReturn(stats);
        Path log = tempDir.resolve("log");
        Files.writeString(log, "");
        var row = new ReportService(parseService, properties(log)).getOverview(2025).monthlyRows().getFirst();
        assertEquals(2, row.uniqueHosts());
        assertEquals(3, row.botHits());
        assertEquals(2, row.pageHits());
        assertEquals(3, row.assetHits());
        assertEquals(5, row.totalHits());
    }

    @Test
    void refererRowsAreGroupedByMonthAndSortedByHitsDescending() throws IOException {
        Statistics stats = stats(Map.of(), Map.of(), Map.of(), Map.of(), Map.of(), Map.of(),
                Map.of(new DayOfYearReferer(2025, 10, "https://a.example"), 1,
                        new DayOfYearReferer(2025, 10, "https://b.example"), 5,
                        new DayOfYearReferer(2025, 40, "https://a.example"), 2),
                Instant.parse("2025-01-10T12:00:00Z"));
        ParseService parseService = mock(ParseService.class);
        when(parseService.doParse(ArgumentMatchers.any())).thenReturn(stats);
        Path log = tempDir.resolve("log");
        Files.writeString(log, "");
        var referers = new ReportService(parseService, properties(log)).getOverview(2025).referers();
        assertEquals(12, referers.size());
        assertEquals(List.of("https://b.example", "https://a.example"),
                referers.getFirst().entries().stream().map(root.model.view.OverviewView.RefererEntry::referer).toList());
        assertEquals(List.of("https://a.example"), referers.get(1).entries().stream()
                .map(root.model.view.OverviewView.RefererEntry::referer).toList());
    }

    @Test
    void dayBarsScaleAgainstMonthlyMaximum() throws IOException {
        Statistics stats = stats(Map.of(new DayOfYear(2025, 10), 3, new DayOfYear(2025, 11), 1),
                Map.of(), Map.of(), Map.of(), Map.of(), Map.of(), Map.of(),
                Instant.parse("2025-01-10T12:00:00Z"));
        ParseService parseService = mock(ParseService.class);
        when(parseService.doParse(ArgumentMatchers.any())).thenReturn(stats);
        Path log = tempDir.resolve("log");
        Files.writeString(log, "");
        var bars = new ReportService(parseService, properties(log)).getOverview(2025).months().getFirst().weeks()
                .stream().flatMap(w -> w.bars().stream()).toList();
        assertEquals(55, bars.stream().filter(b -> b.value() == 3).findFirst().orElseThrow().heightPx());
        assertEquals(5, bars.stream().filter(b -> b.value() == 1).findFirst().orElseThrow().heightPx());
        assertEquals(1, bars.stream().filter(b -> b.value() == 0).findFirst().orElseThrow().heightPx());
    }

    @Test
    void cacheIsReusedUntilLogFileChanges() throws IOException {
        Path log = tempDir.resolve("log");
        Files.writeString(log, "");
        Statistics first = stats(Map.of(), Map.of(new MonthOfYear(2025, 0), 1), Map.of(), Map.of(), Map.of(), Map.of(), Map.of(),
                Instant.parse("2025-01-10T12:00:00Z"));
        Statistics second = stats(Map.of(), Map.of(new MonthOfYear(2025, 0), 2), Map.of(), Map.of(), Map.of(), Map.of(), Map.of(),
                Instant.parse("2025-01-10T12:00:00Z"));
        ParseService parseService = mock(ParseService.class);
        when(parseService.doParse(ArgumentMatchers.any())).thenReturn(first, second);
        ReportService reportService = new ReportService(parseService, properties(log));
        assertEquals(1, reportService.getOverview(2025).monthlyRows().getFirst().totalHits());
        assertEquals(1, reportService.getOverview(2025).monthlyRows().getFirst().totalHits());
        verify(parseService, times(1)).doParse(ArgumentMatchers.any());
        Files.setLastModifiedTime(log, FileTime.fromMillis(System.currentTimeMillis() + 60_000));
        assertEquals(2, reportService.getOverview(2025).monthlyRows().getFirst().totalHits());
        verify(parseService, times(2)).doParse(ArgumentMatchers.any());
    }
}
