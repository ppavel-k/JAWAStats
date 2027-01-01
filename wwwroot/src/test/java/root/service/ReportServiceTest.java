package root.service;

import org.junit.jupiter.api.Test;
import root.configuration.AppProperties;
import root.model.Statistics;
import root.model.aggregation.DayOfYear;
import root.model.aggregation.MonthOfYear;
import root.model.view.Month;
import root.model.view.Year;

import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ReportServiceTest {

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
        Statistics stats = new Statistics(
                Set.of("b.cz", "a.cz"), Instant.parse("2025-01-10T12:00:00Z"),
                Map.of(new DayOfYear(2025, 10), 3, new DayOfYear(2025, 11), 1),
                Map.of(new MonthOfYear(2025, 0), 4),
                Map.of(), Map.of(), Map.of(), Map.of(), Map.of(), Map.of(), Map.of(), 0L);

        ParseService parseService = mock(ParseService.class);
        when(parseService.doParse(org.mockito.ArgumentMatchers.any())).thenReturn(stats);
        AppProperties properties = new AppProperties(Path.of("wwwroot/src/test/resources/caddy.log"),
                10_000, "Europe/Paris", new AppProperties.Auth("admin", "admin"));
        ReportService reportService = new ReportService(parseService, properties);

        var overview = reportService.getOverview(2025);

        assertEquals(List.of("a.cz", "b.cz"), overview.hosts());
        assertEquals(List.of(2025), overview.availableYears());
        assertEquals(4, overview.monthlyRows().get(0).totalHits());
        assertEquals(4, overview.months().get(0).weeks().stream()
                .flatMap(w -> w.bars().stream())
                .mapToInt(root.model.view.DayBar::value).sum());
    }
}
