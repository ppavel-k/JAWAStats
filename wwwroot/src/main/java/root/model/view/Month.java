package root.model.view;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * @param monthNumber 0-11
 */
public record Month(MonthName monthName, List<List<LocalDate>> monthWeeks, int firstWeekNumber) {

    public Month(int year, int monthNumber) {
        this(MonthName.values()[monthNumber], buildWeeks(year, monthNumber), firstWeekNumber(year, monthNumber));
    }

    private static List<List<LocalDate>> buildWeeks(int year, int monthNumber) {
        LocalDate start = YearMonth.of(year, monthNumber + 1).atDay(1);
        LocalDate end = start.plusMonths(1);
        WeekFields weekFields = WeekFields.of(Locale.FRANCE);
        Collection<List<LocalDate>> grouped = start.datesUntil(end)
                .collect(Collectors.groupingBy(
                        date -> date.get(weekFields.weekOfMonth()),
                        LinkedHashMap::new,
                        Collectors.toList()))
                .values();
        List<List<LocalDate>> weeks = new ArrayList<>(grouped);
        List<LocalDate> firstWeek = weeks.getFirst();
        int daysToHeader = 7 - firstWeek.size();
        for (int i = 0; i < daysToHeader; i++) {
            firstWeek.addFirst(firstWeek.getFirst().minusDays(1));
        }
        return weeks.stream().map(List::copyOf).toList();
    }

    private static int firstWeekNumber(int year, int monthNumber) {
        LocalDate start = YearMonth.of(year, monthNumber + 1).atDay(1);
        return start.get(WeekFields.of(Locale.FRANCE).weekOfWeekBasedYear());
    }
}
