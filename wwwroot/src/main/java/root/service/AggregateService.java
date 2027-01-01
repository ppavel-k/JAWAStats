package root.service;

import org.springframework.stereotype.Service;
import root.configuration.AppProperties;
import root.model.CaddyLog;
import root.model.Statistics;
import root.model.aggregation.DayOfYear;
import root.model.aggregation.DayOfYearBot;
import root.model.aggregation.DayOfYearCode;
import root.model.aggregation.DayOfYearHost;
import root.model.aggregation.DayOfYearPage;
import root.model.aggregation.DayOfYearReferer;
import root.model.aggregation.MonthOfYear;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Stateless aggregator. Each parse builds a fresh {@link Builder} and returns
 * an immutable {@link Statistics} snapshot; no state is kept between requests.
 */
@Service
public class AggregateService {

    private final ZoneId zoneId;

    public AggregateService(AppProperties properties) {
        this.zoneId = ZoneId.of(properties.zoneId());
    }

    public Builder builder() {
        return new Builder(zoneId);
    }

    public static final class Builder {

        private final ZoneId zoneId;

        public Builder(ZoneId zoneId) {
            this.zoneId = zoneId;
        }

        private final Set<String> hosts = new HashSet<>();
        private Instant lastProcessed;
        private long malformedLines;
        private final Map<DayOfYear, Integer> dayHits = new HashMap<>();
        private final Map<MonthOfYear, Integer> monthHits = new HashMap<>();
        private final Map<DayOfYearHost, Integer> hostHits = new HashMap<>();
        private final Map<DayOfYearHost, Integer> allHostHits = new HashMap<>();
        private final Map<DayOfYearBot, Integer> botHits = new HashMap<>();
        private final Map<DayOfYearCode, Integer> codeHits = new HashMap<>();
        private final Map<DayOfYearReferer, Integer> refererHits = new HashMap<>();
        private final Map<DayOfYearPage, Integer> pageHits = new HashMap<>();
        private final Map<DayOfYearPage, Integer> assetHits = new HashMap<>();

        public void recordMalformed() {
            malformedLines++;
        }

        public void accept(CaddyLog log) {
            if (log == null || log.ts() == null || log.request() == null) {
                return;
            }
            ZonedDateTime when = log.ts().atZone(zoneId);
            int year = when.getYear();
            int dayOfYear = when.getDayOfYear();
            int month = when.getMonth().ordinal();

            if (lastProcessed == null || log.ts().isAfter(lastProcessed)) {
                lastProcessed = log.ts();
            }

            if (log.request().host() != null) {
                hosts.add(log.request().host());
            }
            dayHits.merge(new DayOfYear(year, dayOfYear), 1, Integer::sum);
            monthHits.merge(new MonthOfYear(year, month), 1, Integer::sum);
            codeHits.merge(new DayOfYearCode(year, dayOfYear, log.status()), 1, Integer::sum);

            if (log.request().remoteIp() != null) {
                allHostHits.merge(new DayOfYearHost(year, dayOfYear, log.request().remoteIp()), 1, Integer::sum);
            }
            if (log.request().headers() != null) {
                String referer = firstHeader(log.request().headers(), "Referer");
                if (referer != null && log.request().host() != null && !referer.contains(log.request().host())) {
                    refererHits.merge(new DayOfYearReferer(year, dayOfYear, referer), 1, Integer::sum);
                }
            }
            // Detail counters only for viewed (200) responses.
            if (log.status() != 200 || log.request().uri() == null || log.request().remoteIp() == null) {
                return;
            }
            String uri = log.request().uri();
            assetHits.merge(new DayOfYearPage(year, dayOfYear, uri), 1, Integer::sum);
            if (uri.endsWith(".htm") || uri.endsWith(".html")) {
                pageHits.merge(new DayOfYearPage(year, dayOfYear, uri), 1, Integer::sum);
            }

            Map<String, List<String>> headers = log.request().headers();
            if (headers == null) {
                return;
            }
            String from = firstHeader(headers, "From");
            if (from != null) {
                botHits.merge(new DayOfYearBot(year, dayOfYear, from), 1, Integer::sum);
            } else {
                hostHits.merge(new DayOfYearHost(year, dayOfYear, log.request().remoteIp()), 1, Integer::sum);
            }
        }

        private static String firstHeader(Map<String, List<String>> headers, String name) {
            for (Map.Entry<String, List<String>> entry : headers.entrySet()) {
                if (entry.getKey() != null && entry.getKey().equalsIgnoreCase(name)
                        && entry.getValue() != null && !entry.getValue().isEmpty()) {
                    return entry.getValue().getFirst();
                }
            }
            return null;
        }

        public Statistics build() {
            return new Statistics(
                    Set.copyOf(hosts), lastProcessed,
                    Map.copyOf(dayHits), Map.copyOf(monthHits),
                    Map.copyOf(hostHits), Map.copyOf(allHostHits),
                    Map.copyOf(botHits), Map.copyOf(codeHits),
                    Map.copyOf(refererHits), Map.copyOf(pageHits),
                    Map.copyOf(assetHits), malformedLines);
        }
    }
}
