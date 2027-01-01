package root.model;

import root.model.aggregation.DayOfYear;
import root.model.aggregation.DayOfYearBot;
import root.model.aggregation.DayOfYearCode;
import root.model.aggregation.DayOfYearHost;
import root.model.aggregation.DayOfYearPage;
import root.model.aggregation.DayOfYearReferer;
import root.model.aggregation.MonthOfYear;

import java.time.Instant;
import java.util.Map;
import java.util.Set;

/**
 * Immutable snapshot of aggregated log statistics.
 * {@code lastProcessed} is null when no valid line was parsed.
 */
public record Statistics(
        Set<String> hosts,
        Instant lastProcessed,
        Map<DayOfYear, Integer> dayHits,
        Map<MonthOfYear, Integer> monthHits,
        Map<DayOfYearHost, Integer> hostHits,
        Map<DayOfYearHost, Integer> allHostHits,
        Map<DayOfYearBot, Integer> botHits,
        Map<DayOfYearCode, Integer> codeHits,
        Map<DayOfYearReferer, Integer> refererHits,
        Map<DayOfYearPage, Integer> pageHits,
        Map<DayOfYearPage, Integer> assetHits,
        long malformedLines
) {
    public static Statistics empty() {
        return new Statistics(Set.of(), null, Map.of(), Map.of(), Map.of(), Map.of(),
                Map.of(), Map.of(), Map.of(), Map.of(), Map.of(), 0L);
    }
}
