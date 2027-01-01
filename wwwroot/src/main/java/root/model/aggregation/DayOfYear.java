package root.model.aggregation;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.Locale;

public record DayOfYear(int year, int dayOfYear, int month, LocalDate date, int dayOfWeekNumber, int weekNumber) {

    public DayOfYear(int year, int dayOfYear) {
        this(year, dayOfYear, monthOf(year, dayOfYear), LocalDate.ofYearDay(year, dayOfYear),
                dayOfWeekNumberOf(year, dayOfYear), weekNumberOf(year, dayOfYear));
    }

    private static int monthOf(int year, int dayOfYear) {
        return LocalDate.ofYearDay(year, dayOfYear).getMonthValue() - 1;
    }

    private static int dayOfWeekNumberOf(int year, int dayOfYear) {
        return LocalDate.ofYearDay(year, dayOfYear).getDayOfWeek().getValue() - 1;
    }

    private static int weekNumberOf(int year, int dayOfYear) {
        return LocalDate.ofYearDay(year, dayOfYear).get(WeekFields.of(Locale.FRANCE).weekOfWeekBasedYear());
    }

    public DayOfWeek dayOfWeek() {
        return date.getDayOfWeek();
    }
}
