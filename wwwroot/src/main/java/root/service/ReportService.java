package root.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import root.configuration.AppProperties;
import root.model.Statistics;
import root.model.aggregation.DayOfYear;
import root.model.aggregation.DayOfYearBot;
import root.model.aggregation.DayOfYearHost;
import root.model.aggregation.DayOfYearPage;
import root.model.aggregation.DayOfYearReferer;
import root.model.aggregation.MonthOfYear;
import root.model.view.CalendarWeek;
import root.model.view.DayBar;
import root.model.view.Month;
import root.model.view.MonthCalendar;
import root.model.view.MonthlyRow;
import root.model.view.OverviewView;
import root.model.view.Year;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {

    private static final String[] COLORS = {"#5d5fef", "#4ecdc4", "#6bcb77", "#ff8066", "#ffd93d", "#ff6b6b", "#a29bfe"};
    private static final DateTimeFormatter LAST_PROCESSED_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final ParseService parseService;
    private final AppProperties properties;

    private volatile Statistics cached;
    private volatile FileTime cachedModified;

    public OverviewView getOverview(int year) {
        Statistics stats = statistics();
        Year viewYear = new Year(year);
        return new OverviewView(
                year,
                formatLastProcessed(stats.lastProcessed()),
                stats.hosts().stream().sorted().toList(),
                availableYears(stats),
                monthlyRows(year, stats),
                monthCalendars(year, viewYear, stats),
                refererRows(year, stats));
    }

    private synchronized Statistics statistics() {
        Path logPath = resolveLogPath();
        try {
            FileTime modified = Files.getLastModifiedTime(logPath);
            if (cached != null && modified.equals(cachedModified)) {
                return cached;
            }
            Statistics parsed = parseService.doParse(logPath);
            cached = parsed;
            cachedModified = modified;
            return parsed;
        } catch (IOException e) {
            log.error("Cannot read log file {}", logPath, e);
            return cached != null ? cached : Statistics.empty();
        }
    }

    private Path resolveLogPath() {
        Path configured = properties.logPath();
        if (configured != null && Files.exists(configured)) {
            return configured;
        }
        // Fall back to the module-relative location when launched from wwwroot/.
        Path moduleRelative = Path.of("src/test/resources/caddy.log");
        if (Files.exists(moduleRelative)) {
            return moduleRelative;
        }
        return configured;
    }

    private static String formatLastProcessed(Instant lastProcessed) {
        if (lastProcessed == null) {
            return "—";
        }
        return LAST_PROCESSED_FORMAT.format(lastProcessed.atZone(ZoneId.of("Europe/Paris")));
    }

    private static List<Integer> availableYears(Statistics stats) {
        return stats.monthHits().keySet().stream()
                .map(MonthOfYear::year).distinct().sorted().toList();
    }

    private static List<MonthlyRow> monthlyRows(int year, Statistics stats) {
        List<MonthlyRow> rows = new ArrayList<>();
        for (int month = 0; month < 12; month++) {
            rows.add(new MonthlyRow(
                    root.model.view.MonthName.values()[month],
                    sumByMonth(stats.pageHits(), year, month),
                    countByMonth(stats.hostHits(), year, month),
                    stats.monthHits().getOrDefault(new MonthOfYear(year, month), 0).longValue(),
                    sumByMonth(stats.botHits(), year, month),
                    sumByMonth(stats.assetHits(), year, month),
                    countByMonth(stats.allHostHits(), year, month)));
        }
        return rows;
    }

    private static <K> long sumByMonth(Map<K, Integer> hits, int year, int month) {
        return hits.entrySet().stream()
                .filter(e -> keyYear(e.getKey()) == year && keyMonth(e.getKey()) == month)
                .mapToLong(Map.Entry::getValue).sum();
    }

    private static <K> long countByMonth(Map<K, Integer> hits, int year, int month) {
        return hits.keySet().stream()
                .filter(k -> keyYear(k) == year && keyMonth(k) == month).count();
    }

    private static int keyYear(Object key) {
        if (key instanceof DayOfYear d) return d.year();
        if (key instanceof DayOfYearHost d) return d.year();
        if (key instanceof DayOfYearBot d) return d.year();
        if (key instanceof DayOfYearPage d) return d.year();
        if (key instanceof DayOfYearReferer d) return d.year();
        throw new IllegalArgumentException("Unsupported key: " + key);
    }

    private static int keyMonth(Object key) {
        if (key instanceof DayOfYear d) return d.month();
        if (key instanceof DayOfYearHost d) return d.month();
        if (key instanceof DayOfYearBot d) return d.month();
        if (key instanceof DayOfYearPage d) return d.month();
        if (key instanceof DayOfYearReferer d) return d.month();
        throw new IllegalArgumentException("Unsupported key: " + key);
    }

    private static List<MonthCalendar> monthCalendars(int year, Year viewYear, Statistics stats) {
        Map<LocalDate, Integer> byDate = new HashMap<>();
        for (Map.Entry<DayOfYear, Integer> entry : stats.dayHits().entrySet()) {
            if (entry.getKey().year() == year) {
                byDate.put(entry.getKey().date(), entry.getValue());
            }
        }
        List<MonthCalendar> calendars = new ArrayList<>();
        for (Month month : viewYear.months()) {
            List<CalendarWeek> weeks = new ArrayList<>();
            for (int i = 0; i < month.monthWeeks().size(); i++) {
                List<LocalDate> days = month.monthWeeks().get(i);
                int[] values = days.stream().mapToInt(d -> byDate.getOrDefault(d, 0)).toArray();
                weeks.add(new CalendarWeek(month.firstWeekNumber() + i, days, bars(values)));
            }
            calendars.add(new MonthCalendar(month.monthName(), weeks));
        }
        return calendars;
    }

    private static List<DayBar> bars(int[] values) {
        int max = java.util.Arrays.stream(values).max().orElse(0);
        List<DayBar> bars = new ArrayList<>(values.length);
        for (int i = 0; i < values.length; i++) {
            int height = max == 0 || values[i] == 0 ? 1 : (int) Math.round(((values[i] - 1) * 15.0 / max) + 1) * 5;
            bars.add(new DayBar(i, values[i], height, COLORS[i % COLORS.length]));
        }
        return bars;
    }

    private static List<OverviewView.RefererRow> refererRows(int year, Statistics stats) {
        Map<Integer, Map<String, Integer>> byMonth = new TreeMap<>();
        for (Map.Entry<DayOfYearReferer, Integer> entry : stats.refererHits().entrySet()) {
            if (entry.getKey().year() == year) {
                byMonth.computeIfAbsent(entry.getKey().month(), m -> new HashMap<>())
                        .merge(entry.getKey().referer(), entry.getValue(), Integer::sum);
            }
        }
        List<OverviewView.RefererRow> rows = new ArrayList<>();
        for (int month = 0; month < 12; month++) {
            List<OverviewView.RefererEntry> entries = byMonth.getOrDefault(month, Map.of()).entrySet().stream()
                    .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                    .map(e -> new OverviewView.RefererEntry(e.getKey(), e.getValue()))
                    .toList();
            rows.add(new OverviewView.RefererRow(root.model.view.MonthName.values()[month], entries));
        }
        return rows;
    }
}
